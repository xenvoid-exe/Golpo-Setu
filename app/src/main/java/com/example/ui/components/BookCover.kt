package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.NovelEntity
import com.example.ui.theme.BengaliSerifFamily

@Composable
fun BookCover(
    novel: NovelEntity,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    showTitleOverlay: Boolean = false,
) {
    val drawableRes = resolveCoverDrawable(novel.coverKey)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .shadow(elevation = 4.dp, shape = shape, ambientColor = Color(0x33E85D04), spotColor = Color(0x33E85D04))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(novel.coverGradientStartHex),
                        Color(novel.coverGradientEndHex),
                    ),
                ),
            ),
    ) {
        if (drawableRes != null) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(drawableRes)
            } else {
                null
            }
            AsyncImage(
                model = drawableRes,
                contentDescription = "${novel.titleBn} প্রচ্ছদ",
                placeholder = previewPainter,
                error = previewPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            if (showTitleOverlay) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.35f to Color.Transparent,
                                1f to Color(0xC81A1412),
                            ),
                        ),
                )
            }
        } else {
            // Bespoke literary book-jacket design for secondary categories
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = w * 0.55f,
                    center = Offset(w * 0.85f, h * 0.22f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = w * 0.42f,
                    center = Offset(w * 0.12f, h * 0.82f),
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(w * 0.14f, h * 0.14f),
                    end = Offset(w * 0.86f, h * 0.14f),
                    strokeWidth = 2f,
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(w * 0.14f, h * 0.86f),
                    end = Offset(w * 0.86f, h * 0.86f),
                    strokeWidth = 2f,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape((cornerRadius - 4.dp).coerceAtLeast(4.dp))),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "গল্পসেতু সংস্করণ",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.80f),
                        letterSpacing = 1.sp,
                    ),
                )
                Text(
                    text = novel.titleBn,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 24.sp,
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        if (drawableRes != null && showTitleOverlay) {
            Text(
                text = novel.titleBn,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp),
            )
        }
    }
}
