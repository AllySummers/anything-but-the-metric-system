package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConversionEngine
import com.example.data.ConversionMode
import com.example.data.LengthUnit
import com.example.data.PhysicsMode
import com.example.data.ScaleCatalog
import com.example.data.ScaleObject
import com.example.data.WeightUnit
import com.example.ui.ScaleUiState
import com.example.ui.components.DraftingRulerCanvas
import com.example.ui.components.ObjectEmojiBadge
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SegmentedPillRow
import com.example.ui.components.UnitChipSelector
import com.example.ui.theme.MetricBigNumberStyle
import com.example.ui.theme.MetricMediumNumberStyle
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.scaleColors
import kotlin.math.abs

private val QuickPickIds =
  listOf("banana", "avocado", "corgi", "bald_eagle", "soda_can", "brick", "basketball", "school_bus")

@Composable
fun ConvertScreen(
  state: ScaleUiState,
  contentPadding: PaddingValues,
  onSelectMode: (ConversionMode) -> Unit,
  onSelectPhysicsMode: (PhysicsMode) -> Unit,
  onSelectObject: (ScaleObject) -> Unit,
  onWeightChange: (String) -> Unit,
  onWeightUnitChange: (WeightUnit) -> Unit,
  onCountChange: (String) -> Unit,
  onStepCount: (Double) -> Unit,
  onLengthChange: (String) -> Unit,
  onLengthUnitChange: (LengthUnit) -> Unit,
  onApplyPresetWeight: (Double) -> Unit,
  onApplyPresetLength: (Double) -> Unit,
  onOpenPicker: () -> Unit,
  onInspectObject: (ScaleObject) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onSurpriseMe: () -> Unit,
  onShare: () -> Unit,
) {
  val colors = MaterialTheme.scaleColors
  val obj = state.selectedObject
  val res = state.result
  val isFav = obj.id in state.favorites
  val quickItems = QuickPickIds.map { ScaleCatalog.findById(it) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 12.dp,
          bottom = contentPadding.calculateBottomPadding() + 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. Clean Serious-but-Fun Official Masthead
      item {
        OfficialMasthead(
          onSurpriseMe = onSurpriseMe,
        )
      }

      // 2. One-Tap Quick Object Strip
      item {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          SectionHeaderRow(
            title = stringResource(R.string.section_quick_pick).uppercase(),
            trailing = {
              Surface(
                onClick = onOpenPicker,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier.heightIn(min = 48.dp).testTag("quick_browse_all_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Text(
                    text = "All ${ScaleCatalog.items.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.imperialAccent,
                  )
                  Icon(
                    imageVector = Icons.Rounded.UnfoldMore,
                    contentDescription = stringResource(R.string.section_change),
                    tint = colors.imperialAccent,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            },
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            quickItems.forEach { item ->
              val selected = item.id == obj.id
              Surface(
                onClick = { onSelectObject(item) },
                shape = RoundedCornerShape(14.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.surface,
                border =
                  BorderStroke(
                    width = 1.dp,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else colors.cardBorder,
                  ),
                modifier = Modifier.heightIn(min = 48.dp).testTag("quick_pick_${item.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(text = item.emoji, style = MaterialTheme.typography.titleMedium)
                  Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                  )
                }
              }
            }
            Surface(
              onClick = onOpenPicker,
              shape = RoundedCornerShape(14.dp),
              color = colors.tapeYellow.copy(alpha = 0.28f),
              border = BorderStroke(1.dp, colors.tapeYellow),
              modifier = Modifier.heightIn(min = 48.dp).testTag("quick_pick_more"),
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(R.string.action_pick_object),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // 3. Natural Input Card (Selected Object + Mode + Value)
      item {
        UnifiedInputCard(
          state = state,
          isFav = isFav,
          onSelectMode = onSelectMode,
          onOpenPicker = onOpenPicker,
          onInspectObject = onInspectObject,
          onToggleFavorite = onToggleFavorite,
          onWeightChange = onWeightChange,
          onWeightUnitChange = onWeightUnitChange,
          onCountChange = onCountChange,
          onStepCount = onStepCount,
          onLengthChange = onLengthChange,
          onLengthUnitChange = onLengthUnitChange,
          onApplyPresetWeight = onApplyPresetWeight,
          onApplyPresetLength = onApplyPresetLength,
        )
      }

      // 4. Certified Equivalent Result Certificate + Live Ruler
      item {
        CertifiedResultCard(
          state = state,
          onSelectPhysicsMode = onSelectPhysicsMode,
          onShare = onShare,
        )
      }

      // 5. Real-World Sanity Check Chips
      if (state.sanityChecks.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeaderRow(
              title = stringResource(R.string.section_comparison_context).uppercase(),
            )
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              state.sanityChecks.forEach { check ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, colors.cardBorder),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(text = check.emoji, style = MaterialTheme.typography.titleMedium)
                    Text(
                      text = check.detail,
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 6. Quiet Framed Editorial Exhibit Art at the bottom (no clutter over inputs!)
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, colors.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Image(
              painter = painterResource(id = R.drawable.img_hero_scale_banner),
              contentDescription = stringResource(R.string.cd_hero_banner),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxWidth().height(112.dp),
            )
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "FIG. 01 — STANDARD FIELD REFERENCES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "NOT TO SCALE",
                style = MaterialTheme.typography.labelSmall,
                color = colors.imperialAccent,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OfficialMasthead(
  onSurpriseMe: () -> Unit,
) {
  val colors = MaterialTheme.scaleColors
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(colors.tapeYellow)
              .border(1.dp, colors.tapeInk, CircleShape),
        )
        Text(
          text = stringResource(R.string.bureau_tag),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 2,
      )
      Text(
        text = stringResource(R.string.tagline),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Surface(
      onClick = onSurpriseMe,
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, colors.cardBorder),
      modifier = Modifier.heightIn(min = 48.dp).testTag("hero_surprise_button"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Casino,
          contentDescription = stringResource(R.string.action_random),
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Random",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun UnifiedInputCard(
  state: ScaleUiState,
  isFav: Boolean,
  onSelectMode: (ConversionMode) -> Unit,
  onOpenPicker: () -> Unit,
  onInspectObject: (ScaleObject) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onWeightChange: (String) -> Unit,
  onWeightUnitChange: (WeightUnit) -> Unit,
  onCountChange: (String) -> Unit,
  onStepCount: (Double) -> Unit,
  onLengthChange: (String) -> Unit,
  onLengthUnitChange: (LengthUnit) -> Unit,
  onApplyPresetWeight: (Double) -> Unit,
  onApplyPresetLength: (Double) -> Unit,
) {
  val colors = MaterialTheme.scaleColors
  val obj = state.selectedObject

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Active reference item header row
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { onOpenPicker() }
          .padding(vertical = 2.dp)
          .testTag("reference_object_card"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ObjectEmojiBadge(emoji = obj.emoji, category = obj.category, size = 48.dp)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = obj.name,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            "${ConversionEngine.formatCompact(obj.avgLengthInches)} in · ${ConversionEngine.formatCompact(obj.avgLengthCm)} cm  |  ${ConversionEngine.formatWeightDual(obj.avgWeightGrams)}",
          style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = { onInspectObject(obj) },
        modifier = Modifier.testTag("inspect_current_object_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = "Official note",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(
        onClick = { onToggleFavorite(obj.id) },
        modifier = Modifier.testTag("toggle_current_favorite_button"),
      ) {
        Icon(
          imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription =
            stringResource(if (isFav) R.string.cd_favorite_on else R.string.cd_favorite_off),
          tint = if (isFav) colors.imperialAccent else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.7f))

    // Mode tabs
    SegmentedPillRow(
      options =
        listOf(
          ConversionMode.BY_WEIGHT to stringResource(R.string.mode_by_weight),
          ConversionMode.BY_COUNT to stringResource(R.string.mode_by_count),
          ConversionMode.TO_OBJECTS to stringResource(R.string.mode_to_objects),
        ),
      selectedOption = state.conversionMode,
      onSelect = onSelectMode,
      tagPrefix = "mode",
    )

    // Mode-specific input controls
    when (state.conversionMode) {
      ConversionMode.BY_WEIGHT -> {
        OutlinedTextField(
          value = state.weightInputText,
          onValueChange = onWeightChange,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          label = { Text("Weight of ${obj.pluralName.lowercase()}") },
          textStyle = MetricBigNumberStyle.copy(color = MaterialTheme.colorScheme.onSurface),
          suffix = {
            Text(
              text = state.weightUnit.symbol,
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
          modifier = Modifier.fillMaxWidth().testTag("weight_input_field"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          UnitChipSelector(
            options = WeightUnit.entries.map { it to it.symbol },
            selectedOption = state.weightUnit,
            accentColor = colors.metricAccent,
            onSelect = onWeightUnitChange,
            tagPrefix = "weight_unit",
          )
        }
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            "1 avg" to obj.avgWeightGrams,
            "500 g" to 500.0,
            "1 lb" to 453.59237,
            "5 lb" to 2267.96,
            "10 kg" to 10000.0,
          ).forEach { (label, grams) ->
            PresetPill(label = label, onClick = { onApplyPresetWeight(grams) })
          }
        }
      }

      ConversionMode.BY_COUNT -> {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            onClick = { onStepCount(-1.0) },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.size(56.dp).testTag("count_decrement_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Remove, contentDescription = "Decrease count")
            }
          }
          OutlinedTextField(
            value = state.countInputText,
            onValueChange = onCountChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            label = { Text("Quantity") },
            textStyle = MetricBigNumberStyle.copy(color = MaterialTheme.colorScheme.onSurface),
            shape = RoundedCornerShape(14.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedBorderColor = colors.imperialAccent,
                unfocusedBorderColor = colors.cardBorder,
              ),
            modifier = Modifier.weight(1f).testTag("count_input_field"),
          )
          Surface(
            onClick = { onStepCount(1.0) },
            shape = RoundedCornerShape(14.dp),
            color = colors.tapeYellow,
            border = BorderStroke(1.dp, colors.tapeInk),
            modifier = Modifier.size(56.dp).testTag("count_increment_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Add, contentDescription = "Increase count", tint = colors.tapeInk)
            }
          }
        }
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(1, 3, 6, 12, 50, 100).forEach { n ->
            PresetPill(label = "$n", onClick = { onCountChange(n.toString()) })
          }
        }
      }

      ConversionMode.TO_OBJECTS -> {
        OutlinedTextField(
          value = state.lengthInputText,
          onValueChange = onLengthChange,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          label = { Text("Target length") },
          textStyle = MetricBigNumberStyle.copy(color = MaterialTheme.colorScheme.onSurface),
          suffix = {
            Text(
              text = state.lengthUnit.symbol,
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
          modifier = Modifier.fillMaxWidth().testTag("length_input_field"),
        )
        UnitChipSelector(
          options = LengthUnit.entries.map { it to it.symbol },
          selectedOption = state.lengthUnit,
          accentColor = colors.imperialAccent,
          onSelect = onLengthUnitChange,
          tagPrefix = "length_unit",
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            "12 in" to 30.48,
            "1 m" to 100.0,
            "6 ft" to 182.88,
            "10 ft" to 304.8,
            "35 ft bus" to 1067.0,
          ).forEach { (label, cm) ->
            PresetPill(label = label, onClick = { onApplyPresetLength(cm) })
          }
        }
      }
    }
  }
}

@Composable
private fun CertifiedResultCard(
  state: ScaleUiState,
  onSelectPhysicsMode: (PhysicsMode) -> Unit,
  onShare: () -> Unit,
) {
  val colors = MaterialTheme.scaleColors
  val res = state.result
  val obj = res.scaleObject
  val unitWord = if (abs(res.unitCount - 1.0) < 0.05) obj.name else obj.pluralName

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surface)
        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp)),
  ) {
    // Deadpan official calibration header strip
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.primary)
          .padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.section_result_header).uppercase(),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = colors.tapeYellow,
        )
        Text(
          text =
            when (state.conversionMode) {
              ConversionMode.BY_WEIGHT ->
                if (state.physicsMode == PhysicsMode.SINGLE_SPECIMEN) {
                  "1 oversized ${obj.name.lowercase()} (${ConversionEngine.formatCompact(res.unitCount)}× avg mass)"
                } else {
                  "≈ ${ConversionEngine.formatCompact(res.unitCount)} $unitWord laid end-to-end"
                }
              ConversionMode.BY_COUNT ->
                "${ConversionEngine.formatCompact(res.unitCount)} $unitWord laid end-to-end"
              ConversionMode.TO_OBJECTS ->
                "${ConversionEngine.formatCompact(res.unitCount)} $unitWord required"
            },
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onShare,
        modifier = Modifier.testTag("result_share_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Share,
          contentDescription = stringResource(R.string.action_share),
          tint = colors.tapeYellow,
        )
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Side-by-side giant Inches (Imperial) & Centimeters (Metric) readouts
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(
          modifier =
            Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .background(colors.imperialContainer)
              .border(1.dp, colors.imperialAccent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
              .padding(14.dp)
              .testTag("result_inches_box"),
        ) {
          Text(
            text = stringResource(R.string.label_inches),
            style = MaterialTheme.typography.labelSmall,
            color = colors.imperialAccent,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = ConversionEngine.formatCompact(res.totalLengthInches),
            style = MetricBigNumberStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = ConversionEngine.formatLengthFeetAndInches(res.totalLengthInches),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = colors.imperialAccent,
            maxLines = 1,
          )
        }

        Column(
          modifier =
            Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .background(colors.metricContainer)
              .border(1.dp, colors.metricAccent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
              .padding(14.dp)
              .testTag("result_cm_box"),
        ) {
          Text(
            text = stringResource(R.string.label_centimeters),
            style = MaterialTheme.typography.labelSmall,
            color = colors.metricAccent,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = ConversionEngine.formatCompact(res.totalLengthCm),
            style = MetricBigNumberStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = ConversionEngine.formatLengthMetersOrCm(res.totalLengthCm),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = colors.metricAccent,
            maxLines = 1,
          )
        }
      }

      // Clean weight summary row
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.label_total_weight).uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = ConversionEngine.formatWeightDual(res.totalWeightGrams),
          style = MetricMediumNumberStyle,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      // Live dual-unit tape measure embedded cleanly (no nested card border)
      DraftingRulerCanvas(
        result = res,
        showOuterBorder = false,
      )

      // Subtle, uncluttered optional toggle only for By Weight mode
      AnimatedVisibility(visible = state.conversionMode == ConversionMode.BY_WEIGHT) {
        Column {
          HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.7f))
          Spacer(modifier = Modifier.height(6.dp))
          val isSingle = state.physicsMode == PhysicsMode.SINGLE_SPECIMEN
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable {
                  onSelectPhysicsMode(
                    if (isSingle) PhysicsMode.STACK_END_TO_END else PhysicsMode.SINGLE_SPECIMEN
                  )
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = stringResource(R.string.physics_specimen_toggle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (isSingle) stringResource(R.string.physics_specimen_hint)
                  else stringResource(R.string.physics_stack_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = isSingle,
              onCheckedChange = { checked ->
                onSelectPhysicsMode(
                  if (checked) PhysicsMode.SINGLE_SPECIMEN else PhysicsMode.STACK_END_TO_END
                )
              },
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = colors.tapeInk,
                  checkedTrackColor = colors.tapeYellow,
                ),
              modifier = Modifier.testTag("single_specimen_switch"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PresetPill(
  label: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    modifier = Modifier.heightIn(min = 48.dp).testTag("preset_${label.lowercase().replace(" ", "_")}"),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}
