package dev.blazelight.p4oc.ui.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import dev.blazelight.p4oc.domain.model.SessionConnectionState
import dev.blazelight.p4oc.domain.model.SessionPresence
import dev.blazelight.p4oc.ui.components.status.SessionStatusDot
import dev.blazelight.p4oc.ui.theme.Sizing
import dev.blazelight.p4oc.ui.theme.Spacing

/**
 * Tab bar showing all open tabs with indicators and close buttons.
 * Reuses visual language from SessionStatusBar.
 */
@Composable
fun TabBar(
    tabs: List<TabInstance>,
    activeTabId: String?,
    tabTitles: Map<String, String>,
    tabIcons: Map<String, ImageVector>,
    tabConnectionStates: Map<String, SessionConnectionState>,
    onTabClick: (String) -> Unit,
    onTabClose: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    // Auto-scroll to active tab when it changes
    LaunchedEffect(activeTabId) {
        val activeIndex = tabs.indexOfFirst { it.id == activeTabId }
        if (activeIndex >= 0) {
            listState.animateScrollToItem(activeIndex)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth().testTag("tab_bar"),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Sizing.tabBarHeight)
                .padding(horizontal = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                state = listState,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(
                    items = tabs,
                    key = { it.id }
                ) { tab ->
                    val isActive = tab.id == activeTabId
                    val title = tabTitles[tab.id] ?: "Tab"
                    val icon = tabIcons[tab.id] ?: Icons.Default.Tab
                    val connectionState = tabConnectionStates[tab.id]

                    TabIndicator(
                        title = title,
                        icon = icon,
                        connectionState = connectionState,
                        isActive = isActive,
                        onClick = { onTabClick(tab.id) },
                        onClose = { onTabClose(tab.id) }
                    )
                }
            }

            // Add button
            FilledTonalIconButton(
                onClick = onAddClick,
                modifier = Modifier.size(Sizing.iconButtonMd).testTag("tab_bar_add_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New tab",
                    modifier = Modifier.size(Sizing.iconMd)
                )
            }
        }
    }
}

/**
 * Individual tab indicator showing icon, title, state, and close button.
 */
@Composable
private fun TabIndicator(
    title: String,
    icon: ImageVector,
    connectionState: SessionConnectionState?,
    isActive: Boolean,
    onClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val needsAttention = connectionState == SessionPresence.AWAITING_INPUT

    val backgroundColor = when {
        needsAttention && !isActive -> MaterialTheme.colorScheme.tertiaryContainer
        isActive -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainer
    }

    Surface(
        modifier = modifier
            .height(Sizing.tabHeight)
            .clickable(onClick = onClick, role = Role.Tab),
        shape = MaterialTheme.shapes.extraLarge,
        color = backgroundColor,
        contentColor = if (isActive) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)
        ) {
            if (connectionState != null) {
                SessionStatusDot(
                    presence = connectionState,
                    size = if (isActive) Sizing.indicatorDotActive else Sizing.indicatorDot,
                )
            } else {
                // Icon for non-chat tabs
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(Sizing.iconXs),
                    tint = LocalContentColor.current
                )
            }

            // Truncated title
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    needsAttention -> MaterialTheme.colorScheme.onTertiaryContainer
                    else -> LocalContentColor.current
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = Sizing.panelWidthSm)
            )

            // Close button only shows on the active tab.
            if (isActive) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close tab",
                    modifier = Modifier
                        .size(Sizing.iconXs)
                        .clickable(onClick = onClose, role = Role.Button),
                    tint = LocalContentColor.current
                )
            }
        }
    }
}

/**
 * Helper to get appropriate icon for a screen route.
 */
fun getIconForRoute(route: String?): ImageVector {
    return when {
        route == null -> Icons.Default.Tab
        route == "sessions" -> Icons.AutoMirrored.Filled.List
        route.startsWith("chat/") -> Icons.AutoMirrored.Filled.Chat
        route == "files" || route.startsWith("files/") -> Icons.Default.Folder
        route.startsWith("terminal/") -> Icons.Default.Terminal
        route.startsWith("settings") -> Icons.Default.Settings
        route == "projects" -> Icons.Default.FolderOpen
        else -> Icons.Default.Tab
    }
}

/**
 * Helper to get appropriate title for a screen route.
 */
fun getTitleForRoute(
    route: String?,
    sessionTitle: String? = null,
    workspaceDirectory: String? = null,
): String {
    return when {
        route == null -> "Tab"
        route == "sessions" -> withWorkspaceSuffix("Sessions", workspaceDirectory)
        route.startsWith("sessions?") -> withWorkspaceSuffix("Sessions", workspaceDirectory)
        route.startsWith("chat/") -> withWorkspaceSuffix(sessionTitle ?: "Chat", workspaceDirectory)
        route == "files" -> workspaceBaseName(workspaceDirectory) ?: "Files"
        route.startsWith("files/") -> workspaceBaseName(workspaceDirectory) ?: "File"
        route.startsWith("terminal/") -> withWorkspaceSuffix(sessionTitle ?: "Terminal", workspaceDirectory)
        route == "settings" -> "Settings"
        route.startsWith("settings/") -> "Settings"
        route == "projects" -> "Projects"
        else -> "Tab"
    }
}

private fun withWorkspaceSuffix(title: String, workspaceDirectory: String?): String {
    val workspace = workspaceBaseName(workspaceDirectory) ?: return title
    return "$title · $workspace"
}

private fun workspaceBaseName(workspaceDirectory: String?): String? = workspaceDirectory
    ?.trimEnd('/')
    ?.substringAfterLast('/')
    ?.ifBlank { workspaceDirectory }
