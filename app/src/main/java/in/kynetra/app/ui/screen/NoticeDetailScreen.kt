package `in`.kynetra.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.ui.theme.*
import `in`.kynetra.app.ui.viewmodel.NoticeViewModel

@Composable
fun NoticeDetailScreen(
    noticeId: String,
    viewModel: NoticeViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    onUpdateAvailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val notice = state.notices.firstOrNull()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Notice Details") },
                navigationIcon = {
                    IconButton(onClick = { /* navigate back */ }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (state.isLoading && notice == null) {
                CenterLoading()
            } else if (state.error != null && notice == null) {
                ErrorState(message = state.error ?: "Error", onRetry = { viewModel.loadDetail(noticeId) })
            } else if (notice != null) {
                NoticeDetailContent(notice = notice, onUpdateAvailable = onUpdateAvailable)
            }
        }
    }
}

@Composable
fun NoticeDetailContent(
    notice: Notice,
    onUpdateAvailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = notice.title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        Row {
            Chip(label = { Text(text = notice.status.uppercase()) })
            Spacer(modifier = Modifier.width(8.dp))
            Chip(label = { Text(text = notice.kind) })
        }
        Text(
            text = notice.formattedDeadline(),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.primary
        )
        Divider()
        Text(
            text = "Description",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = notice.description,
            style = MaterialTheme.typography.bodyMedium
        )
        Divider()
        Text(
            text = "Key Facts",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Column {
            factRow("Institution", notice.institution ?: "Not specified")
            factRow("Region", notice.region)
            factRow("Subject", notice.subject ?: "All subjects")
            factRow("Qualification", notice.qualification ?: "Not specified")
            factRow("Opens", notice.formattedDate(notice.opens) ?: "Not specified")
            factRow("Last Date", notice.formattedDate(notice.closes) ?: "Not specified")
            factRow("Reference", notice.reference ?: "Not specified")
            factRow("Verified", notice.formattedDate(notice.verified) ?: "Not specified")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Button(
                onClick = { /* open official URL */ },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Open Official Website")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { /* open PDF */ },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Read PDF")
            }
        }
        Button(
            onClick = { viewModel.toggleBookmark(notice) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = if (notice.isUrgent) "Bookmark Notice" else "Bookmark Notice")
        }
    }
}

private fun factRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(0.6f)
        )
    }
}
