package `in`.kynetra.app.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import `in`.kynetra.app.ui.navigation.Screen
import `in`.kynetra.app.ui.theme.*

@Composable
fun SplashScreen(
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var showContent by remember { mutableStateOf(false) }

    // Auto-navigate after splash delay
    LaunchedEffect(Unit) {
        delay(1500)
        scope.launch {
            showContent = true
        }
        delay(2000)
        onNavigateHome()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isSystemInDarkTheme()) KynetraDarkBg else KynetraLightBg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Kynetra Logo
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    if (isSystemInDarkTheme()) KynetraLinkDark else KynetraBlue,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "K",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }

        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn() + expandVertically()
        ) {
            Text(
                text = "Kynetra",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Academic & Careers",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }
    }
}
