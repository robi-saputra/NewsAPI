package robi.saputra.newsapi.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import robi.saputra.newsapi.core.designsystem.skeleton.newsShimmer


@Composable
fun NewsSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
) {
    Box(
        modifier = modifier.newsShimmer(shape),
    )
}
