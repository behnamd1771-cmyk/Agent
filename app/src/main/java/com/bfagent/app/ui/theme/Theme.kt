package com.bfagent.app.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** رنگ‌های ثابت پوستهٔ شیشه‌ای. */
object GlassColors {
    val bgTop = Color(0xFF0B1026)
    val bgBottom = Color(0xFF171F3D)
    val surface = Color.White.copy(alpha = 0.07f)
    val surfaceStrong = Color.White.copy(alpha = 0.12f)
    val border = Color.White.copy(alpha = 0.16f)
    val bubbleMine = Color(0xFF5B76F7).copy(alpha = 0.85f)
    val primary = Color(0xFF8FA7FF)
    val secondary = Color(0xFFB79CFF)
    val textDim = Color.White.copy(alpha = 0.65f)
}

@Composable
fun GlassTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = GlassColors.primary,
        secondary = GlassColors.secondary,
        background = GlassColors.bgBottom,
        surface = GlassColors.bgBottom,
        onSurface = Color.White,
        onBackground = Color.White,
        onPrimary = Color(0xFF0B1026),
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

/** پس‌زمینهٔ گرادیانی با حباب‌های نوری؛ روی اندروید ۱۲+ با بلور واقعی. */
@Composable
fun GlassBackground() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GlassColors.bgTop, GlassColors.bgBottom)))
    ) {
        val blurModifier = if (Build.VERSION.SDK_INT >= 31) Modifier.blur(28.dp) else Modifier
        Box(
            Modifier
                .align(Alignment.TopStart)
                .offset((-70).dp, (-50).dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF6C5CE7).copy(alpha = 0.45f), Color.Transparent)
                    )
                )
                .then(blurModifier)
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(60.dp, 140.dp)
                .size(200.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF3D8BFD).copy(alpha = 0.35f), Color.Transparent)
                    )
                )
                .then(blurModifier)
        )
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset((-50).dp, 60.dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF00B894).copy(alpha = 0.25f), Color.Transparent)
                    )
                )
                .then(blurModifier)
        )
    }
}

/** کارت شیشه‌ای استاندارد برای تمام صفحه‌ها. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = GlassColors.surface,
        border = BorderStroke(1.dp, GlassColors.border),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}
