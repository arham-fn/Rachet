package com.ratchet.app.domain.parser

import com.ratchet.app.domain.recurrence.MonthlyPattern
import com.ratchet.app.domain.recurrence.RecurrenceAnchorMode
import com.ratchet.app.domain.recurrence.RecurrenceFrequency
import com.ratchet.app.domain.recurrence.RecurrenceRule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.Year
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

class QuickAddParser {

    fun parse(
        input: String,
        referenceDate: LocalDate,
        config: QuickAddParserConfig = QuickAddParserConfig(),
        ignoredRanges: Set<IntRange> = emptySet()
    ): QuickAddParseResult {
        if (input.isBlank()) {
            return QuickAddParseResult(rawInput = input, title = "")
        }

        val protectedMask = buildQuotedMask(input)
        val claimedMask = BooleanArray(input.length)
        for (range in ignoredRanges) {
            val start = range.first.coerceAtLeast(0)
            val end = range.last.coerceAtMost(input.lastIndex)
            for (i in start..end) protectedMask[i] = true
        }

        val chips = mutableListOf<ParsedChip>()
        var recurrence: RecurrenceRule? = null
        var dueDate: LocalDate? = null
        var dueTime: LocalTime? = null
        var estimateMinutes: Int? = null
        var priority: ParsedPriority? = null
        var projectName: String? = null
        val tags = mutableListOf<String>()

        extractRecurrence(input, protectedMask, claimedMask)?.let { m ->
            recurrence = m.value
            markClaimed(claimedMask, m.range)
            chips += ParsedChip(ChipKind.RECURRENCE, formatRecurrenceLabel(m.value), input.substring(m.range), m.range)
        }

        extractDate(input, referenceDate, config, protectedMask, claimedMask)?.let { m ->
            dueDate = m.value
            markClaimed(claimedMask, m.range)
            chips += ParsedChip(ChipKind.DUE_DATE, formatDateLabel(m.value, referenceDate), input.substring(m.range), m.range)
        }

        extractTime(input, protectedMask, claimedMask)?.let { m ->
            dueTime = m.value
            markClaimed(claimedMask, m.range)
            chips += ParsedChip(ChipKind.DUE_TIME, formatTimeLabel(m.value, config.use24HourLabels), input.substring(m.range), m.range)
        }

        extractEstimate(input, protectedMask, claimedMask)?.let { m ->
            estimateMinutes = m.value
            markClaimed(claimedMask, m.range)
            chips += ParsedChip(ChipKind.ESTIMATE, "${m.value}m", input.substring(m.range), m.range)
        }

        extractPriority(input, protectedMask, claimedMask)?.let { m ->
            priority = m.value
            markClaimed(claimedMask, m.range)
            chips += ParsedChip(ChipKind.PRIORITY, m.value.name, input.substring(m.range), m.range)
        }

        extractProject(input, protectedMask, claimedMask)?.let { m ->
            projectName = m.value
            markClaimed(claimedMask, m.range)
            chips += ParsedChip(ChipKind.PROJECT, "@${m.value}", input.substring(m.range), m.range)
        }

        val seenTags = mutableSetOf<String>()
        for (m in extractTags(input, protectedMask, claimedMask)) {
            markClaimed(claimedMask, m.range)
            val norm = m.value.lowercase(Locale.ROOT)
            if (seenTags.add(norm)) {
                tags += norm
                chips += ParsedChip(ChipKind.TAG, "#$norm", input.substring(m.range), m.range)
            }
        }

        var inferred = false
        if (dueDate == null && recurrence != null) {
            dueDate = inferFirstDateFromRecurrence(recurrence!!, referenceDate)
            inferred = true
        }

        return QuickAddParseResult(
            rawInput = input,
            title = buildCleanedTitle(input, claimedMask),
            dueDate = dueDate,
            isDueDateInferredFromRecurrence = inferred,
            dueTime = dueTime,
            recurrence = recurrence,
            estimateMinutes = estimateMinutes,
            priority = priority,
            projectName = projectName,
            tags = tags,
            chips = chips.sortedBy { it.range.first }
        )
    }

