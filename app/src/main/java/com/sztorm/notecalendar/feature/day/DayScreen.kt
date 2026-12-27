package com.sztorm.notecalendar.feature.day

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sztorm.notecalendar.R
import com.sztorm.notecalendar.core.common.Corner
import com.sztorm.notecalendar.core.common.getLocalizedGenitiveCaseName
import com.sztorm.notecalendar.core.common.getLocalizedName
import com.sztorm.notecalendar.core.common.parseOffsetDateTimeOrNull
import com.sztorm.notecalendar.core.common.remainingDurationFromNow
import com.sztorm.notecalendar.core.logging.AppLogger
import com.sztorm.notecalendar.data.models.NoteData
import com.sztorm.notecalendar.domain.models.ReminderNote
import com.sztorm.notecalendar.domain.repositories.NoteRepository
import com.sztorm.notecalendar.feature.app.AppEvent
import com.sztorm.notecalendar.feature.app.AppViewModel
import com.sztorm.notecalendar.feature.settings.theme.cardColors
import com.sztorm.notecalendar.feature.settings.theme.datePickerColors
import com.sztorm.notecalendar.feature.settings.theme.markdownColors
import com.sztorm.notecalendar.feature.settings.theme.textButtonColors
import com.sztorm.notecalendar.feature.settings.theme.timePickerColors
import com.sztorm.notecalendar.platform.notifications.AppNotificationManager
import com.sztorm.notecalendar.platform.permissions.AppPermission
import com.sztorm.notecalendar.platform.permissions.AppPermissionManager
import com.sztorm.notecalendar.ui.components.ActionButton
import com.sztorm.notecalendar.ui.components.DateTimePickerDialog
import com.sztorm.notecalendar.ui.components.DateTimePickerTab
import com.sztorm.notecalendar.ui.components.DatesFrom
import com.sztorm.notecalendar.ui.components.DayNote
import com.sztorm.notecalendar.ui.components.InfiniteHorizontalPager
import com.sztorm.notecalendar.ui.components.TimedContent
import com.sztorm.notecalendar.ui.theme.scaledMarkdownTypography
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import kotlin.time.Duration as KotlinDuration

