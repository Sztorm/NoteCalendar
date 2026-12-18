package com.sztorm.notecalendar.feature.settings.licenses

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.util.withContext
import com.sztorm.notecalendar.R
import com.sztorm.notecalendar.feature.settings.theme.ThemeColors
import com.sztorm.notecalendar.ui.components.preferences.LazySubpreferenceScreen
import com.sztorm.notecalendar.ui.components.preferences.SearchableSubpreferenceScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
private fun LibraryListItem(
    library: Library,
    onClick: () -> Unit = {},
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    containerShape: Shape = RoundedCornerShape(4.dp),
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        shape = containerShape,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = library.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    color = contentColor,
                )
                library.artifactVersion?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor,
                    )
                }
            }
            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                val developerNames = library.developers.mapNotNull { dev ->
                    dev.name?.takeUnless { it.isBlank() }
                }
                Text(
                    text =
                        if (developerNames.isEmpty()) "?"
                        else developerNames.joinToString(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = contentColor
                )
            }
            Row(modifier = Modifier.padding(vertical = 8.dp)) {
                library.description?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor
                    )
                }
            }
            Row(modifier = Modifier.padding(top = 4.dp)) {
                Spacer(Modifier.weight(1f))
                Text(
                    text =
                        if (library.licenses.isEmpty()) "?"
                        else library.licenses.joinToString { it.name },
                    style = MaterialTheme.typography.bodyLarge,
                    color = contentColor
                )
            }
        }
    }
}

private fun listItemShape(index: Int, collectionSize: Int) = when {
    collectionSize == 1 -> RoundedCornerShape(size = 16.dp)
    index == 0 -> RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = 4.dp,
        bottomEnd = 4.dp
    )

    index == collectionSize - 1 -> RoundedCornerShape(
        topStart = 4.dp,
        topEnd = 4.dp,
        bottomStart = 16.dp,
        bottomEnd = 16.dp
    )

    else -> RoundedCornerShape(size = 4.dp)
}

@Composable
fun LibraryLicensesSettingsScreen(
    themeColors: ThemeColors,
    showSearch: Boolean = false,
    onNavigateUp: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val libs by produceState<Libs?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            Libs.Builder()
                .withContext(context)
                .build()
        }
    }
    val libraries = libs?.libraries.orEmpty()
    val title = stringResource(R.string.Settings_About_LibraryLicenses)

    if (showSearch) {
        var searchMode by rememberSaveable { mutableStateOf(false) }
        var query by rememberSaveable { mutableStateOf("") }
        val filteredLibraries = remember(libraries, query) {
            if (query.isBlank()) libraries
            else libraries.filter { it.name.contains(query.trim(), ignoreCase = true) }
        }
        SearchableSubpreferenceScreen(
            title = title,
            query = query,
            searchMode = searchMode,
            queryPlaceholder = "Search libraries", // TODO: Add to strings.xml
            onNavigateUp = onNavigateUp,
            onSearchModeEnter = { searchMode = true },
            onSearchModeExit = {
                searchMode = false
                query = ""
            },
            onQueryChange = { query = it },
            onQueryClear = { query = "" },
            navigationIcon = painterResource(R.drawable.icon_rounded_arrow_back),
            searchIcon = painterResource(R.drawable.icon_outline_rounded_search),
            clearSearchIcon = painterResource(R.drawable.icon_rounded_close),
            navigationContentDescription = "Back", // TODO: Add to strings.xml
            searchEnterContentDescription = stringResource(R.string.Search),
            clearSearchContentDescription = stringResource(R.string.ClearSearch),
            titleColor = themeColors.textColor,
            iconTint = themeColors.textColor,
            topBarExpandedColor = themeColors.backgroundColor,
            topBarCollapsedColor = themeColors.secondaryContainerColor,
            placeholderColor = themeColors.outlineColor,
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            itemsIndexed(
                items = filteredLibraries,
                key = { _, it -> it.uniqueId }
            ) { index, library ->
                LibraryListItem(
                    library = library,
                    onClick = {
                        library.website?.let {
                            try {
                                uriHandler.openUri(it)
                            } catch (_: IllegalArgumentException) {
                            }
                        }
                    },
                    contentColor = themeColors.textColor,
                    containerColor = themeColors.backgroundColorVariant,
                    containerShape = listItemShape(index, collectionSize = filteredLibraries.size)
                )
            }
        }
    } else {
        LazySubpreferenceScreen(
            title = title,
            onNavigateUp = onNavigateUp,
            navigationIcon = painterResource(R.drawable.icon_rounded_arrow_back),
            navigationContentDescription = "Back", // TODO: Add to strings.xml
            titleColor = themeColors.textColor,
            iconTint = themeColors.textColor,
            topBarExpandedColor = themeColors.backgroundColor,
            topBarCollapsedColor = themeColors.secondaryContainerColor,
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            itemsIndexed(
                items = libraries,
                key = { _, it -> it.uniqueId }
            ) { index, library ->
                LibraryListItem(
                    library = library,
                    onClick = {
                        library.website?.let {
                            try {
                                uriHandler.openUri(it)
                            } catch (_: IllegalArgumentException) {
                            }
                        }
                    },
                    contentColor = themeColors.textColor,
                    containerColor = themeColors.backgroundColorVariant,
                    containerShape = listItemShape(index, collectionSize = libraries.size)
                )
            }
        }
    }
}