    private data class SpanMatch<T>(val value: T, val range: IntRange)

    private fun extractRecurrence(input: String, protectedMask: BooleanArray, claimedMask: BooleanArray): SpanMatch<RecurrenceRule>? {
        val dayOfMonthRegex = Regex("""(?i)\bevery\s+(\d{1,2})(?:st|nd|rd|th)(?:\s+of\s+(?:the\s+)?month)?\b""")
        findFirstAvailable(dayOfMonthRegex, input, protectedMask, claimedMask)?.let { m ->
            val day = m.groupValues[1].toIntOrNull()
            if (day != null && day in 1..31) {
                return SpanMatch(RecurrenceRule(RecurrenceFrequency.MONTHLY, 1, monthlyPattern = MonthlyPattern.DayOfMonth(day)), m.range)
            }
        }

        val shorthandRegex = Regex("""(?i)\b(daily|weekly|monthly|yearly)\b""")
        findFirstAvailable(shorthandRegex, input, protectedMask, claimedMask)?.let { m ->
            val freq = when (m.groupValues[1].lowercase(Locale.ROOT)) {
                "daily" -> RecurrenceFrequency.DAILY
                "weekly" -> RecurrenceFrequency.WEEKLY
                "monthly" -> RecurrenceFrequency.MONTHLY
                "yearly" -> RecurrenceFrequency.YEARLY
                else -> return null
            }
            return SpanMatch(RecurrenceRule(freq, 1, anchorMode = RecurrenceAnchorMode.SCHEDULED), m.range)
        }
        return null
    }

    private fun extractDate(
        input: String,
        referenceDate: LocalDate,
        config: QuickAddParserConfig,
        protectedMask: BooleanArray,
        claimedMask: BooleanArray
    ): SpanMatch<LocalDate>? {
        val isoRegex = Regex("""(?i)\b(?:on\s+)?(\d{4})-(\d{2})-(\d{2})\b""")
        for (m in isoRegex.findAll(input)) {
            if (!isRangeAvailable(m.range, protectedMask, claimedMask)) continue
            val y = m.groupValues[1].toIntOrNull() ?: continue
            val mo = m.groupValues[2].toIntOrNull() ?: continue
            val d = m.groupValues[3].toIntOrNull() ?: continue
            val maxD = if (mo in 1..12) Month.of(mo).length(Year.isLeap(y.toLong())) else continue
            if (d in 1..maxD) return SpanMatch(LocalDate.of(y, mo, d), m.range)
        }

        val relRegex = Regex("""(?i)\b(today|tomorrow|tmrw|yesterday)\b""")
        findFirstAvailable(relRegex, input, protectedMask, claimedMask)?.let { m ->
            val date = when (m.groupValues[1].lowercase(Locale.ROOT)) {
                "today" -> referenceDate
                "tomorrow", "tmrw" -> referenceDate.plusDays(1)
                else -> referenceDate.minusDays(1)
            }
            return SpanMatch(date, m.range)
        }

        val weekdayRegex = Regex("""(?i)\b(?:(this|next)\s+)?(monday|mon|tuesday|tue|wednesday|wed|thursday|thu|friday|fri|saturday|sat|sunday|sun)\b""")
        findFirstAvailable(weekdayRegex, input, protectedMask, claimedMask)?.let { m ->
            val dow = parseWeekday(m.groupValues[2]) ?: return null
            val date = when (m.groupValues[1].lowercase(Locale.ROOT)) {
                "this" -> referenceDate.with(TemporalAdjusters.nextOrSame(dow))
                "next" -> referenceDate.with(TemporalAdjusters.next(config.weekStart)).with(TemporalAdjusters.nextOrSame(dow))
                else -> referenceDate.with(TemporalAdjusters.next(dow))
            }
            return SpanMatch(date, m.range)
        }
        return null
    }

