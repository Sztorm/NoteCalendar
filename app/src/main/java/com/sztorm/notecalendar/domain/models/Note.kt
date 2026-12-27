package com.sztorm.notecalendar.domain.models

import com.sztorm.notecalendar.core.common.parseLocalDateOrNull
import com.sztorm.notecalendar.core.common.parseOffsetDateTimeOrNull
import com.sztorm.notecalendar.data.models.NoteData
import java.time.LocalDate
import java.time.OffsetDateTime

data class Note(
    val date: LocalDate,
    val text: String,
    val reminderDateTime: OffsetDateTime? = null
) {
    fun toNoteData() = NoteData(date.toString(), text, reminderDateTime?.toString() ?: "")

    fun toReminderNoteOrNull() = reminderDateTime?.let { ReminderNote(date, text, it) }
}

fun NoteData.toNoteOrNull() = parseLocalDateOrNull(date)?.let { date ->
    Note(
        date = date,
        text = text,
        reminderDateTime = reminderDateTime
            .ifEmpty { null }
            ?.let { parseOffsetDateTimeOrNull(it) }
    )
}