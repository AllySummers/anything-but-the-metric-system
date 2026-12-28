package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConversionEngine
import com.example.data.ScaleCatalog
import com.example.data.ScaleObject
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.scaleColors
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObjectDetailSheet(
  scaleObject: ScaleObject,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onUseInConverter: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colors = MaterialTheme.scaleColors
  val banana = ScaleCatalog.defaultObject
  val lengthVsBanana = scaleObject.avgLengthCm / banana.avgLengthCm
  val weightVsBanana = scaleObject.avgWeightGrams / banana.avgWeightGrams

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.background,
    dragHandle = null,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ObjectEmojiBadge(
          emoji = scaleObject.emoji,
          category = scaleObject.category,
          size = 58.dp,
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          CategoryPill(category = scaleObject.category)
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = scaleObject.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Measured: ${scaleObject.dimensionLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onToggleFavorite,
          modifier = Modifier.testTag("detail_fav_button"),
        ) {
          Icon(
            imageVector =
              if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription =
              stringResource(if (isFavorite) R.string.cd_favorite_on else R.string.cd_favorite_off),
            tint = if (isFavorite) colors.imperialAccent else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("detail_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_back),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        SpecStatTile(
          label = stringResource(R.string.label_avg_length),
          value = "${ConversionEngine.formatCompact(scaleObject.avgLengthInches)} in",
          subValue = "${ConversionEngine.formatCompact(scaleObject.avgLengthCm)} cm",
          accentColor = colors.imperialAccent,
          containerColor = colors.imperialContainer,
          modifier = Modifier.weight(1f),
        )
        SpecStatTile(
          label = stringResource(R.string.label_avg_weight),
          value = ConversionEngine.formatWeightSingle(scaleObject.avgWeightGrams, metricPreferred = false),
          subValue = ConversionEngine.formatWeightSingle(scaleObject.avgWeightGrams, metricPreferred = true),
          accentColor = colors.metricAccent,
          containerColor = colors.metricContainer,
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Linear weight ratio strip
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.label_linear_ratio).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text =
              "${ConversionEngine.formatCompact(scaleObject.ouncesPerInch)} oz/in  ·  ${ConversionEngine.formatCompact(scaleObject.gramsPerCm)} g/cm",
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Compared to 1 Standard Banana
      Text(
        text = stringResource(R.string.sheet_vs_banana).uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        BananaRatioBar(
          label = "Length",
          ratioText = "${ConversionEngine.formatCompact(lengthVsBanana)}× banana",
          progress = (min(lengthVsBanana, 10.0) / 10.0).toFloat(),
          color = colors.imperialAccent,
        )
        BananaRatioBar(
          label = "Weight",
          ratioText = "${ConversionEngine.formatCompact(weightVsBanana)}× banana",
          progress = (min(weightVsBanana, 10.0) / 10.0).toFloat(),
          color = colors.metricAccent,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Field Guide Note
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.tapeYellow.copy(alpha = 0.22f))
            .border(1.dp, colors.tapeYellow.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(14.dp),
      ) {
        Text(
          text = "🍌 ${stringResource(R.string.sheet_field_note).uppercase()}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = scaleObject.fieldNote,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = onUseInConverter,
        shape = RoundedCornerShape(16.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        modifier =
          Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("detail_use_in_converter_button"),
      ) {
        Text(
          text = stringResource(R.string.action_use_in_converter),
          style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun BananaRatioBar(
  label: String,
  ratioText: String,
  progress: Float,
  color: androidx.compose.ui.graphics.Color,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = ratioText,
        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
        color = color,
      )
    }
    Spacer(modifier = Modifier.height(5.dp))
    LinearProgressIndicator(
      progress = { progress.coerceIn(0.03f, 1f) },
      modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
      color = color,
      trackColor = color.copy(alpha = 0.14f),
      strokeCap = StrokeCap.Round,
    )
  }
}