@Composable
fun DayScreen(
    logger: AppLogger,
    appViewModel: AppViewModel,
    permissionManager: AppPermissionManager,
    notificationManager: AppNotificationManager,
    noteRepository: NoteRepository,
    isCreateOrEditRequested: Boolean = false
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val initialDate = appViewModel.state.dayScreenDate
    val prevNoteData by produceState<NoteData?>(null) {
        value = noteRepository.getBy(initialDate.minusDays(1))
    }
    val currNoteData by produceState<NoteData?>(null) {
        value = noteRepository.getBy(initialDate)
    }
    val nextNoteData by produceState<NoteData?>(null) {
        value = noteRepository.getBy(initialDate.plusDays(1))
    }
    val currNote = currNoteData?.let { noteData ->
        DayScreenNote(
            date = initialDate,
            textValue = TextFieldValue(text = noteData.text),
            reminderDateTime = noteData.reminderDateTime
                .ifEmpty { null }
                ?.let { parseOffsetDateTimeOrNull(it) }
        )
    }
    val viewModel = viewModel<DayScreenViewModel>(
        factory = DayScreenViewModelFactory(
            initialState = DayScreenState(
                uiState = DayUiState.Viewing,
                initialDate = initialDate,
                note = currNote,
                prevNote = prevNoteData?.let { noteData ->
                    DayScreenNote(
                        date = initialDate.minusDays(1),
                        textValue = TextFieldValue(text = noteData.text),
                        reminderDateTime = noteData.reminderDateTime
                            .ifEmpty { null }
                            ?.let { parseOffsetDateTimeOrNull(it) }
                    )
                },
                nextNote = nextNoteData?.let { noteData ->
                    DayScreenNote(
                        date = initialDate.plusDays(1),
                        textValue = TextFieldValue(text = noteData.text),
                        reminderDateTime = noteData.reminderDateTime
                            .ifEmpty { null }
                            ?.let { parseOffsetDateTimeOrNull(it) }
                    )
                },
                noteBackup = null,
                reminderDateTime = ReminderDateTime.now(),
                remainingReminderTime = currNote?.reminderDateTime?.remainingDurationFromNow(),
                haveReminderPermissionsBeenDenied = false
            )
        )
    )
    val focusRequester = remember { FocusRequester() }

    Box(modifier = Modifier.fillMaxSize()) {
        InfiniteHorizontalPager(
            verticalAlignment = Alignment.Top,
            key = { viewModel.state.initialDate.plusDays(it.toLong()) },
            userScrollEnabled = viewModel.state.uiState == DayUiState.Viewing,
            onPageChange = { page ->
                val date = viewModel.state.initialDate.plusDays(page.toLong())
                val currentNoteData = noteRepository.getBy(date)
                appViewModel.onEvent(AppEvent.DayScreenDateChange(date))
                viewModel.onEvent(
                    DayScreenEvent.DateChange(
                        note = currentNoteData?.let { noteData ->
                            DayScreenNote(
                                date = date,
                                textValue = TextFieldValue(text = noteData.text),
                                reminderDateTime = noteData.reminderDateTime
                                    .ifEmpty { null }
                                    ?.let { parseOffsetDateTimeOrNull(it) }
                            )
                        },
                        prevNote = noteRepository
                            .getBy(date.minusDays(1))?.let { noteData ->
                                DayScreenNote(
                                    date = date.minusDays(1),
                                    textValue = TextFieldValue(text = noteData.text),
                                    reminderDateTime = noteData.reminderDateTime
                                        .ifEmpty { null }
                                        ?.let { parseOffsetDateTimeOrNull(it) }
                                )
                            },
                        nextNote = noteRepository
                            .getBy(date.plusDays(1))?.let { noteData ->
                                DayScreenNote(
                                    date = date.plusDays(1),
                                    textValue = TextFieldValue(text = noteData.text),
                                    reminderDateTime = noteData.reminderDateTime
                                        .ifEmpty { null }
                                        ?.let { parseOffsetDateTimeOrNull(it) }
                                )
                            },
                    )
                )
                viewModel.onEvent(
                    DayScreenEvent.UiStateChange(DayUiState.Viewing)
                )
            }
        ) {
            val date = viewModel.state.initialDate.plusDays(it.toLong())

            DayPageLayout(
                logger = logger,
                modifier = Modifier.fillMaxSize(),
                appViewModel = appViewModel,
                viewModel = viewModel,
                focusRequester = focusRequester,
                date = date
            )
        }
        ActionButtons(
            logger = logger,
            appViewModel = appViewModel,
            viewModel = viewModel,
            noteRepository = noteRepository,
            permissionManager = permissionManager,
            notificationManager = notificationManager,
            focusRequester = focusRequester
        )
    }
    LaunchedEffect(isCreateOrEditRequested) {
        if (isCreateOrEditRequested) {
            val note = viewModel.state.note

            if (note == null) {
                viewModel.onEvent(
                    DayScreenEvent.UiStateChange(DayUiState.AddingNote)
                )
                viewModel.onEvent(
                    DayScreenEvent.NoteChange(
                        DayScreenNote(
                            date = appViewModel.state.dayScreenDate,
                            textValue = TextFieldValue()
                        )
                    )
                )
            } else {
                viewModel.onEvent(
                    DayScreenEvent.UiStateChange(DayUiState.EditingNote)
                )
                viewModel.onEvent(
                    DayScreenEvent.NoteChange(
                        DayScreenNote(
                            date = note.date,
                            textValue = note.textValue.copy(
                                selection = TextRange(note.textValue.text.length)
                            ),
                            reminderDateTime = note.reminderDateTime
                        )
                    )
                )
            }
            keyboardController?.show()
        }
    }
}

