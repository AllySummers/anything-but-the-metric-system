package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CompareInputMode
import com.example.data.ConversionEngine
import com.example.data.LengthUnit
import com.example.data.ObjectCategory
import com.example.data.ScaleObject
import com.example.data.WeightUnit
import com.example.ui.ScaleUiState
import com.example.ui.components.CategoryFilterStrip
import com.example.ui.components.ObjectEmojiBadge
import com.example.ui.components.SegmentedPillRow
import com.example.ui.components.UnitChipSelector
import com.example.ui.components.categoryAccentColor
import com.example.ui.theme.MetricBigNumberStyle
import com.example.ui.theme.MetricMediumNumberStyle
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.scaleColors
import kotlin.math.abs
import kotlin.math.log10

@Composable
fun CompareScreen(
  state: ScaleUiState,
  contentPadding: PaddingValues,
  onSelectCompareMode: (CompareInputMode) -> Unit,
  onLengthChange: (String) -> Unit,
  onLengthUnitChange: (LengthUnit) -> Unit,
  onWeightChange: (String) -> Unit,
  onWeightUnitChange: (WeightUnit) -> Unit,
  onSelectCategory: (ObjectCategory?) -> Unit,
  onInspectObject: (ScaleObject) -> Unit,
  onSurpriseMe: () -> Unit,
) {
  val colors = MaterialTheme.scaleColors
  val maxCount = state.compareEntries.maxOfOrNull { it.count }?.coerceAtLeast(1.0) ?: 1.0
  val maxLog = log10(maxCount + 1.0).coerceAtLeast(0.5)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 14.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "CROSS-REFERENCE",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Compare All",
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(R.string.compare_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            onClick = onSurpriseMe,
            shape = RoundedCornerShape(14.dp),
            color = colors.tapeYellow,
            modifier = Modifier.heightIn(min = 48.dp).testTag("compare_surprise_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                Icons.Rounded.Casino,
                contentDescription = null,
                tint = colors.tapeInk,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Random",
                style = MaterialTheme.typography.labelLarge,
                color = colors.tapeInk,
              )
            }
          }
        }
      }

      // Input panel
      item {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(MaterialTheme.colorScheme.surface)
              .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SegmentedPillRow(
            options =
              listOf(
                CompareInputMode.LENGTH to stringResource(R.string.compare_mode_length),
                CompareInputMode.WEIGHT to stringResource(R.string.compare_mode_weight),
              ),
            selectedOption = state.compareMode,
            onSelect = onSelectCompareMode,
            tagPrefix = "compare_mode",
          )

          if (state.compareMode == CompareInputMode.LENGTH) {
            OutlinedTextField(
              value = state.compareLengthText,
              onValueChange = onLengthChange,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              textStyle = MetricBigNumberStyle.copy(color = MaterialTheme.colorScheme.onSurface),
              suffix = {
                Text(
                  text = state.compareLengthUnit.symbol,
                  style = MaterialTheme.typography.titleLarge,
                  color = colors.imperialAccent,
                )
              },
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                  focusedBorderColor = colors.imperialAccent,
                  unfocusedBorderColor = colors.cardBorder,
                ),
              modifier = Modifier.fillMaxWidth().testTag("compare_length_input"),
            )
            val cm = (state.compareLengthText.toDoubleOrNull() ?: 0.0) * state.compareLengthUnit.cmPerUnit
            Text(
              text =
                "= ${ConversionEngine.formatCompact(cm / 2.54)} in  ·  ${ConversionEngine.formatCompact(cm)} cm",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            UnitChipSelector(
              options = LengthUnit.entries.map { it to it.symbol },
              selectedOption = state.compareLengthUnit,
              accentColor = colors.imperialAccent,
              onSelect = onLengthUnitChange,
              tagPrefix = "compare_len_unit",
            )
          } else {
            OutlinedTextField(
              value = state.compareWeightText,
              onValueChange = onWeightChange,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              textStyle = MetricBigNumberStyle.copy(color = MaterialTheme.colorScheme.onSurface),
              suffix = {
                Text(
                  text = state.compareWeightUnit.symbol,
                  style = MaterialTheme.typography.titleLarge,
                  color = colors.metricAccent,
                )
              },
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                  focusedBorderColor = colors.metricAccent,
                  unfocusedBorderColor = colors.cardBorder,
                ),
              modifier = Modifier.fillMaxWidth().testTag("compare_weight_input"),
            )
            val grams =
              (state.compareWeightText.toDoubleOrNull() ?: 0.0) * state.compareWeightUnit.gramsPerUnit
            Text(
              text = "= ${ConversionEngine.formatWeightDual(grams)}",
              style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            UnitChipSelector(
              options = WeightUnit.entries.map { it to it.symbol },
              selectedOption = state.compareWeightUnit,
              accentColor = colors.metricAccent,
              onSelect = onWeightUnitChange,
              tagPrefix = "compare_wt_unit",
            )
          }
        }
      }

      // Category Filter Strip
      item {
        CategoryFilterStrip(
          selectedCategory = state.compareCategory,
          includeFavorites = false,
          favoritesOnly = false,
          onSelectAll = { onSelectCategory(null) },
          onSelectCategory = { onSelectCategory(it) },
        )
      }

      // Results list
      items(state.compareEntries, key = { it.scaleObject.id }) { entry ->
        val obj = entry.scaleObject
        val accent = categoryAccentColor(obj.category)
        val unitLabel = if (abs(entry.count - 1.0) < 0.05) obj.name else obj.pluralName
        val barProgress =
          (log10(entry.count.coerceAtLeast(0.0) + 1.0) / maxLog).toFloat().coerceIn(0.03f, 1f)

        Surface(
          onClick = { onInspectObject(obj) },
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, colors.cardBorder),
          modifier = Modifier.fillMaxWidth().testTag("compare_row_${obj.id}"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ObjectEmojiBadge(emoji = obj.emoji, category = obj.category, size = 44.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = unitLabel,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = ConversionEngine.formatCompact(entry.count),
                  style = MetricMediumNumberStyle,
                  color = accent,
                )
              }
              Spacer(modifier = Modifier.height(5.dp))
              LinearProgressIndicator(
                progress = { barProgress },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = accent.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text =
                  if (state.compareMode == CompareInputMode.LENGTH) {
                    "1 ${obj.name} = ${ConversionEngine.formatCompact(obj.avgLengthInches)} in · ${ConversionEngine.formatCompact(obj.avgLengthCm)} cm"
                  } else {
                    "1 ${obj.name} = ${ConversionEngine.formatWeightDual(obj.avgWeightGrams)}"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}
