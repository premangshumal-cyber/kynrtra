package `in`.kynetra.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in*.kynetra.app.ui.theme.*

@Composable
fun UpdateScreen(
    onUpdateAvailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = "App Updates",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(16.dp)
        )
        Divider()
        Text(
            text = "Kynetra will automatically check for updates and notify you when a new version is available.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onUpdateAvailable,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        ) {
            Text(text = "Check for Updates Now")
        }
    }
}
