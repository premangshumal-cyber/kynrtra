package `in`.kynetra.app.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import `in*.kynetra.app.ui.theme.*

@Composable
fun SettingsScreen(
    onUpdateAvailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(16.dp)
        )
        Divider()
        SettingsRow(
            icon = Icons.Default.DarkMode,
            title = "Dark Mode",
            onClick = { /* toggle dark mode */ }
        )
        SettingsRow(
            icon = Icons.Default.NotificationAdd,
            title = "Notifications",
            onClick = { /* notification settings */ }
        )
        SettingsRow(
            icon = Icons.Default.Info,
            title = "About",
            onClick = { /* show about */ }
        )
        SettingsRow(
            icon = Icons.Default.Policy,
            title = "Privacy Policy",
            onClick = { /* open privacy */ }
        )
        SettingsRow(
            icon = Icons.Default.Description,
            title = "Terms of Service",
            onClick = { /* open terms */ }
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onUpdateAvailable,
            modifier = Modifier.padding(16.dp).fillMaxWidth()
        ) {
            Text(text = "Check for App Updates")
        }
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable { onClick() },
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
