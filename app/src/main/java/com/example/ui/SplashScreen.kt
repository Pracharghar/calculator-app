package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DarkAccent
import com.example.ui.theme.IndiaGreen
import com.example.ui.theme.IndiaNavy
import com.example.ui.theme.IndiaSaffron
import com.example.ui.theme.IndiaWhite
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SplashBackdropBottom
import com.example.ui.theme.SplashBackdropMid
import com.example.ui.theme.SplashBackdropTop
import com.example.ui.theme.SplashInkMuted
import com.example.ui.theme.SplashInkPrimary
import com.example.ui.theme.SplashInkSecondary
import com.example.ui.theme.SplashPillBorder
import com.example.ui.theme.SplashPillSurface
import com.example.ui.theme.SplashPortraitGlow
import com.example.ui.theme.SplashRingGap
import kotlinx.coroutines.launch

private const val SPLASH_DURATION_MS = 5000

@Composable
fun SplashScreen(
  onSplashFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val portraitScale = remember { Animatable(0.86f) }
  val portraitAlpha = remember { Animatable(0f) }
  val contentAlpha = remember { Animatable(0f) }
  val contentOffsetY = remember { Animatable(22f) }
  val progress = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    launch {
      portraitScale.animateTo(
        targetValue = 1f,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessLow,
        ),
      )
    }
    launch {
      portraitAlpha.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
      )
    }
    launch {
      contentAlpha.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 700, delayMillis = 180, easing = FastOutSlowInEasing),
      )
    }
    launch {
      contentOffsetY.animateTo(
        targetValue = 0f,
        animationSpec = tween(durationMillis = 700, delayMillis = 180, easing = FastOutSlowInEasing),
      )
    }
    // Wait precisely 5 seconds while animating the subtle progress bar
    progress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = SPLASH_DURATION_MS, easing = LinearEasing),
    )
    onSplashFinished()
  }

  val backdropBrush = remember {
    Brush.verticalGradient(
      colorStops = arrayOf(
        0.0f to SplashBackdropTop,
        0.52f to SplashBackdropMid,
        1.0f to SplashBackdropBottom,
      ),
    )
  }

  val tricolorSweep = remember {
    Brush.sweepGradient(
      colors = listOf(
        IndiaSaffron,
        IndiaWhite,
        IndiaGreen,
        IndiaSaffron,
      ),
    )
  }

  val tricolorHorizontal = remember {
    Brush.horizontalGradient(
      colors = listOf(IndiaSaffron, IndiaWhite, IndiaGreen),
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(backdropBrush)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              SplashPortraitGlow.copy(alpha = 0.40f),
              Color.Transparent,
            ),
            center = Offset(size.width / 2f, size.height * 0.40f),
            radius = size.minDimension * 0.72f,
          ),
          center = Offset(size.width / 2f, size.height * 0.40f),
          radius = size.minDimension * 0.72f,
        )
      }
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .testTag("splash_screen"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 28.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top New Version badge
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .graphicsLayer {
            alpha = contentAlpha.value
          }
          .clip(RoundedCornerShape(50.dp))
          .background(SplashPillSurface)
          .border(1.dp, SplashPillBorder, RoundedCornerShape(50.dp))
          .padding(horizontal = 16.dp, vertical = 8.dp)
          .testTag("version_badge"),
      ) {
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(DarkAccent),
        )
        Text(
          text = stringResource(R.string.splash_new_version),
          style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
          ),
          color = SplashInkPrimary,
        )
      }

      // Center hero: portrait medallion + creator credit + app title
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 24.dp),
      ) {
        // Circular portrait framed by a refined Indian tricolor halo ring
        Box(
          modifier = Modifier
            .graphicsLayer {
              scaleX = portraitScale.value
              scaleY = portraitScale.value
              alpha = portraitAlpha.value
            }
            .size(228.dp)
            .clip(CircleShape)
            .background(tricolorSweep)
            .padding(4.dp)
            .clip(CircleShape)
            .background(SplashRingGap)
            .padding(5.dp)
            .clip(CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.creator_portrait),
            contentDescription = stringResource(R.string.cd_creator_portrait),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
              .fillMaxSize()
              .clip(CircleShape)
              .testTag("creator_portrait"),
          )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.graphicsLayer {
            alpha = contentAlpha.value
            translationY = contentOffsetY.value
          },
        ) {
          Text(
            text = stringResource(R.string.splash_created_by).uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 11.sp,
              letterSpacing = 2.4.sp,
            ),
            color = SplashInkMuted,
          )

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = stringResource(R.string.splash_creator_name),
            style = MaterialTheme.typography.displaySmall.copy(
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 32.sp,
              letterSpacing = (-0.5).sp,
            ),
            color = SplashInkPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("creator_name"),
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Subtle minimalist tricolor accent bar
          Row(
            modifier = Modifier
              .width(66.dp)
              .height(3.dp)
              .clip(RoundedCornerShape(50.dp)),
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(IndiaSaffron),
            )
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(IndiaWhite),
            )
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(IndiaGreen),
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(DarkAccent),
            )
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
              ),
              color = SplashInkPrimary.copy(alpha = 0.92f),
            )
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = stringResource(R.string.splash_tagline),
            style = MaterialTheme.typography.labelMedium.copy(
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 13.sp,
              letterSpacing = 0.4.sp,
            ),
            color = SplashInkSecondary,
          )
        }
      }

      // Bottom footer: Made in India badge + 5-second progress bar
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer {
            alpha = contentAlpha.value
          },
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .background(SplashPillSurface)
            .border(1.dp, SplashPillBorder, RoundedCornerShape(50.dp))
            .padding(horizontal = 16.dp, vertical = 9.dp)
            .testTag("made_in_india_badge"),
        ) {
          IndianFlagIcon(
            modifier = Modifier.size(width = 22.dp, height = 15.dp),
          )
          Text(
            text = stringResource(R.string.splash_made_in_india),
            style = MaterialTheme.typography.labelLarge.copy(
              fontFamily = SpaceGroteskFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 14.sp,
              letterSpacing = 0.2.sp,
            ),
            color = SplashInkPrimary,
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Crisp 5-second countdown indicator
        Box(
          modifier = Modifier
            .width(180.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(50.dp))
            .background(SplashPillSurface),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(fraction = progress.value.coerceIn(0f, 1f))
              .fillMaxHeight()
              .clip(RoundedCornerShape(50.dp))
              .background(tricolorHorizontal),
          )
        }

        Spacer(modifier = Modifier.height(4.dp))
      }
    }
  }
}

