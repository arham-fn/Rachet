package com.ratchet.app.domain.parser

import com.ratchet.app.domain.recurrence.RecurrenceRule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

enum class ParsedPriority(val level: Int) {
    LOW(0),
    NORMAL(1),
    HIGH(2),
    CRITICAL(3)
}

enum class DateOrder {
    DMY,
    MDY
}

enum class ChipKind {
    DUE_DATE,
    DUE_TIME,
    RECURRENCE,
    ESTIMATE,
    PRIORITY,
    PROJECT,
    TAG
}

data class ParsedChip(
    val kind: ChipKind,
    val label: String,
    val rawText: String,
    val range: IntRange
)

data class QuickAddParserConfig(
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val dateOrder: DateOrder = DateOrder.DMY,
    val use24HourLabels: Boolean = true,
    val morningTime: LocalTime = LocalTime.of(9, 0),
    val afternoonTime: LocalTime = LocalTime.of(14, 0),
    val eveningTime: LocalTime = LocalTime.of(18, 0),
    val nightTime: LocalTime = LocalTime.of(20, 0)
)

data class QuickAddParseResult(
    val rawInput: String,
    val title: String,
    val dueDate: LocalDate? = null,
    val isDueDateInferredFromRecurrence: Boolean = false,
    val dueTime: LocalTime? = null,
    val recurrence: RecurrenceRule? = null,
    val estimateMinutes: Int? = null,
    val priority: ParsedPriority? = null,
    val projectName: String? = null,
    val tags: List<String> = emptyList(),
    val chips: List<ParsedChip> = emptyList()
) {
    val isValid: Boolean
        get() = title.isNotBlank()
}
