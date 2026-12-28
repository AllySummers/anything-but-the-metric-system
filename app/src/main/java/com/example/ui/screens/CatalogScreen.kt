package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConversionEngine
import com.example.data.ObjectCategory
import com.example.data.ScaleObject
import com.example.ui.ScaleUiState
import com.example.ui.components.CategoryFilterStrip
import com.example.ui.components.CategoryPill
import com.example.ui.components.ObjectEmojiBadge
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.scaleColors

@Composable
fun CatalogScreen(
  state: ScaleUiState,
  contentPadding: PaddingValues,
  onSearchChange: (String) -> Unit,
  onSelectCategory: (ObjectCategory?, Boolean) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onInspectObject: (ScaleObject) -> Unit,
) {
  val colors = MaterialTheme.scaleColors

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
        Column {
          Text(
            text = "REFERENCE ARCHIVE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Field Almanac",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.catalog_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Illustrated Category Spotlight Carousel
      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CategoryArtCard(
            title = "Produce",
            subtitle = "12 fruits & veggies",
            imageRes = R.drawable.img_cat_produce,
            contentDesc = stringResource(R.string.cd_cat_produce),
            selected = state.catalogCategory == ObjectCategory.PRODUCE && !state.catalogFavoritesOnly,
            onClick = { onSelectCategory(ObjectCategory.PRODUCE, false) },
          )
          CategoryArtCard(
            title = "Animals",
            subtitle = "10 furry & scaly units",
            imageRes = R.drawable.img_cat_animals,
            contentDesc = stringResource(R.string.cd_cat_animals),
            selected = state.catalogCategory == ObjectCategory.ANIMALS && !state.catalogFavoritesOnly,
            onClick = { onSelectCategory(ObjectCategory.ANIMALS, false) },
          )
          CategoryArtCard(
            title = "Everyday & Icons",
            subtitle = "14 objects & giants",
            imageRes = R.drawable.img_cat_objects,
            contentDesc = stringResource(R.string.cd_cat_objects),
            selected =
              (state.catalogCategory == ObjectCategory.EVERYDAY ||
                state.catalogCategory == ObjectCategory.GIANTS) && !state.catalogFavoritesOnly,
            onClick = { onSelectCategory(ObjectCategory.EVERYDAY, false) },
          )
        }
      }

      // Search Bar
      item {
        OutlinedTextField(
          value = state.catalogSearch,
          onValueChange = onSearchChange,
          placeholder = { Text(stringResource(R.string.search_placeholder)) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (state.catalogSearch.isNotEmpty()) {
              IconButton(
                onClick = { onSearchChange("") },
                modifier = Modifier.testTag("catalog_clear_search"),
              ) {
                Icon(
                  Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.action_clear_search),
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = colors.cardBorder,
            ),
          modifier = Modifier.fillMaxWidth().testTag("catalog_search_input"),
        )
      }

      // Filter chips
      item {
        CategoryFilterStrip(
          selectedCategory = state.catalogCategory,
          includeFavorites = true,
          favoritesOnly = state.catalogFavoritesOnly,
          onSelectAll = { onSelectCategory(null, false) },
          onSelectFavorites = { onSelectCategory(null, true) },
          onSelectCategory = { onSelectCategory(it, false) },
        )
      }

      // Empty state or catalog items
      if (state.catalogItems.isEmpty()) {
        item {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(text = "🔍", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.empty_search_title),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = stringResource(R.string.empty_search_tip),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        items(state.catalogItems, key = { it.id }) { obj ->
          val isFav = obj.id in state.favorites
          Surface(
            onClick = { onInspectObject(obj) },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth().testTag("catalog_item_${obj.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ObjectEmojiBadge(emoji = obj.emoji, category = obj.category, size = 50.dp)
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = obj.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  CategoryPill(category = obj.category)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    text = "${ConversionEngine.formatCompact(obj.avgLengthInches)} in",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = colors.imperialAccent,
                  )
                  Text(
                    text = "${ConversionEngine.formatCompact(obj.avgLengthCm)} cm",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = colors.metricAccent,
                  )
                }
                Text(
                  text =
                    "Wt: ${ConversionEngine.formatWeightDual(obj.avgWeightGrams)}  ·  ${ConversionEngine.formatCompact(obj.gramsPerCm)} g/cm",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(
                onClick = { onToggleFavorite(obj.id) },
                modifier = Modifier.testTag("catalog_fav_${obj.id}"),
              ) {
                Icon(
                  imageVector =
                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                  contentDescription =
                    stringResource(if (isFav) R.string.cd_favorite_on else R.string.cd_favorite_off),
                  tint = if (isFav) colors.imperialAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryArtCard(
  title: String,
  subtitle: String,
  @DrawableRes imageRes: Int,
  contentDesc: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.scaleColors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    border =
      BorderStroke(
        width = if (selected) 2.dp else 1.dp,
        color = if (selected) MaterialTheme.colorScheme.primary else colors.cardBorder,
      ),
    modifier = Modifier.width(166.dp).height(114.dp).testTag("cat_art_${title.lowercase().replace(" ", "_")}"),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = imageRes),
        contentDescription = contentDesc,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.35f to Color.Transparent,
                1.0f to Color(0xCC1C1A16),
              )
            ),
      )
      Column(
        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = Color.White,
          maxLines = 1,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.85f),
          maxLines = 1,
        )
      }
    }
  }
}
