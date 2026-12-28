package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConversionEngine
import com.example.data.ObjectCategory
import com.example.data.ScaleCatalog
import com.example.data.ScaleObject
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.scaleColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObjectPickerSheet(
  selectedObjectId: String,
  favorites: Set<String>,
  onPick: (ScaleObject) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var query by remember { mutableStateOf("") }
  var category by remember { mutableStateOf<ObjectCategory?>(null) }
  var favOnly by remember { mutableStateOf(false) }

  val filtered =
    remember(query, category, favOnly, favorites) {
      ScaleCatalog.filter(category, query, favorites, favOnly)
    }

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
          .fillMaxHeight(0.86f)
          .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.sheet_pick_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("picker_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_back),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = {
          Icon(Icons.Rounded.Search, contentDescription = null)
        },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(
              onClick = { query = "" },
              modifier = Modifier.testTag("picker_clear_search"),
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
            unfocusedBorderColor = MaterialTheme.scaleColors.cardBorder,
          ),
        modifier = Modifier.fillMaxWidth().testTag("picker_search_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      CategoryFilterStrip(
        selectedCategory = category,
        includeFavorites = true,
        favoritesOnly = favOnly,
        onSelectAll = {
          category = null
          favOnly = false
        },
        onSelectFavorites = {
          category = null
          favOnly = true
        },
        onSelectCategory = {
          category = it
          favOnly = false
        },
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (filtered.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(text = "🕵️", style = MaterialTheme.typography.displayMedium)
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
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
          items(filtered, key = { it.id }) { obj ->
            val isSelected = obj.id == selectedObjectId
            val isFav = obj.id in favorites
            Surface(
              onClick = { onPick(obj) },
              shape = RoundedCornerShape(16.dp),
              color =
                if (isSelected) MaterialTheme.scaleColors.tapeYellow.copy(alpha = 0.25f)
                else MaterialTheme.colorScheme.surface,
              border =
                BorderStroke(
                  width = if (isSelected) 1.5.dp else 1.dp,
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.scaleColors.cardBorder,
                ),
              modifier = Modifier.fillMaxWidth().testTag("picker_item_${obj.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                ObjectEmojiBadge(emoji = obj.emoji, category = obj.category, size = 46.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = obj.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (isSelected) {
                      Spacer(modifier = Modifier.width(6.dp))
                      Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.scaleColors.imperialAccent,
                        modifier = Modifier.padding(top = 1.dp),
                      )
                    }
                  }
                  Text(
                    text =
                      "${ConversionEngine.formatCompact(obj.avgLengthInches)} in · ${ConversionEngine.formatCompact(obj.avgLengthCm)} cm",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.scaleColors.metricAccent,
                    maxLines = 1,
                  )
                  Text(
                    text = "Avg wt: ${ConversionEngine.formatWeightDual(obj.avgWeightGrams)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                  )
                }
                IconButton(
                  onClick = { onToggleFavorite(obj.id) },
                  modifier = Modifier.testTag("picker_fav_${obj.id}"),
                ) {
                  Icon(
                    imageVector =
                      if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription =
                      stringResource(if (isFav) R.string.cd_favorite_on else R.string.cd_favorite_off),
                    tint =
                      if (isFav) MaterialTheme.scaleColors.imperialAccent
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
          item { Spacer(modifier = Modifier.height(24.dp)) }
        }
      }
    }
  }
}
