package `in`.kynetra.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.ui.theme.*
import `in`.kynetra.app.ui.viewmodel.NoticeViewModel

@Composable
fun HomeScreen(
    viewModel: NoticeViewModel,
    onUpdateAvailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Kynetra", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                },
                actions = {
                    IconButton(onClick = onUpdateAvailable) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Check for app updates"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.refresh() },
                icon = { Icon(Icons.Default.Refresh, contentDescription = "Refresh") },
                text = { Text("Refresh") }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (state.isLoading && state.notices.isEmpty()) {
                CenterLoading()
            } else if (state.error != null && state.notices.isEmpty()) {
                ErrorState(message = state.error ?: "Error", onRetry = { viewModel.refresh() })
            } else {
                NoticeList(
                    notices = state.notices,
                    isLoading = state.isLoading,
                    hasMore = state.hasMore,
                    onNoticeClick = { id -> /* navigate to detail */ },
                    onLoadMore = { viewModel.nextPage() },
                    onRefresh = { viewModel.refresh() },
                    isRefreshing = state.isRefreshing
                )
            }
        }
    }
}

@Composable
private fun CenterLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun NoticeList(
    notices: List<Notice>,
    isLoading: Boolean,
    hasMore: Boolean,
    onNoticeClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState
    ) {
        item {
            SwipeRefresh(
                refreshing = isRefreshing,
                onRefresh = onRefresh
            ) {
                Box(Modifier.fillMaxWidth()) {
                    items(notices) { notice ->
                        NoticeCard(
                            notice = notice,
                            onClick = { onNoticeClick(notice.id) }
                        )
                    }
                    if (hasMore) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                contentAlignment = androidx.compose.ui.Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoticeCard(
    notice: Notice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row {
                Text(
                    text = notice.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                if (notice.isUrgent) {
                    Chip(
                        label = { Text(text = "URGENT") },
                        colors = ChipDefaults.colors(containerColor = MaterialTheme.colorScheme.error)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (notice.institution != null && notice.institution.isNotEmpty()) {
                Text(
                    text = notice.institution,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${notice.region} ${notice.subject.takeIf { it.isNotEmpty() }?.let { " · $it" } ?: ""}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.formattedDeadline(),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (notice.isUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = "Error",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(text = "Try Again")
        }
    }
}
