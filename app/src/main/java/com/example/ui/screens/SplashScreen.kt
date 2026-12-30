package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.NewsreaderFontFamily
import com.example.ui.theme.SplashAccentRule
import com.example.ui.theme.SplashBackgroundDeep
import com.example.ui.theme.SplashBackgroundGlow
import com.example.ui.theme.SplashTextMuted
import com.example.ui.theme.SplashTextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Brief cold-start splash screen displaying the app name and author credit.
 */
@Composable
fun FlipdeckSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentAlpha = remember { Animatable(0f) }
    val contentOffset = remember { Animatable(12f) }

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        launch {
            contentOffset.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        delay(850L)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashBackgroundGlow, SplashBackgroundDeep)
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                alpha = contentAlpha.value
                translationY = contentOffset.value
            }
        ) {
            Text(
                text = stringResource(R.string.app_name),
                fontFamily = NewsreaderFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 42.sp,
                letterSpacing = (-1.0).sp,
                color = SplashTextPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(SplashAccentRule)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.splash_author).uppercase(),
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 2.0.sp,
                color = SplashTextMuted.copy(alpha = 0.85f)
            )
        }
    }
}
