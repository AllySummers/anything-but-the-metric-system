package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.ConversionEngine
import com.example.data.ConversionResult
import com.example.data.PhysicsMode
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.scaleColors
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Interactive carpenter's tape measure drawn on Canvas with inches on top
 * (Imperial vermilion) and centimeters on bottom (Metric teal), plus
 * scaled object segments resting along the blade.
 */
@Composable
fun DraftingRulerCanvas(
  result: ConversionResult,
  modifier: Modifier = Modifier,
  showOuterBorder: Boolean = true,
) {
  val colors = MaterialTheme.scaleColors
  val surfaceBg =
    if (showOuterBorder) MaterialTheme.colorScheme.surface
    else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
  val textMuted = MaterialTheme.colorScheme.onSurfaceVariant
  val inkColor = MaterialTheme.colorScheme.onSurface

  val lengthCm = max(0.0, result.totalLengthCm)
  val lengthInches = max(0.0, result.totalLengthInches)

  // Choose a crisp ruler span that frames the measurement nicely
  val rulerSpanCm =
    remember(lengthCm) {
      when {
        lengthCm <= 0.0 -> 30.0
        lengthCm <= 15.0 -> 20.0
        lengthCm <= 30.0 -> 35.0
        lengthCm <= 50.0 -> 60.0
        lengthCm <= 100.0 -> 120.0
        lengthCm <= 250.0 -> ceil(lengthCm * 1.15 / 25.0) * 25.0
        lengthCm <= 1000.0 -> ceil(lengthCm * 1.15 / 100.0) * 100.0
        else -> ceil(lengthCm * 1.15 / 500.0) * 500.0
      }
    }

  val targetFraction =
    if (rulerSpanCm > 0.0) (lengthCm / rulerSpanCm).toFloat().coerceIn(0f, 1f) else 0f
  val animatedFraction by
    animateFloatAsState(
      targetValue = targetFraction,
      animationSpec = spring(dampingRatio = 0.78f, stiffness = 280f),
      label = "ruler_progress",
    )

  val imperialLabelColor = colors.imperialAccent.toArgb()
  val metricLabelColor = colors.metricAccent.toArgb()
  val tapeInkArgb = colors.tapeInk.toArgb()

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(surfaceBg)
        .then(
          if (showOuterBorder) Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
          else Modifier
        )
        .padding(12.dp)
        .semantics {
          contentDescription =
            "Live tape measure showing ${ConversionEngine.formatCompact(lengthInches)} inches or ${ConversionEngine.formatCompact(lengthCm)} centimeters"
        },
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "LIVE TAPE MEASURE",
        style = MaterialTheme.typography.labelMedium,
        color = textMuted,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "IN",
          style = MaterialTheme.typography.labelSmall,
          color = colors.imperialAccent,
        )
        Text(
          text = "CM",
          style = MaterialTheme.typography.labelSmall,
          color = colors.metricAccent,
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Box(modifier = Modifier.fillMaxWidth()) {
      Canvas(modifier = Modifier.fillMaxWidth().height(112.dp)) {
        val padH = 12.dp.toPx()
        val usableWidth = max(1f, size.width - padH * 2f)
        val tapeTop = 44.dp.toPx()
        val tapeHeight = 46.dp.toPx()

        // 1. Subtle drafting grid behind the object lane
        val gridStep = 14.dp.toPx()
        var gx = 0f
        while (gx < size.width) {
          drawLine(
            color = colors.gridLine,
            start = Offset(gx, 0f),
            end = Offset(gx, tapeTop),
            strokeWidth = 1f,
          )
          gx += gridStep
        }

        // 2. Object blocks resting above the tape blade
        val measureWidth = usableWidth * animatedFraction
        if (measureWidth > 2f) {
          if (result.physicsMode == PhysicsMode.SINGLE_SPECIMEN) {
            // Single scaled specimen block
            drawRoundRect(
              color = colors.imperialAccent.copy(alpha = 0.22f),
              topLeft = Offset(padH, 10.dp.toPx()),
              size = Size(measureWidth, 26.dp.toPx()),
              cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            )
            drawRoundRect(
              color = colors.imperialAccent,
              topLeft = Offset(padH, 10.dp.toPx()),
              size = Size(measureWidth, 26.dp.toPx()),
              cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
              style = Stroke(width = 2.dp.toPx()),
            )
          } else {
            // Discrete stacked object segments (capped for readability)
            val rawCount = result.unitCount
            val maxSegments = 18
            val wholeSegments = min(floor(rawCount).toInt(), maxSegments)
            val hasFraction = rawCount < maxSegments && (rawCount - wholeSegments) > 0.04
            val unitWidthPx =
              if (rawCount > 0.0) (measureWidth / rawCount.toFloat()) else measureWidth

            if (rawCount > maxSegments) {
              // Draw dense rhythmic segments representing many stacked items
              val segW = measureWidth / maxSegments
              for (i in 0 until maxSegments) {
                val segColor =
                  if (i % 2 == 0) colors.tapeYellow.copy(alpha = 0.72f)
                  else colors.metricAccent.copy(alpha = 0.30f)
                drawRoundRect(
                  color = segColor,
                  topLeft = Offset(padH + i * segW + 1.5f, 12.dp.toPx()),
                  size = Size(max(1f, segW - 3f), 22.dp.toPx()),
                  cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                )
              }
            } else {
              for (i in 0 until wholeSegments) {
                val segColor =
                  if (i % 2 == 0) colors.tapeYellow.copy(alpha = 0.85f)
                  else colors.imperialAccent.copy(alpha = 0.25f)
                val x = padH + i * unitWidthPx
                val w = max(2f, unitWidthPx - 2.dp.toPx())
                drawRoundRect(
                  color = segColor,
                  topLeft = Offset(x, 12.dp.toPx()),
                  size = Size(w, 22.dp.toPx()),
                  cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
                drawRoundRect(
                  color = colors.tapeInk.copy(alpha = 0.45f),
                  topLeft = Offset(x, 12.dp.toPx()),
                  size = Size(w, 22.dp.toPx()),
                  cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                  style = Stroke(width = 1.dp.toPx()),
                )
              }
              if (hasFraction) {
                val frac = (rawCount - wholeSegments).toFloat()
                val x = padH + wholeSegments * unitWidthPx
                val w = max(2f, frac * unitWidthPx)
                drawRoundRect(
                  color = colors.metricAccent.copy(alpha = 0.35f),
                  topLeft = Offset(x, 12.dp.toPx()),
                  size = Size(w, 22.dp.toPx()),
                  cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                )
                drawRoundRect(
                  color = colors.metricAccent,
                  topLeft = Offset(x, 12.dp.toPx()),
                  size = Size(w, 22.dp.toPx()),
                  cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                  style = Stroke(width = 1.2.dp.toPx()),
                )
              }
            }
          }
        }

        // 3. Yellow carpenter tape blade
        drawRoundRect(
          color = colors.tapeYellow,
          topLeft = Offset(padH, tapeTop),
          size = Size(usableWidth, tapeHeight),
          cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )
        drawRoundRect(
          color = colors.tapeInk,
          topLeft = Offset(padH, tapeTop),
          size = Size(usableWidth, tapeHeight),
          cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
          style = Stroke(width = 1.5.dp.toPx()),
        )

        // End hook tab (iconic tape measure metal tab)
        drawRoundRect(
          color = colors.tapeInk,
          topLeft = Offset(padH - 5.dp.toPx(), tapeTop - 2.dp.toPx()),
          size = Size(7.dp.toPx(), tapeHeight + 4.dp.toPx()),
          cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
        )

        // 4. Text paint for tick numerals
        val labelPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5.dp.toPx()
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
          }

        // 5. Top edge: INCH ticks (Imperial vermilion)
        val totalInchesSpan = rulerSpanCm / 2.54
        val inchMajorStep =
          when {
            totalInchesSpan <= 10 -> 1.0
            totalInchesSpan <= 24 -> 4.0
            totalInchesSpan <= 60 -> 12.0
            totalInchesSpan <= 180 -> 24.0
            totalInchesSpan <= 400 -> 60.0
            else -> 120.0
          }
        val inchMinorStep = inchMajorStep / 4.0
        var inchVal = 0.0
        while (inchVal <= totalInchesSpan + 0.001) {
          val x = padH + ((inchVal * 2.54) / rulerSpanCm).toFloat() * usableWidth
          val isMajor = ((inchVal / inchMajorStep) % 1.0) < 0.01 || ((inchVal / inchMajorStep) % 1.0) > 0.99
          val tickH = if (isMajor) 13.dp.toPx() else 7.dp.toPx()
          drawLine(
            color = if (isMajor) colors.imperialAccent else colors.tapeInk.copy(alpha = 0.55f),
            start = Offset(x, tapeTop),
            end = Offset(x, tapeTop + tickH),
            strokeWidth = if (isMajor) 1.8.dp.toPx() else 1.dp.toPx(),
          )
          if (isMajor && x > padH + 8.dp.toPx() && x < size.width - padH - 8.dp.toPx()) {
            labelPaint.color = imperialLabelColor
            val txt = if (inchVal >= 12.0 && inchMajorStep >= 12.0) "${(inchVal / 12.0).toInt()}ft" else "${inchVal.toInt()}\""
            drawContext.canvas.nativeCanvas.drawText(txt, x, tapeTop + 23.dp.toPx(), labelPaint)
          }
          inchVal += inchMinorStep
        }

        // 6. Bottom edge: CM ticks (Metric teal)
        val cmMajorStep =
          when {
            rulerSpanCm <= 25 -> 5.0
            rulerSpanCm <= 60 -> 10.0
            rulerSpanCm <= 150 -> 25.0
            rulerSpanCm <= 400 -> 50.0
            rulerSpanCm <= 1200 -> 200.0
            else -> 500.0
          }
        val cmMinorStep = cmMajorStep / 5.0
        var cmVal = 0.0
        while (cmVal <= rulerSpanCm + 0.001) {
          val x = padH + (cmVal / rulerSpanCm).toFloat() * usableWidth
          val isMajor = ((cmVal / cmMajorStep) % 1.0) < 0.01 || ((cmVal / cmMajorStep) % 1.0) > 0.99
          val tickH = if (isMajor) 13.dp.toPx() else 6.dp.toPx()
          drawLine(
            color = if (isMajor) colors.metricAccent else colors.tapeInk.copy(alpha = 0.55f),
            start = Offset(x, tapeTop + tapeHeight - tickH),
            end = Offset(x, tapeTop + tapeHeight),
            strokeWidth = if (isMajor) 1.8.dp.toPx() else 1.dp.toPx(),
          )
          if (isMajor && x > padH + 10.dp.toPx() && x < size.width - padH - 10.dp.toPx()) {
            labelPaint.color = metricLabelColor
            val txt =
              if (cmVal >= 100.0 && cmMajorStep >= 100.0) {
                "${ConversionEngine.formatCompact(cmVal / 100.0)}m"
              } else {
                "${cmVal.toInt()}"
              }
            drawContext.canvas.nativeCanvas.drawText(txt, x, tapeTop + tapeHeight + 13.dp.toPx(), labelPaint)
          }
          cmVal += cmMinorStep
        }

        // 7. Live vermilion measurement cursor
        val cursorX = (padH + measureWidth).coerceIn(padH, padH + usableWidth)
        drawLine(
          color = colors.imperialAccent,
          start = Offset(cursorX, 4.dp.toPx()),
          end = Offset(cursorX, tapeTop + tapeHeight + 2.dp.toPx()),
          strokeWidth = 2.5.dp.toPx(),
        )
        drawCircle(
          color = colors.imperialAccent,
          radius = 5.dp.toPx(),
          center = Offset(cursorX, 6.dp.toPx()),
        )
        drawCircle(
          color = Color.White,
          radius = 2.dp.toPx(),
          center = Offset(cursorX, 6.dp.toPx()),
        )

        // Subtle center divider line
        drawLine(
          color = Color(tapeInkArgb).copy(alpha = 0.14f),
          start = Offset(padH + 2.dp.toPx(), tapeTop + tapeHeight / 2f),
          end = Offset(padH + usableWidth - 2.dp.toPx(), tapeTop + tapeHeight / 2f),
          strokeWidth = 1f,
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val countLabel =
        if (result.physicsMode == PhysicsMode.SINGLE_SPECIMEN) {
          "1× scaled ${result.scaleObject.name.lowercase()} (${ConversionEngine.formatCompact(result.unitCount)}× avg mass)"
        } else {
          val suffix = if (result.unitCount > 18) " (compressed view)" else ""
          "${result.scaleObject.emoji} ${ConversionEngine.formatCompact(result.unitCount)} ${result.scaleObject.pluralName.lowercase()}$suffix"
        }
      Text(
        text = countLabel,
        style = MaterialTheme.typography.bodySmall,
        color = inkColor,
      )
      Text(
        text = "Scale: 0–${ConversionEngine.formatLengthMetersOrCm(rulerSpanCm)}",
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
        color = textMuted,
      )
    }
  }
}
