package `in`.kynetra.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.kynetra.app.domain.model.Bookmark
import `in`.kynetra.app.ui.theme.*
import `in`.kynetra.app.ui.viewmodel.BookmarkViewModel

@Composable
fun BookmarksScreen(
    viewModel: BookmarkViewModel,
    onUpdateAvailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    androidx.compose.material3.Scaffold(
        modifier = modifier,
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text(text = "Saved Notices") },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { /* navigate back */ }) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (state.isLoading && state.bookmarks.isEmpty()) {
                CenterLoading()
            } else if (state.bookmarks.isEmpty()) {
                EmptyBookmarks()
            } else {
                BookmarkList(bookmarks = state.bookmarks)
            }
        }
    }
}

@Composable
private fun CenterLoading() {
    Box(
        modifier = androidx.compose.foundation.layout.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyBookmarks() {
    Column(
        modifier = androidx.compose.foundation.layout.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.BookmarkBorder,
            contentDescription = "No bookmarks",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No saved notices yet.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Save notices to read them later.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BookmarkList(bookmarks: List<Bookmark>) {
    LazyColumn(
        modifier = androidx.compose.foundation.layout.fillMaxSize()
    ) {
        items(bookmarks) { bookmark ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = bookmark.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${bookmark.region ?: "All India"} ${bookmark.subject ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bookmark.formattedDeadline(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

private fun Bookmark.formattedDeadline(): String {
    val closes = closes ?: return "Deadline not stated"
    val today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Kolkata"))
    val days = java.time.temporal.ChronoUnit.DAYS.between(today, java.time.LocalDate.parse(closes))
    return when {
        status == "archived" || days < 0 -> "Closed"
        status == "upcoming" -> "Upcoming"
        days == 0L -> "Closes today"
        days == 1L -> "1 day left"
        else -> "$days days left"
    }
}