private fun showNotificationPermissionDeniedToast(context: Context) = Toast
    .makeText(
        context,
        context.getString(R.string.Message_NotificationPermissionDenied),
        Toast.LENGTH_SHORT
    ).show()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BoxScope.ActionButtons(
    @Suppress("unused") logger: AppLogger,
    appViewModel: AppViewModel,
    viewModel: DayScreenViewModel,
    noteRepository: NoteRepository,
    permissionManager: AppPermissionManager,
    notificationManager: AppNotificationManager,
    focusRequester: FocusRequester
) {
    val themeColors = appViewModel.state.themeColors
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showReminderTimePicker by remember { mutableStateOf(false) }
    val deleteReminder = {
        val note = viewModel.state.note
        val noteData = note?.let { noteRepository.getBy(it.date) }

        if (note != null && noteData != null) {
            noteRepository.update(noteData.copy(reminderDateTime = ""))
            viewModel.onEvent(
                DayScreenEvent.NoteChange(
                    note.copy(reminderDateTime = null)
                )
            )
        }
    }
    val onReminderDialogValueChange = { dateTime: LocalDateTime ->
        viewModel.onEvent(
            DayScreenEvent.ReminderDateTimeChange(
                ReminderDateTime(
                    dateTime = dateTime,
                    isSelectionInPast = dateTime <= LocalDateTime.now()
                )
            )
        )
    }
    val onReminderDialogConfirm = { dateTime: LocalDateTime ->
        showReminderTimePicker = false
        val offsetNow = OffsetDateTime.now()
        val correctedDateTime =
            if (viewModel.state.reminderDateTime.isSelectionInPast) dateTime.plusDays(1)
            else dateTime
        val reminderDateTime = OffsetDateTime.of(correctedDateTime, offsetNow.offset)
        val note = viewModel.state.note

        if (note != null) {
            val noteData = noteRepository.getBy(note.date)

            if (noteData != null) {
                notificationManager.tryScheduleNotification(
                    note = ReminderNote(note.date, note.textValue.text, reminderDateTime),
                    permissionManager = permissionManager,
                    coroutineScope = coroutineScope
                ) { isSuccess ->
                    if (isSuccess) {
                        viewModel.onEvent(
                            DayScreenEvent.ReminderPermissionsChange(false)
                        )
                        noteRepository
                            .update(noteData.copy(reminderDateTime = reminderDateTime.toString()))
                        viewModel.onEvent(
                            DayScreenEvent.NoteChange(
                                note.copy(reminderDateTime = reminderDateTime)
                            )
                        )
                    } else {
                        if (viewModel.state.haveReminderPermissionsBeenDenied) {
                            permissionManager.requestNotifiactionsSettingsPermission { isGranted ->
                                if (isGranted) {
                                    notificationManager.tryScheduleNotification(
                                        note = ReminderNote(
                                            note.date,
                                            note.textValue.text,
                                            reminderDateTime
                                        ),
                                        permissionManager = permissionManager,
                                        coroutineScope = coroutineScope,
                                        onCompletion = {}
                                    )
                                    viewModel.onEvent(
                                        DayScreenEvent
                                            .ReminderPermissionsChange(false)
                                    )
                                    noteRepository.update(
                                        noteData.copy(
                                            reminderDateTime = reminderDateTime.toString()
                                        )
                                    )
                                    viewModel.onEvent(
                                        DayScreenEvent.NoteChange(
                                            note.copy(reminderDateTime = reminderDateTime)
                                        )
                                    )
                                } else {
                                    showNotificationPermissionDeniedToast(context)
                                }
                            }
                        } else {
                            showNotificationPermissionDeniedToast(context)
                            viewModel.onEvent(
                                DayScreenEvent.ReminderPermissionsChange(true)
                            )
                        }
                    }
                }
            }
        }
        showReminderTimePicker = false
        viewModel.onEvent(
            DayScreenEvent.UiStateChange(DayUiState.Viewing)
        )
    }
    val onReminderDialogDismiss = {
        showReminderTimePicker = false
    }
    val onAddOrEditReminderClick = {
        val note = viewModel.state.note

        if (note != null) {
            if (note.reminderDateTime == null) {
                showReminderTimePicker = true
                val noteDateTime = viewModel.state.note?.reminderDateTime?.toLocalDateTime()
                val now = LocalDateTime.now()
                val dateTime =
                    (noteDateTime ?: LocalDateTime.of(
                        appViewModel.state.dayScreenDate,
                        now.toLocalTime()
                    )).coerceAtLeast(now)

                viewModel.onEvent(
                    DayScreenEvent.ReminderDateTimeChange(
                        ReminderDateTime(
                            dateTime,
                            isSelectionInPast = now.year == dateTime.year &&
                                now.dayOfYear == dateTime.dayOfYear
                        )
                    )
                )
            } else {
                viewModel.onEvent(
                    DayScreenEvent.UiStateChange(
                        DayUiState.EditingReminder
                    )
                )
            }
        }
    }
    val onDeleteReminderClick = {
        deleteReminder()
        val note = viewModel.state.note

        if (note != null) {
            notificationManager.cancelScheduledNotification(note.date)
        }
        viewModel.onEvent(
            DayScreenEvent.UiStateChange(DayUiState.Viewing)
        )
    }
    val onCancelReminderEditClick = {
        viewModel.onEvent(
            DayScreenEvent.UiStateChange(DayUiState.Viewing)
        )
    }
    val onEditReminderDialogClick = {
        showReminderTimePicker = true
        val noteDateTime = viewModel.state.note?.reminderDateTime?.toLocalDateTime()
        val now = LocalDateTime.now()
        val dateTime =
            (noteDateTime ?: LocalDateTime.of(
                appViewModel.state.dayScreenDate,
                now.toLocalTime()
            )).coerceAtLeast(now)

        viewModel.onEvent(
            DayScreenEvent.ReminderDateTimeChange(
                ReminderDateTime(
                    dateTime,
                    isSelectionInPast = now.year == dateTime.year &&
                        now.dayOfYear == dateTime.dayOfYear
                )
            )
        )
    }
    val onUndoNoteDeletionClick = {
        val note = viewModel.state.noteBackup

        if (note != null) {
            val noteData = noteRepository.getBy(note.date)

            if (noteData == null) {
                noteRepository.add(
                    NoteData(
                        date = appViewModel.state.dayScreenDate.toString(),
                        text = note.textValue.text
                    )
                )
            } else {
                noteRepository.update(noteData.copy(text = note.textValue.text))
            }
            note.toReminderNoteOrNull()?.let {
                notificationManager.tryScheduleNotification(
                    note = it,
                    permissionManager = permissionManager,
                    coroutineScope = coroutineScope,
                    onCompletion = {}
                )
            }
        }
        viewModel.onEvent(
            DayScreenEvent.NoteChange(note)
        )
    }
    val onAddOrEditNoteClick = {
        val note = viewModel.state.note

        if (note == null) {
            viewModel.onEvent(
                DayScreenEvent.UiStateChange(DayUiState.AddingNote)
            )
            viewModel.onEvent(
                DayScreenEvent.NoteChange(
                    DayScreenNote(
                        date = appViewModel.state.dayScreenDate,
                        textValue = TextFieldValue()
                    )
                )
            )
        } else {
            viewModel.onEvent(
                DayScreenEvent.UiStateChange(DayUiState.EditingNote)
            )
            viewModel.onEvent(
                DayScreenEvent.NoteChange(
                    DayScreenNote(
                        date = note.date,
                        textValue = note.textValue.copy(
                            selection = TextRange(note.textValue.text.length)
                        ),
                        reminderDateTime = note.reminderDateTime
                    )
                )
            )
        }
    }
    val onDeleteNoteClick = {
        val note = viewModel.state.note
        val noteData = note?.let { noteRepository.getBy(it.date) }

        if (noteData != null) {
            noteRepository.delete(noteData)
            notificationManager.cancelScheduledNotification(note.date)
        }
        viewModel.onEvent(DayScreenEvent.NoteChange(null))
        viewModel.onEvent(
            DayScreenEvent.UiStateChange(DayUiState.Viewing)
        )
        focusRequester.freeFocus()
        keyboardController?.hide()
        focusManager.clearFocus()
    }
    val onCancelNoteEditClick = {
        val note = viewModel.state.note
        val noteMode = viewModel.state.uiState

        if (noteMode == DayUiState.EditingNote && note != null) {
            val noteData = noteRepository.getBy(note.date)

            if (noteData != null) {
                viewModel.onEvent(
                    DayScreenEvent.NoteChange(
                        DayScreenNote(
                            date = note.date,
                            textValue = TextFieldValue(noteData.text),
                            reminderDateTime = note.reminderDateTime
                        )
                    )
                )
            }
        } else if (noteMode == DayUiState.AddingNote) {
            viewModel.onEvent(DayScreenEvent.NoteChange(null))
        }
        viewModel.onEvent(
            DayScreenEvent.UiStateChange(DayUiState.Viewing)
        )
        focusRequester.freeFocus()
        keyboardController?.hide()
        focusManager.clearFocus()
    }
    val onAcceptNoteEditClick = {
        val note = viewModel.state.note

        if (note != null) {
            val noteData = note.let { noteRepository.getBy(it.date) }

            if (noteData == null) {
                noteRepository.add(
                    NoteData(
                        date = appViewModel.state.dayScreenDate.toString(),
                        text = note.textValue.text
                    )
                )
            } else {
                noteRepository.update(noteData.copy(text = note.textValue.text))
                note.toReminderNoteOrNull()?.let {
                    notificationManager.tryScheduleNotification(
                        note = it,
                        permissionManager = permissionManager,
                        coroutineScope = coroutineScope,
                        onCompletion = {}
                    )
                }
            }
            viewModel.onEvent(
                DayScreenEvent.NoteChange(
                    DayScreenNote(note.date, note.textValue, note.reminderDateTime)
                )
            )
            viewModel.onEvent(
                DayScreenEvent.UiStateChange(DayUiState.Viewing)
            )
            if (appViewModel.state.autoAddReminder) {
                val now = LocalDateTime.now()
                val dateTime = LocalDateTime.of(
                    appViewModel.state.dayScreenDate, appViewModel.state.defaultReminderTime
                )
                if (dateTime >= now) {
                    viewModel.onEvent(
                        DayScreenEvent.ReminderDateTimeChange(ReminderDateTime(dateTime))
                    )
                    onReminderDialogConfirm(dateTime)
                }
            }
        }
        focusRequester.freeFocus()
        keyboardController?.hide()
        focusManager.clearFocus()
    }
    Row(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(8.dp)
    ) {
        val reminderDateTime = viewModel.state.note?.reminderDateTime

        if (reminderDateTime != null) {
            if (reminderDateTime > OffsetDateTime.now()) {
                TimedContent(reminderDateTime) { remainingTime ->
                    viewModel.onEvent(
                        DayScreenEvent.ReminderRemainingTimeChange(remainingTime)
                    )
                    if (remainingTime == KotlinDuration.ZERO ||
                        !permissionManager.isGranted(AppPermission.PostNotifications)
                    ) {
                        deleteReminder()

                        if (viewModel.state.uiState == DayUiState.EditingReminder) {
                            viewModel.onEvent(
                                DayScreenEvent.UiStateChange(DayUiState.Viewing)
                            )
                        }
                        viewModel.onEvent(
                            DayScreenEvent.ReminderRemainingTimeChange(null)
                        )
                    }
                }
            } else {
                deleteReminder()
            }
        }
        ActionButton(
            onClick = onDeleteReminderClick,
            visible = viewModel.state.uiState == DayUiState.EditingReminder &&
                viewModel.state.note?.reminderDateTime != null,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(R.drawable.icon_outline_rounded_delete_forever),
            contentDescription = stringResource(R.string.DeleteReminder)
        )
        ActionButton(
            onClick = onCancelReminderEditClick,
            visible = viewModel.state.uiState == DayUiState.EditingReminder &&
                viewModel.state.note?.reminderDateTime != null,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(R.drawable.icon_outline_rounded_notifications_edit_off),
            contentDescription = stringResource(R.string.Cancel)
        )
        ActionButton(
            onClick = onEditReminderDialogClick,
            visible = viewModel.state.uiState == DayUiState.EditingReminder &&
                viewModel.state.note?.reminderDateTime != null,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(R.drawable.icon_outline_rounded_edit_notifications),
            contentDescription = stringResource(R.string.OpenReminderDialog)
        )
        ActionButton(
            onClick = onAddOrEditReminderClick,
            visible = viewModel.state.uiState == DayUiState.Viewing &&
                viewModel.state.note != null,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(
                        if (reminderDateTime == null) R.drawable.icon_outline_rounded_notification_add
                        else R.drawable.icon_outline_rounded_notifications
                    ),
                    contentDescription =
                        if (reminderDateTime == null) stringResource(R.string.AddReminder)
                        else stringResource(R.string.EditReminder)
                )
                val remainingTime = viewModel.state.remainingReminderTime

                if (viewModel.state.note?.reminderDateTime != null && remainingTime != null) {
                    Text(text = remainingTime.toComponents { days, hours, minutes, seconds, _ ->
                        when {
                            days != 0L -> "%02d:%02d:%02d:%02d".format(
                                Locale.current.platformLocale, days, hours, minutes, seconds
                            )

                            hours != 0 -> "%02d:%02d:%02d".format(
                                Locale.current.platformLocale, hours, minutes, seconds
                            )

                            else -> "%02d:%02d".format(
                                Locale.current.platformLocale, minutes, seconds
                            )
                        }
                    })
                }
            }
        }
        ActionButton(
            onClick = onUndoNoteDeletionClick,
            visible = viewModel.state.uiState == DayUiState.Viewing &&
                viewModel.state.note == null &&
                viewModel.state.noteBackup != null,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(R.drawable.icon_rounded_undo),
            contentDescription = stringResource(R.string.UndoDeletion)
        )
        ActionButton(
            onClick = onAddOrEditNoteClick,
            visible = viewModel.state.uiState == DayUiState.Viewing,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(
                if (viewModel.state.note == null) R.drawable.icon_rounded_plus
                else R.drawable.icon_outline_rounded_edit
            ),
            contentDescription =
                if (viewModel.state.note == null) stringResource(R.string.AddNote)
                else stringResource(R.string.EditNote)
        )
        ActionButton(
            onClick = onDeleteNoteClick,
            visible = viewModel.state.uiState == DayUiState.EditingNote,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(R.drawable.icon_outline_rounded_delete),
            contentDescription = stringResource(R.string.DeleteNote)
        )
        ActionButton(
            onClick = onCancelNoteEditClick,
            visible = viewModel.state.uiState == DayUiState.EditingNote ||
                viewModel.state.uiState == DayUiState.AddingNote,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(R.drawable.icon_outline_rounded_edit_off),
            contentDescription = stringResource(R.string.Cancel)
        )
        ActionButton(
            onClick = onAcceptNoteEditClick,
            visible = viewModel.state.uiState == DayUiState.EditingNote ||
                viewModel.state.uiState == DayUiState.AddingNote,
            containerColor = themeColors.primaryColor,
            contentColor = themeColors.buttonTextColor,
            icon = painterResource(R.drawable.icon_rounded_check),
            contentDescription = stringResource(R.string.Accept)
        )
    }
    if (showReminderTimePicker) {
        DateTimePickerDialog(
            title = stringResource(R.string.SetReminder),
            dateTime = viewModel.state.reminderDateTime.dateTime,
            onDateTimeChange = onReminderDialogValueChange,
            onConfirm = onReminderDialogConfirm,
            onDismiss = onReminderDialogDismiss,
            selectableDates = DatesFrom(LocalDate.now()),
            initialTab = DateTimePickerTab.Time,
            buttonColors = themeColors.textButtonColors(),
            dialogColors = themeColors.cardColors(),
            datePickerColors = themeColors.datePickerColors(),
            timePickerColors = themeColors.timePickerColors(),
            dateText = {
                Text(text = buildAnnotatedString {
                    append(it)
                    if (viewModel.state.reminderDateTime.isSelectionInPast) {
                        withStyle(SpanStyle(color = themeColors.primaryColor)) {
                            append(" +1")
                        }
                    }
                })
            }
        )
    }
}

