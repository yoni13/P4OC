package dev.blazelight.p4oc.ui.components.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.blazelight.p4oc.R
import dev.blazelight.p4oc.domain.model.Command
import dev.blazelight.p4oc.ui.components.TuiLoadingIndicator
import dev.blazelight.p4oc.ui.theme.LocalOpenCodeTheme
import dev.blazelight.p4oc.ui.theme.Sizing
import dev.blazelight.p4oc.ui.theme.Spacing
import dev.blazelight.p4oc.ui.theme.TuiCodeFontSize

data class ModelOption(
    val key: String,
    val displayName: String
)

private fun nextCommandIndex(
    currentIndex: Int,
    delta: Int,
    commandCount: Int
): Int = (currentIndex + delta + commandCount) % commandCount

@Composable
fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    isLoading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false,
    queuedCount: Int = 0,
    onQueueMessage: () -> Unit = {},
    onAbort: () -> Unit = {},
    attachedFiles: List<SelectedFile> = emptyList(),
    onAttachClick: () -> Unit = {},
    onRemoveAttachment: (String) -> Unit = {},
    commands: List<Command> = emptyList(),
    isLoadingCommands: Boolean = false,
    commandLoadError: String? = null,
    onRetryCommands: () -> Unit = {},
    onCommandSelected: (Command) -> Unit = {},
    requestFocus: Boolean = false
) {
    val theme = LocalOpenCodeTheme.current
    val focusRequester = remember { FocusRequester() }
    var inputFieldValue by remember { mutableStateOf(TextFieldValue(value)) }

    LaunchedEffect(value) {
        if (value != inputFieldValue.text) {
            inputFieldValue = TextFieldValue(value)
        }
    }

    // Request focus when triggered
    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            try {
                focusRequester.requestFocus()
            } catch (e: Exception) {
                // Focus request can fail if not attached yet
            }
        }
    }

    // Determine button state
    val hasContent = value.isNotBlank() || attachedFiles.isNotEmpty()
    val queueIsFull = queuedCount >= 10
    val canSend = hasContent && enabled && !isLoading && !isBusy
    val canQueue = hasContent && enabled && isBusy && !queueIsFull
    val loadingDescription = stringResource(R.string.cd_loading)
    val sendDescription = stringResource(R.string.chat_action_send)
    val queueDescription = stringResource(R.string.chat_action_queue)
    val queueFullDescription = stringResource(R.string.chat_action_queue_full)
    val disconnectedDescription = stringResource(R.string.chat_disabled_disconnected)
    val emptyDescription = stringResource(R.string.chat_disabled_empty)
    val attachDescription = stringResource(R.string.chat_action_attach)
    val stopDescription = stringResource(R.string.chat_action_stop)
    val sendContentDescription = when {
        isLoading -> loadingDescription
        canSend -> sendDescription
        canQueue -> queueDescription
        queueIsFull -> queueFullDescription
        !enabled -> disconnectedDescription
        else -> emptyDescription
    }

    // Show slash commands popup when input starts with "/"
    val showSlashCommands = value.startsWith("/") && !value.contains(" ")
    val filteredCommands = remember(commands, value) {
        val searchTerm = value.removePrefix("/").lowercase()
        val matches = if (searchTerm.isEmpty()) {
            commands
        } else {
            commands.filter { cmd ->
                cmd.name.lowercase().contains(searchTerm) ||
                    cmd.description?.lowercase()?.contains(searchTerm) == true
            }
        }
        matches
    }
    var activeCommandIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(value, filteredCommands.size) {
        activeCommandIndex = activeCommandIndex.coerceIn(0, (filteredCommands.size - 1).coerceAtLeast(0))
    }

    fun selectActiveCommand(): Boolean {
        val command = filteredCommands.getOrNull(activeCommandIndex) ?: return false
        inputFieldValue = TextFieldValue("/${command.name} ")
        onValueChange(inputFieldValue.text)
        onCommandSelected(command)
        return true
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column {
                if (attachedFiles.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = Spacing.lg, vertical = Spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        attachedFiles.forEach { file ->
                            Surface(
                                shape = MaterialTheme.shapes.extraLarge,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .height(Sizing.chipHeight)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = Spacing.mdLg),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    Text(
                                        file.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = theme.text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = Sizing.panelWidthMd)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier
                                            .size(Sizing.iconSm)
                                            .clickable(role = Role.Button) {
                                                onRemoveAttachment(file.path)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .padding(horizontal = Spacing.md, vertical = Spacing.xs)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    if (enabled) {
                        IconButton(
                            onClick = onAttachClick,
                            modifier = Modifier
                                .size(Sizing.iconButtonMd)
                                .semantics { contentDescription = attachDescription }
                                .testTag("chat_attach_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = attachDescription,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = Sizing.textFieldHeightSm)
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                MaterialTheme.shapes.extraLarge
                            )
                            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                "Message",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = inputFieldValue,
                            onValueChange = { nextValue ->
                                inputFieldValue = nextValue
                                onValueChange(nextValue.text)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onPreviewKeyEvent { event ->
                                    if (!showSlashCommands || event.type != KeyEventType.KeyDown) {
                                        return@onPreviewKeyEvent false
                                    }
                                    when (event.key) {
                                        Key.DirectionDown -> {
                                            if (filteredCommands.isNotEmpty()) {
                                                activeCommandIndex = nextCommandIndex(
                                                    activeCommandIndex,
                                                    1,
                                                    filteredCommands.size
                                                )
                                            }
                                            true
                                        }
                                        Key.DirectionUp -> {
                                            if (filteredCommands.isNotEmpty()) {
                                                activeCommandIndex =
                                                    nextCommandIndex(
                                                        activeCommandIndex,
                                                        -1,
                                                        filteredCommands.size
                                                    )
                                            }
                                            true
                                        }
                                        Key.Tab, Key.Enter, Key.NumPadEnter -> selectActiveCommand()
                                        else -> false
                                    }
                                }
                                .testTag("chat_input"),
                            enabled = true,
                            textStyle = TextStyle(
                                fontSize = TuiCodeFontSize.xxl,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            maxLines = 4
                        )
                    }

                    if (isBusy) {
                        FilledTonalIconButton(
                            onClick = onAbort,
                            modifier = Modifier
                                .size(Sizing.iconButtonMd)
                                .semantics { contentDescription = stopDescription }
                                .testTag("chat_abort_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = stopDescription,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    FilledIconButton(
                        onClick = {
                            when {
                                canSend -> onSend()
                                canQueue -> onQueueMessage()
                                else -> return@FilledIconButton
                            }
                            focusRequester.requestFocus()
                        },
                        enabled = canSend || canQueue,
                        modifier = Modifier
                            .size(Sizing.iconButtonMd)
                            .semantics { contentDescription = sendContentDescription }
                            .testTag("send_button")
                    ) {
                        if (isLoading) {
                            TuiLoadingIndicator()
                        } else {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = sendContentDescription
                            )
                        }
                    }
                }
            }
        }

        // Overlay above the input bar so it doesn't push agent/model controls.
        if (showSlashCommands) {
            SlashCommandsPopup(
                state = SlashCommandsPopupState(
                    commands = commands,
                    filter = value,
                    isLoading = isLoadingCommands,
                    error = commandLoadError,
                    activeCommandName = filteredCommands.getOrNull(activeCommandIndex)?.name
                ),
                callbacks = SlashCommandsPopupCallbacks(
                    onRetry = onRetryCommands,
                    onCommandSelected = { command ->
                        // Replace the current text with the command
                        inputFieldValue = TextFieldValue("/${command.name} ")
                        onValueChange(inputFieldValue.text)
                        onCommandSelected(command)
                    },
                    onDismiss = { /* Keep popup open while typing */ }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.md)
            )
        }
    }
}
