package robi.saputra.newsapi.core.designsystem.error

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import robi.saputra.newsapi.core.designsystem.theme.NewsAPITheme

enum class ErrorType {
    NETWORK,
    SERVER,
    GENERAL,
}

@Composable
fun ErrorScreen(
    modifier: Modifier = Modifier,
    onRetry: () -> Unit,
    errorType: ErrorType = ErrorType.GENERAL,
    retryLabel: String = "Try Again",
    descriptionOverride: String? = null,
) {
    val icon = when (errorType) {
        ErrorType.NETWORK -> Icons.Outlined.WifiOff
        ErrorType.SERVER -> Icons.Outlined.CloudOff
        ErrorType.GENERAL -> Icons.Outlined.ErrorOutline
    }

    val title = when (errorType) {
        ErrorType.NETWORK -> "No Internet Connection"
        ErrorType.SERVER -> "Server Error"
        ErrorType.GENERAL -> "Something went wrong"
    }

    val description = descriptionOverride ?: when (errorType) {
        ErrorType.NETWORK -> "Please check your internet connection and try again."
        ErrorType.SERVER -> "We're experiencing issues with our servers. Please try again later."
        ErrorType.GENERAL -> "An unexpected error occurred. Please try again."
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description ?: "",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = null,
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(text = retryLabel)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GeneralErrorPreview() {
    NewsAPITheme {
        ErrorScreen(
            errorType = ErrorType.GENERAL,
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NetworkErrorPreview() {
    NewsAPITheme {
        ErrorScreen(
            errorType = ErrorType.NETWORK,
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ServerErrorPreview() {
    NewsAPITheme {
        ErrorScreen(
            errorType = ErrorType.SERVER,
            onRetry = {},
        )
    }
}
