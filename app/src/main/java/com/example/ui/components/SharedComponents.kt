package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ObjectCategory
import com.example.ui.theme.CatAnimalsTint
import com.example.ui.theme.CatEverydayTint
import com.example.ui.theme.CatGiantsTint
import com.example.ui.theme.CatProduceTint
import com.example.ui.theme.scaleColors

fun categoryAccentColor(category: ObjectCategory): Color =
  when (category) {
    ObjectCategory.PRODUCE -> CatProduceTint
    ObjectCategory.ANIMALS -> CatAnimalsTint
    ObjectCategory.EVERYDAY -> CatEverydayTint
    ObjectCategory.GIANTS -> CatGiantsTint
  }

@Composable
fun ObjectEmojiBadge(
  emoji: String,
  category: ObjectCategory,
  size: Dp = 48.dp,
  modifier: Modifier = Modifier,
) {
  val tint = categoryAccentColor(category)
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(14.dp))
        .background(tint.copy(alpha = 0.13f))
        .border(1.dp, tint.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Text(text = emoji, fontSize = (size.value * 0.48f).sp)
  }
}

@Composable
fun CategoryPill(
  category: ObjectCategory,
  modifier: Modifier = Modifier,
) {
  val tint = categoryAccentColor(category)
  Box(
    modifier =
      modifier
        .clip(CircleShape)
        .background(tint.copy(alpha = 0.12f))
        .padding(horizontal = 8.dp, vertical = 3.dp),
  ) {
    Text(
      text = category.label.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = tint,
      maxLines = 1,
    )
  }
}

@Composable
fun <T> SegmentedPillRow(
  options: List<Pair<T, String>>,
  selectedOption: T,
  onSelect: (T) -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.scaleColors
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
        .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEach { (value, label) ->
      val isSelected = value == selectedOption
      val bgColor by
        animateColorAsState(
          targetValue =
            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
          label = "segment_bg",
        )
      val textColor by
        animateColorAsState(
          targetValue =
            if (isSelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          label = "segment_fg",
        )
      Box(
        modifier =
          Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable { onSelect(value) }
            .semantics { selected = isSelected }
            .testTag("${tagPrefix}_${label.lowercase().replace(" ", "_")}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          color = textColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun <T> UnitChipSelector(
  options: List<Pair<T, String>>,
  selectedOption: T,
  accentColor: Color,
  onSelect: (T) -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    options.forEach { (value, label) ->
      val isSelected = value == selectedOption
      Surface(
        onClick = { onSelect(value) },
        shape = RoundedCornerShape(12.dp),
        color =
          if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceContainer,
        border =
          androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isSelected) accentColor else MaterialTheme.scaleColors.cardBorder,
          ),
        modifier =
          Modifier
            .heightIn(min = 48.dp)
            .semantics { selected = isSelected }
            .testTag("${tagPrefix}_${label.lowercase()}"),
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
fun CategoryFilterStrip(
  selectedCategory: ObjectCategory?,
  includeFavorites: Boolean,
  favoritesOnly: Boolean,
  onSelectAll: () -> Unit,
  onSelectFavorites: () -> Unit = {},
  onSelectCategory: (ObjectCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.scaleColors
  Row(
    modifier = modifier.horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    FilterPillChip(
      label = "All",
      selected = selectedCategory == null && !favoritesOnly,
      accent = MaterialTheme.colorScheme.primary,
      onClick = onSelectAll,
      tag = "filter_all",
    )
    if (includeFavorites) {
      FilterPillChip(
        label = "Saved",
        selected = favoritesOnly,
        accent = colors.imperialAccent,
        onClick = onSelectFavorites,
        tag = "filter_saved",
      )
    }
    ObjectCategory.entries.forEach { cat ->
      FilterPillChip(
        label = cat.label,
        selected = selectedCategory == cat && !favoritesOnly,
        accent = categoryAccentColor(cat),
        onClick = { onSelectCategory(cat) },
        tag = "filter_${cat.name.lowercase()}",
      )
    }
  }
}

@Composable
private fun FilterPillChip(
  label: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = if (selected) accent else MaterialTheme.colorScheme.surface,
    border =
      androidx.compose.foundation.BorderStroke(
        width = 1.dp,
        color = if (selected) accent else MaterialTheme.scaleColors.cardBorder,
      ),
    modifier =
      Modifier
        .heightIn(min = 48.dp)
        .semantics { this.selected = selected }
        .testTag(tag),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color =
          if (selected) {
            if (accent == MaterialTheme.colorScheme.primary) MaterialTheme.colorScheme.onPrimary
            else Color.White
          } else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun SectionHeaderRow(
  title: String,
  badge: String? = null,
  trailing: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (badge != null) {
        Spacer(modifier = Modifier.width(8.dp))
        Box(
          modifier =
            Modifier
              .clip(CircleShape)
              .background(MaterialTheme.scaleColors.tapeYellow.copy(alpha = 0.35f))
              .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
          Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
    if (trailing != null) trailing()
  }
}

@Composable
fun SpecStatTile(
  label: String,
  value: String,
  subValue: String? = null,
  accentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(containerColor)
        .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
        .padding(horizontal = 14.dp, vertical = 12.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = accentColor,
      maxLines = 1,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    if (subValue != null) {
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subValue,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
