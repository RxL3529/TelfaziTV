package com.telfazi.smarttv.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.telfazi.smarttv.ui.theme.TvAmber
import com.telfazi.smarttv.ui.theme.TvCrimson
import com.telfazi.smarttv.ui.theme.TvCyan
import com.telfazi.smarttv.ui.theme.TvTextPrimary
import com.telfazi.smarttv.ui.theme.TvTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.delay

/** Offline built-in TV calibration/test card channel so the simulator is always alive. */
@Composable
fun TestCardSimulator(
  channelNumber: Int,
  channelName: String,
  modifier: Modifier = Modifier,
) {
  var clockText by remember { mutableStateOf("") }
  LaunchedEffect(Unit) {
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.US)
    while (true) {
      clockText = formatter.format(Date())
      delay(1000L)
    }
  }

  val transition = rememberInfiniteTransition(label = "scanline")
  val scanY by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "scanY",
  )

  val topBars = remember {
    listOf(
      Color(0xFFD9D9D9),
      Color(0xFFEAB308),
      Color(0xFF06B6D4),
      Color(0xFF22C55E),
      Color(0xFFD946EF),
      Color(0xFFEF4444),
      Color(0xFF2563EB),
    )
  }

  Box(modifier = modifier.background(Color(0xFF06080D))) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val barWidth = size.width / topBars.size
      val topHeight = size.height * 0.68f
      topBars.forEachIndexed { idx, color ->
        drawRect(
          color = color.copy(alpha = 0.88f),
          topLeft = Offset(idx * barWidth, 0f),
          size = Size(barWidth + 1f, topHeight),
        )
      }

      // Lower SMPTE band
      val midTop = topHeight
      val midHeight = size.height * 0.10f
      val midColors = listOf(Color(0xFF2563EB), Color(0xFF0F172A), Color(0xFFD946EF), Color(0xFF0F172A), Color(0xFF06B6D4), Color(0xFF0F172A), Color(0xFFD9D9D9))
      midColors.forEachIndexed { idx, color ->
        drawRect(
          color = color.copy(alpha = 0.85f),
          topLeft = Offset(idx * barWidth, midTop),
          size = Size(barWidth + 1f, midHeight),
        )
      }

      // Bottom calibration strip
      drawRect(
        color = Color(0xFF0A0F1A),
        topLeft = Offset(0f, midTop + midHeight),
        size = Size(size.width, size.height - (midTop + midHeight)),
      )

      // Subtle CRT scanlines
      var y = 0f
      while (y < size.height) {
        drawLine(
          color = Color.Black.copy(alpha = 0.14f),
          start = Offset(0f, y),
          end = Offset(size.width, y),
          strokeWidth = 1.5f,
        )
        y += 6f
      }

      // Moving subtle sweep bar
      val sweepPos = scanY * size.height
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent),
          startY = sweepPos - 28f,
          endY = sweepPos + 28f,
        ),
        topLeft = Offset(0f, sweepPos - 28f),
        size = Size(size.width, 56f),
      )
    }

    // Center badge
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .align(Alignment.Center)
        .clip(RoundedCornerShape(14.dp))
        .background(Color(0xD9070B12))
        .border(1.dp, TvCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        .padding(horizontal = 22.dp, vertical = 14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(TvAmber),
        )
        Text(
          text = "CH ${channelNumber.toString().padStart(2, '0')} • تلفازي",
          color = TvCyan,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
        )
      }
      Spacer(Modifier.height(4.dp))
      Text(
        text = channelName,
        color = TvTextPrimary,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = "إشارة اختبار مدمجة • $clockText",
        color = TvTextSecondary,
        fontSize = 12.sp,
      )
    }
  }
}

/** Brief CRT static flicker displayed when changing channels. */
@Composable
fun StaticTransitionOverlay(
  zapToken: Int,
  modifier: Modifier = Modifier,
) {
  var visible by remember { mutableStateOf(false) }
  var seed by remember { mutableStateOf(0) }

  LaunchedEffect(zapToken) {
    if (zapToken == 0) return@LaunchedEffect
    visible = true
    repeat(4) {
      seed = it + zapToken * 10
      delay(45L)
    }
    visible = false
  }

  if (!visible) return

  Canvas(modifier = modifier.background(Color(0x99000000))) {
    val rng = Random(seed)
    val bandCount = 60
    val stepY = size.height / bandCount
    for (i in 0 until bandCount) {
      val alpha = rng.nextFloat() * 0.35f + 0.08f
      val shade = if (rng.nextBoolean()) Color.White else Color(0xFF94A3B8)
      drawRect(
        color = shade.copy(alpha = alpha),
        topLeft = Offset(0f, i * stepY),
        size = Size(size.width, stepY * 0.7f),
      )
    }
  }
}

/** OLED standby power-off overlay. */
@Composable
fun StandbyOverlay(
  onPowerOn: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .background(Color(0xFF030508))
      .clickable(onClick = onPowerOn),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(TvCrimson.copy(alpha = 0.14f))
          .border(1.5.dp, TvCrimson.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = TvIcons.Power,
          contentDescription = "تشغيل التلفاز",
          tint = TvCrimson,
          modifier = Modifier.size(28.dp),
        )
      }
      Spacer(Modifier.height(10.dp))
      Text(
        text = "التلفاز في وضع السكون",
        color = TvTextPrimary,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = "اضغط لتشغيل الشاشة",
        color = TvTextSecondary,
        fontSize = 12.sp,
      )
    }
  }
}