    private fun extractTime(input: String, protectedMask: BooleanArray, claimedMask: BooleanArray): SpanMatch<LocalTime>? {
        val twelveHour = Regex("""(?i)\b(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm)\b""")
        for (m in twelveHour.findAll(input)) {
            if (!isRangeAvailable(m.range, protectedMask, claimedMask)) continue
            val h = m.groupValues[1].toIntOrNull() ?: continue
            val min = m.groupValues[2].ifEmpty { "0" }.toIntOrNull() ?: continue
            if (h !in 1..12 || min !in 0..59) continue
            val h24 = when {
                m.groupValues[3].equals("am", true) && h == 12 -> 0
                m.groupValues[3].equals("am", true) -> h
                h == 12 -> 12
                else -> h + 12
            }
            return SpanMatch(LocalTime.of(h24, min), m.range)
        }

        val twentyFourHour = Regex("""(?i)\b(?:at\s+)?(\d{1,2}):(\d{2})\b""")
        for (m in twentyFourHour.findAll(input)) {
            if (!isRangeAvailable(m.range, protectedMask, claimedMask)) continue
            val h = m.groupValues[1].toIntOrNull() ?: continue
            val min = m.groupValues[2].toIntOrNull() ?: continue
            if (h in 0..23 && min in 0..59) return SpanMatch(LocalTime.of(h, min), m.range)
        }
        return null
    }

    private fun extractEstimate(input: String, protectedMask: BooleanArray, claimedMask: BooleanArray): SpanMatch<Int>? {
        val compound = Regex("""(?i)(?:~|\bfor\s+|\b)(\d{1,2})\s*h(?:rs?|ours?)?\s*(\d{1,2})\s*m(?:ins?|inutes?)?\b""")
        for (m in compound.findAll(input)) {
            if (!isRangeAvailable(m.range, protectedMask, claimedMask)) continue
            val total = (m.groupValues[1].toIntOrNull() ?: continue) * 60 + (m.groupValues[2].toIntOrNull() ?: continue)
            if (total in 1..1440) return SpanMatch(total, m.range)
        }
        val explicit = Regex("""(?i)\b(\d{1,3})\s*(min|mins|minute|minutes|hr|hrs|hour|hours)\b""")
        for (m in explicit.findAll(input)) {
            if (!isRangeAvailable(m.range, protectedMask, claimedMask)) continue
            val n = m.groupValues[1].toIntOrNull() ?: continue
            val total = if (m.groupValues[2].startsWith("h", true)) n * 60 else n
            if (total in 1..1440) return SpanMatch(total, m.range)
        }
        return null
    }

    private fun extractPriority(input: String, protectedMask: BooleanArray, claimedMask: BooleanArray): SpanMatch<ParsedPriority>? {
        val regex = Regex("""(?i)(?<!\S)(!(?:critical|high|normal|low)|p[1-4])(?!\S)""")
        for (m in regex.findAll(input)) {
            if (!isRangeAvailable(m.range, protectedMask, claimedMask)) continue
            val p = when (m.groupValues[1].lowercase(Locale.ROOT)) {
                "!critical", "p1" -> ParsedPriority.CRITICAL
                "!high", "p2" -> ParsedPriority.HIGH
                "!normal", "p3" -> ParsedPriority.NORMAL
                "!low", "p4" -> ParsedPriority.LOW
                else -> null
            } ?: continue
            return SpanMatch(p, m.range)
        }
        return null
    }

    private fun extractProject(input: String, protectedMask: BooleanArray, claimedMask: BooleanArray): SpanMatch<String>? {
        val regex = Regex("""(?<!\S)@([A-Za-z0-9][A-Za-z0-9_-]{0,31})(?!\S)""")
        for (m in regex.findAll(input)) {
            if (!isRangeAvailable(m.range, protectedMask, claimedMask)) continue
            return SpanMatch(m.groupValues[1], m.range)
        }
        return null
    }

