package com.sztorm.notecalendar.ui.components.preferences

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubpreferenceScreen(
    title: @Composable () -> Unit,
    navigationIcon: @Composable (() -> Unit),
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable (RowScope.() -> Unit) = {},
    allowExpansion: Boolean = true,
    topBarCollapsedColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    topBarExpandedColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable (paddingValues: PaddingValues) -> Unit
) = Scaffold(
    topBar = {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            MaterialTheme(
                typography = MaterialTheme.typography.copy(
                    headlineMedium = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = if (allowExpansion) 36.sp else 22.sp
                    ),
                    titleLarge = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp
                    )
                )
            ) {
                LargeTopAppBar(
                    title = title,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                    collapsedHeight = 60.dp,
                    expandedHeight = 164.dp,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarExpandedColor,
                        scrolledContainerColor = topBarCollapsedColor,
                    )
                )
            }
        }
    },
    content = content
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubpreferenceScreen(
    title: String,
    navigationIcon: Painter,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    navigationContentDescription: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    topBarCollapsedColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    topBarExpandedColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    SubpreferenceScreen(
        title = {
            Text(
                text = title,
                color = titleColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    painter = navigationIcon,
                    contentDescription = navigationContentDescription,
                    tint = iconTint
                )
            }
        },
        scrollBehavior = scrollBehavior,
        topBarCollapsedColor = topBarCollapsedColor,
        topBarExpandedColor = topBarExpandedColor
    ) { paddingValues ->
        Column(
            modifier
                .fillMaxWidth()
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(scrollState)
        ) {
            this.content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LazySubpreferenceScreen(
    title: String,
    navigationIcon: Painter,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    navigationContentDescription: String? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    topBarCollapsedColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    topBarExpandedColor: Color = MaterialTheme.colorScheme.surface,
    content: LazyListScope.() -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    SubpreferenceScreen(
        title = {
            Text(
                text = title,
                color = titleColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    painter = navigationIcon,
                    contentDescription = navigationContentDescription,
                    tint = iconTint
                )
            }
        },
        scrollBehavior = scrollBehavior,
        topBarCollapsedColor = topBarCollapsedColor,
        topBarExpandedColor = topBarExpandedColor
    ) { paddingValues ->
        LazyColumn(
            state = state,
            contentPadding = contentPadding,
            modifier = modifier
                .fillMaxWidth()
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        ) {
            this.content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableSubpreferenceScreen(
    title: String,
    query: String,
    searchMode: Boolean,
    navigationIcon: Painter,
    searchIcon: Painter,
    onNavigateUp: () -> Unit,
    onSearchModeEnter: () -> Unit,
    onSearchModeExit: () -> Unit,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    queryPlaceholder: String = "",
    onQueryClear: (() -> Unit)? = null,
    clearSearchIcon: Painter? = null,
    navigationContentDescription: String? = null,
    searchEnterContentDescription: String? = null,
    clearSearchContentDescription: String? = null,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    topBarCollapsedColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    topBarExpandedColor: Color = MaterialTheme.colorScheme.surface,
    placeholderColor: Color = MaterialTheme.colorScheme.outline,
    content: LazyListScope.() -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        state = topAppBarState,
        canScroll = { !searchMode }
    )
    SubpreferenceScreen(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (searchMode) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = { Text(text = queryPlaceholder) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions =
                            KeyboardActions(onSearch = { keyboardController?.hide() }),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            errorBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            disabledBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedPlaceholderColor = placeholderColor,
                            unfocusedPlaceholderColor = placeholderColor
                        )
                    )
                } else {
                    Text(
                        text = title,
                        color = titleColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 0.dp)
                    )
                }
            }
        },
        actions = {
            if (searchMode) {
                if (onQueryClear != null && clearSearchIcon != null) {
                    IconButton(onClick = onQueryClear) {
                        Icon(
                            painter = clearSearchIcon,
                            contentDescription = clearSearchContentDescription,
                            tint = iconTint
                        )
                    }
                }
            } else {
                IconButton(
                    onClick = {
                        onSearchModeEnter()
                        topAppBarState.heightOffset = topAppBarState.heightOffsetLimit
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = searchIcon,
                            contentDescription = searchEnterContentDescription,
                            tint = iconTint
                        )
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = if (searchMode) onSearchModeExit else onNavigateUp) {
                Icon(
                    painter = navigationIcon,
                    contentDescription = navigationContentDescription,
                    tint = iconTint
                )
            }
        },
        allowExpansion = !searchMode,
        scrollBehavior = scrollBehavior,
        topBarCollapsedColor = topBarCollapsedColor,
        topBarExpandedColor = topBarExpandedColor
    ) { paddingValues ->
        LazyColumn(
            state = state,
            contentPadding = contentPadding,
            modifier = modifier
                .fillMaxWidth()
                .padding(paddingValues)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        ) {
            this.content()
        }
    }
}