@Composable
private fun DayDateText(
    date: LocalDate,
    textColor: Color,
    todayTextColor: Color,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val size = maxHeight

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.weight(0.06f))
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = with(density) { (size * 0.52f).toSp() },
                maxLines = 1,
                color = todayTextColor,
                modifier = Modifier.weight(0.57f)
            )
            Text(
                text = date.month.getLocalizedGenitiveCaseName(),
                fontSize = with(density) { (size * 0.14f).toSp() },
                maxLines = 1,
                color = textColor,
                modifier = Modifier.weight(0.18f)
            )
            Text(
                text = date.dayOfWeek.getLocalizedName(),
                fontSize = with(density) { (size * 0.09f).toSp() },
                maxLines = 1,
                color = textColor,
                modifier = Modifier.weight(0.13f)
            )
            Spacer(modifier = Modifier.weight(0.06f))
        }
    }
}

@Composable
private fun DayNote(
    appViewModel: AppViewModel,
    viewModel: DayScreenViewModel,
    focusRequester: FocusRequester,
    date: LocalDate,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val themeColors = appViewModel.state.themeColors
    val dayScreenDate = appViewModel.state.dayScreenDate
    val note = when {
        date > dayScreenDate -> viewModel.state.nextNote
        date < dayScreenDate -> viewModel.state.prevNote
        else -> viewModel.state.note
    }
    Column(
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
        modifier = modifier.fillMaxWidth()
    ) {
        AnimatedVisibility(
            visible = note != null ||
                viewModel.state.uiState == DayUiState.EditingNote ||
                viewModel.state.uiState == DayUiState.AddingNote,
            enter = scaleIn() + expandIn(),
            exit = shrinkOut() + scaleOut(),
        ) {
            DayNote(
                color = themeColors.noteColor,
                foldedCornerTint = themeColors.noteColorVariant,
                foldedCornerPosition =
                    if (LocalLayoutDirection.current == LayoutDirection.Ltr) Corner.TopEnd
                    else Corner.TopStart,
                foldedCornerWidth = 32.dp,
                foldedCornerShadowWidth = 1.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                if (note != null) {
                    val isReadOnly = viewModel.state.uiState != DayUiState.AddingNote &&
                        viewModel.state.uiState != DayUiState.EditingNote
                    val fontSize = appViewModel.state.noteFontSize.value

                    NoteText(
                        text = note.textValue,
                        onTextChange = {
                            val actionType = viewModel.state.uiState

                            if (actionType == DayUiState.AddingNote ||
                                actionType == DayUiState.EditingNote
                            ) {
                                viewModel.onEvent(
                                    DayScreenEvent.NoteChange(
                                        DayScreenNote(
                                            date = date,
                                            textValue = it,
                                            reminderDateTime = note.reminderDateTime
                                        )
                                    )
                                )
                            }
                        },
                        displayMode = appViewModel.state.noteDisplayMode,
                        fontSize = fontSize,
                        lineHeight = fontSize * appViewModel.state.noteLineSpacing.fontScaleFactor,
                        markdownTypography = scaledMarkdownTypography(
                            fontScale = appViewModel.state.noteFontSize.value.value /
                                MaterialTheme.typography.bodyLarge.fontSize.value,
                            lineHeightScale = (appViewModel.state.noteFontSize.value *
                                appViewModel.state.noteLineSpacing.fontScaleFactor).value /
                                MaterialTheme.typography.bodyLarge.lineHeight.value
                        ),
                        readOnly = isReadOnly,
                        textColor = themeColors.noteTextColor,
                        cursorColor = themeColors.secondaryColor,
                        markdownColors = themeColors
                            .markdownColors(text = themeColors.noteTextColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 8.dp,
                                end = (24 + 8).dp,
                                top = 8.dp,
                                bottom = if (isReadOnly) 8.dp else (72 + 8).dp
                            )
                            .then(
                                if (isReadOnly || date != dayScreenDate) Modifier
                                else Modifier.focusRequester(focusRequester)
                            )
                    )
                    LaunchedEffect(viewModel.state.uiState) {
                        if (viewModel.state.uiState == DayUiState.EditingNote ||
                            viewModel.state.uiState == DayUiState.AddingNote
                        ) {
                            focusRequester.requestFocus()
                            keyboardController?.show()
                        } else {
                            focusRequester.freeFocus()
                            keyboardController?.hide()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayPageLayout(
    @Suppress("unused") logger: AppLogger,
    modifier: Modifier = Modifier,
    appViewModel: AppViewModel,
    viewModel: DayScreenViewModel,
    focusRequester: FocusRequester,
    date: LocalDate
) {
    val themeColors = appViewModel.state.themeColors

    Column(modifier = modifier) {
        DayDateText(
            date = date,
            textColor = themeColors.textColor,
            todayTextColor =
                if (date == LocalDate.now()) themeColors.secondaryColor
                else themeColors.textColor,
            modifier = Modifier.weight(0.375f)
        )
        DayNote(
            appViewModel = appViewModel,
            viewModel = viewModel,
            focusRequester = focusRequester,
            date = date,
            modifier = Modifier.weight(0.625f)
        )
    }
}