    private fun extractTags(input: String, protectedMask: BooleanArray, claimedMask: BooleanArray): List<SpanMatch<String>> {
        val regex = Regex("""(?<!\S)#([A-Za-z0-9][A-Za-z0-9_-]{0,31})(?!\S)""")
        return regex.findAll(input).filter { isRangeAvailable(it.range, protectedMask, claimedMask) }
            .map { SpanMatch(it.groupValues[1], it.range) }.toList()
    }

    private fun inferFirstDateFromRecurrence(rule: RecurrenceRule, referenceDate: LocalDate): LocalDate {
        val pattern = rule.monthlyPattern
        if (rule.frequency == RecurrenceFrequency.MONTHLY && pattern is MonthlyPattern.DayOfMonth) {
            val ym = YearMonth.from(referenceDate)
            val thisMonth = ym.atDay(pattern.day.coerceIn(1, ym.lengthOfMonth()))
            return if (!thisMonth.isBefore(referenceDate)) thisMonth else {
                val nextYm = ym.plusMonths(1)
                nextYm.atDay(pattern.day.coerceIn(1, nextYm.lengthOfMonth()))
            }
        }
        return referenceDate
    }

    private fun parseWeekday(token: String): DayOfWeek? = when (token.lowercase(Locale.ROOT)) {
        "mon", "monday" -> DayOfWeek.MONDAY
        "tue", "tuesday" -> DayOfWeek.TUESDAY
        "wed", "wednesday" -> DayOfWeek.WEDNESDAY
        "thu", "thursday" -> DayOfWeek.THURSDAY
        "fri", "friday" -> DayOfWeek.FRIDAY
        "sat", "saturday" -> DayOfWeek.SATURDAY
        "sun", "sunday" -> DayOfWeek.SUNDAY
        else -> null
    }

    private fun formatDateLabel(date: LocalDate, ref: LocalDate): String = when (date) {
        ref -> "Today"
        ref.plusDays(1) -> "Tomorrow"
        ref.minusDays(1) -> "Yesterday"
        else -> "${date.month.getDisplayName(TextStyle.SHORT, Locale.US)} ${date.dayOfMonth}"
    }

    private fun formatTimeLabel(time: LocalTime, use24h: Boolean): String = if (use24h) {
        String.format(Locale.US, "%02d:%02d", time.hour, time.minute)
    } else {
        val suffix = if (time.hour < 12) "AM" else "PM"
        val h12 = when {
            time.hour == 0 -> 12
            time.hour > 12 -> time.hour - 12
            else -> time.hour
        }
        if (time.minute == 0) "$h12 $suffix" else String.format(Locale.US, "%d:%02d %s", h12, time.minute, suffix)
    }

    private fun formatRecurrenceLabel(rule: RecurrenceRule): String = when {
        rule.frequency == RecurrenceFrequency.MONTHLY && rule.monthlyPattern is MonthlyPattern.DayOfMonth ->
            "Monthly on ${rule.monthlyPattern.day}"
        else -> rule.frequency.name.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase() }
    }

    private fun buildQuotedMask(input: String): BooleanArray {
        val mask = BooleanArray(input.length)
        var start = -1
        for (i in input.indices) {
            if (input[i] == '"') {
                if (start == -1) start = i else {
                    for (j in start..i) mask[j] = true
                    start = -1
                }
            }
        }
        return mask
    }

    private fun buildCleanedTitle(input: String, claimedMask: BooleanArray): String = buildString(input.length) {
        for (i in input.indices) append(if (!claimedMask[i]) input[i] else ' ')
    }.replace("\"", "").replace(Regex("""\s+"""), " ").trim()

    private fun findFirstAvailable(regex: Regex, input: String, protectedMask: BooleanArray, claimedMask: BooleanArray): MatchResult? =
        regex.findAll(input).firstOrNull { isRangeAvailable(it.range, protectedMask, claimedMask) }

    private fun isRangeAvailable(range: IntRange, protectedMask: BooleanArray, claimedMask: BooleanArray): Boolean =
        range.all { !protectedMask[it] && !claimedMask[it] }

    private fun markClaimed(claimedMask: BooleanArray, range: IntRange) {
        for (i in range) claimedMask[i] = true
    }
}