@Composable
private fun IndianFlagIcon(modifier: Modifier = Modifier) {
  Canvas(
    modifier = modifier.clip(RoundedCornerShape(3.dp)),
  ) {
    val bandHeight = size.height / 3f
    drawRect(
      color = IndiaSaffron,
      topLeft = Offset.Zero,
      size = Size(size.width, bandHeight),
    )
    drawRect(
      color = IndiaWhite,
      topLeft = Offset(0f, bandHeight),
      size = Size(size.width, bandHeight),
    )
    drawRect(
      color = IndiaGreen,
      topLeft = Offset(0f, bandHeight * 2f),
      size = Size(size.width, bandHeight),
    )
    val chakraRadius = bandHeight * 0.36f
    drawCircle(
      color = IndiaNavy,
      radius = chakraRadius,
      center = Offset(size.width / 2f, size.height / 2f),
      style = Stroke(width = size.height * 0.06f, cap = StrokeCap.Round),
    )
    drawCircle(
      color = IndiaNavy,
      radius = chakraRadius * 0.26f,
      center = Offset(size.width / 2f, size.height / 2f),
    )
    drawRoundRect(
      color = SplashPillBorder,
      topLeft = Offset.Zero,
      size = size,
      cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
      style = Stroke(width = 0.5.dp.toPx()),
    )
  }
}
