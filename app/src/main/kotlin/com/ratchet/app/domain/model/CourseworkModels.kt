package com.ratchet.app.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class CourseworkType {
    ASSIGNMENT,
    PROJECT
}

enum class CourseworkStatus {
    NOT_STARTED,
    IN_PROGRESS,
    SUBMITTED
}

data class CourseworkSummary(
    val id: String,
    val title: String,
    val type: CourseworkType,
    val course: String,
    val deadlineDate: LocalDate,
    val status: CourseworkStatus
) {
    fun daysLeft(asOfDate: LocalDate): Long =
        ChronoUnit.DAYS.between(asOfDate, deadlineDate)

    fun isOverdue(asOfDate: LocalDate): Boolean =
        status != CourseworkStatus.SUBMITTED && deadlineDate.isBefore(asOfDate)
}
