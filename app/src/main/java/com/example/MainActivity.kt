package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.ScaleViewModel
import com.example.ui.components.ObjectDetailSheet
import com.example.ui.components.ObjectPickerSheet
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.ConvertScreen
import com.example.ui.theme.BananaScaleTheme
import com.example.ui.theme.scaleColors

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      BananaScaleTheme {
        BananaScaleApp()
      }
    }
  }
}

private data class NavDestination(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val Destinations =
  listOf(
    NavDestination(
      tab = AppTab.CONVERT,
      labelRes = R.string.tab_convert,
      selectedIcon = Icons.Rounded.Straighten,
      unselectedIcon = Icons.Outlined.Straighten,
      testTag = "nav_convert",
    ),
    NavDestination(
      tab = AppTab.COMPARE,
      labelRes = R.string.tab_compare,
      selectedIcon = Icons.Rounded.Balance,
      unselectedIcon = Icons.Outlined.Balance,
      testTag = "nav_compare",
    ),
    NavDestination(
      tab = AppTab.CATALOG,
      labelRes = R.string.tab_catalog,
      selectedIcon = Icons.Rounded.MenuBook,
      unselectedIcon = Icons.Outlined.MenuBook,
      testTag = "nav_catalog",
    ),
  )

@Composable
fun BananaScaleApp(viewModel: ScaleViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val colors = MaterialTheme.scaleColors
  val shareChooserTitle = stringResource(R.string.share_chooser_title)

  val launchShare = {
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, viewModel.getShareText())
      }
    context.startActivity(Intent.createChooser(intent, shareChooserTitle))
  }

  // Return to Convert tab when backing out of secondary tabs
  if (state.currentTab != AppTab.CONVERT) {
    BackHandler { viewModel.selectTab(AppTab.CONVERT) }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            Destinations.forEach { dest ->
              val selected = state.currentTab == dest.tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.tapeInk,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = colors.tapeYellow,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize()) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.safeDrawing),
          ) {
            Spacer(modifier = Modifier.weight(1f))
            Destinations.forEach { dest ->
              val selected = state.currentTab == dest.tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = {
                  Text(
                    text = stringResource(dest.labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                  )
                },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = colors.tapeInk,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = colors.tapeYellow,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag("${dest.testTag}_rail"),
              )
            }
            Spacer(modifier = Modifier.weight(1f))
          }
          VerticalDivider(
            modifier = Modifier.width(1.dp).fillMaxHeight(),
            color = colors.cardBorder,
          )
        }

        val tabPadding =
          if (useNavRail) {
            PaddingValues(
              top = innerPadding.calculateTopPadding(),
              bottom = innerPadding.calculateBottomPadding(),
            )
          } else {
            innerPadding
          }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          Crossfade(targetState = state.currentTab, label = "tab_crossfade") { tab ->
            when (tab) {
              AppTab.CONVERT ->
                ConvertScreen(
                  state = state,
                  contentPadding = tabPadding,
                  onSelectMode = viewModel::setConversionMode,
                  onSelectPhysicsMode = viewModel::setPhysicsMode,
                  onSelectObject = { obj -> viewModel.selectObject(obj, closePicker = false) },
                  onWeightChange = viewModel::updateWeightInput,
                  onWeightUnitChange = viewModel::setWeightUnit,
                  onCountChange = viewModel::updateCountInput,
                  onStepCount = viewModel::stepCount,
                  onLengthChange = viewModel::updateLengthInput,
                  onLengthUnitChange = viewModel::setLengthUnit,
                  onApplyPresetWeight = viewModel::applyPresetWeight,
                  onApplyPresetLength = viewModel::applyPresetLength,
                  onOpenPicker = { viewModel.setShowObjectPicker(true) },
                  onInspectObject = { viewModel.inspectObject(it) },
                  onToggleFavorite = viewModel::toggleFavorite,
                  onSurpriseMe = viewModel::surpriseMe,
                  onShare = launchShare,
                )

              AppTab.COMPARE ->
                CompareScreen(
                  state = state,
                  contentPadding = tabPadding,
                  onSelectCompareMode = viewModel::setCompareMode,
                  onLengthChange = viewModel::updateCompareLength,
                  onLengthUnitChange = viewModel::setCompareLengthUnit,
                  onWeightChange = viewModel::updateCompareWeight,
                  onWeightUnitChange = viewModel::setCompareWeightUnit,
                  onSelectCategory = viewModel::setCompareCategory,
                  onInspectObject = { viewModel.inspectObject(it) },
                  onSurpriseMe = viewModel::surpriseMe,
                )

              AppTab.CATALOG ->
                CatalogScreen(
                  state = state,
                  contentPadding = tabPadding,
                  onSearchChange = viewModel::updateCatalogSearch,
                  onSelectCategory = viewModel::setCatalogCategory,
                  onToggleFavorite = viewModel::toggleFavorite,
                  onInspectObject = { viewModel.inspectObject(it) },
                )
            }
          }
        }
      }
    }

    if (state.showObjectPicker) {
      ObjectPickerSheet(
        selectedObjectId = state.selectedObject.id,
        favorites = state.favorites,
        onPick = { obj -> viewModel.selectObject(obj, closePicker = true) },
        onToggleFavorite = viewModel::toggleFavorite,
        onDismiss = { viewModel.setShowObjectPicker(false) },
      )
    }

    state.inspectedObject?.let { inspected ->
      ObjectDetailSheet(
        scaleObject = inspected,
        isFavorite = inspected.id in state.favorites,
        onToggleFavorite = { viewModel.toggleFavorite(inspected.id) },
        onUseInConverter = { viewModel.selectObject(inspected, switchToConvert = true) },
        onDismiss = { viewModel.inspectObject(null) },
      )
    }
  }
}
