package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.data.CompareEntry
import com.example.data.CompareInputMode
import com.example.data.ConversionEngine
import com.example.data.ConversionMode
import com.example.data.ConversionResult
import com.example.data.LengthUnit
import com.example.data.ObjectCategory
import com.example.data.PhysicsMode
import com.example.data.SanityCheck
import com.example.data.ScaleCatalog
import com.example.data.ScaleObject
import com.example.data.WeightUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

enum class AppTab {
  CONVERT,
  COMPARE,
  CATALOG,
}

data class ScaleUiState(
  val currentTab: AppTab = AppTab.CONVERT,
  val selectedObject: ScaleObject = ScaleCatalog.defaultObject,
  val conversionMode: ConversionMode = ConversionMode.BY_WEIGHT,
  val physicsMode: PhysicsMode = PhysicsMode.STACK_END_TO_END,
  val weightInputText: String = "500",
  val weightUnit: WeightUnit = WeightUnit.GRAMS,
  val countInputText: String = "3",
  val lengthInputText: String = "72",
  val lengthUnit: LengthUnit = LengthUnit.INCHES,
  val result: ConversionResult =
    ConversionEngine.convertByWeight(
      ScaleCatalog.defaultObject,
      500.0,
      WeightUnit.GRAMS,
      PhysicsMode.STACK_END_TO_END,
    ),
  val sanityChecks: List<SanityCheck> =
    ConversionEngine.buildSanityChecks(
      ConversionEngine.convertByWeight(
        ScaleCatalog.defaultObject,
        500.0,
        WeightUnit.GRAMS,
        PhysicsMode.STACK_END_TO_END,
      ).totalLengthCm,
      ScaleCatalog.defaultObject.id,
    ),
  val favorites: Set<String> = setOf("banana", "corgi", "bald_eagle", "soda_can"),
  // Compare ("Chaos Board") state
  val compareMode: CompareInputMode = CompareInputMode.LENGTH,
  val compareLengthText: String = "68",
  val compareLengthUnit: LengthUnit = LengthUnit.INCHES,
  val compareWeightText: String = "150",
  val compareWeightUnit: WeightUnit = WeightUnit.POUNDS,
  val compareCategory: ObjectCategory? = null,
  val compareEntries: List<CompareEntry> =
    ConversionEngine.compareAllByLength(68.0, LengthUnit.INCHES),
  // Catalog state
  val catalogSearch: String = "",
  val catalogCategory: ObjectCategory? = null,
  val catalogFavoritesOnly: Boolean = false,
  val catalogItems: List<ScaleObject> = ScaleCatalog.items,
  // Sheets
  val showObjectPicker: Boolean = false,
  val inspectedObject: ScaleObject? = null,
)

class ScaleViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs =
    application.getSharedPreferences("banana_scale_prefs", Context.MODE_PRIVATE)

  private val _uiState = MutableStateFlow(loadInitialState())
  val uiState: StateFlow<ScaleUiState> = _uiState.asStateFlow()

  private fun loadInitialState(): ScaleUiState {
    val savedFavs =
      prefs.getStringSet(KEY_FAVORITES, setOf("banana", "corgi", "bald_eagle", "soda_can"))
        ?.toSet() ?: setOf("banana", "corgi", "bald_eagle", "soda_can")
    val savedObjId = prefs.getString(KEY_LAST_OBJECT, ScaleCatalog.STANDARD_BANANA_ID)
    val selected = ScaleCatalog.findById(savedObjId ?: ScaleCatalog.STANDARD_BANANA_ID)
    val savedWeightUnit =
      prefs.getString(KEY_WEIGHT_UNIT, null)?.let { name ->
        WeightUnit.entries.firstOrNull { it.name == name }
      } ?: WeightUnit.GRAMS
    val savedLengthUnit =
      prefs.getString(KEY_LENGTH_UNIT, null)?.let { name ->
        LengthUnit.entries.firstOrNull { it.name == name }
      } ?: LengthUnit.INCHES

    val base =
      ScaleUiState(
        selectedObject = selected,
        weightUnit = savedWeightUnit,
        lengthUnit = savedLengthUnit,
        compareLengthUnit = savedLengthUnit,
        compareWeightUnit = savedWeightUnit,
        favorites = savedFavs,
      )
    return recompute(base)
  }

  private fun recompute(state: ScaleUiState): ScaleUiState {
    val res =
      when (state.conversionMode) {
        ConversionMode.BY_WEIGHT ->
          ConversionEngine.convertByWeight(
            state.selectedObject,
            state.weightInputText.toDoubleOrNull() ?: 0.0,
            state.weightUnit,
            state.physicsMode,
          )
        ConversionMode.BY_COUNT ->
          ConversionEngine.convertByCount(
            state.selectedObject,
            state.countInputText.toDoubleOrNull() ?: 0.0,
          )
        ConversionMode.TO_OBJECTS ->
          ConversionEngine.convertLengthToObjects(
            state.selectedObject,
            state.lengthInputText.toDoubleOrNull() ?: 0.0,
            state.lengthUnit,
          )
      }
    val compare =
      when (state.compareMode) {
        CompareInputMode.LENGTH ->
          ConversionEngine.compareAllByLength(
            state.compareLengthText.toDoubleOrNull() ?: 0.0,
            state.compareLengthUnit,
          )
        CompareInputMode.WEIGHT ->
          ConversionEngine.compareAllByWeight(
            state.compareWeightText.toDoubleOrNull() ?: 0.0,
            state.compareWeightUnit,
          )
      }.filter { state.compareCategory == null || it.scaleObject.category == state.compareCategory }

    val catalog =
      ScaleCatalog.filter(
        category = state.catalogCategory,
        query = state.catalogSearch,
        favorites = state.favorites,
        favoritesOnly = state.catalogFavoritesOnly,
      )

    return state.copy(
      result = res,
      sanityChecks = ConversionEngine.buildSanityChecks(res.totalLengthCm, state.selectedObject.id),
      compareEntries = compare,
      catalogItems = catalog,
    )
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(currentTab = tab) }
  }

  fun selectObject(obj: ScaleObject, closePicker: Boolean = true, switchToConvert: Boolean = false) {
    prefs.edit().putString(KEY_LAST_OBJECT, obj.id).apply()
    _uiState.update { current ->
      val updated =
        current.copy(
          selectedObject = obj,
          showObjectPicker = if (closePicker) false else current.showObjectPicker,
          inspectedObject = if (switchToConvert) null else current.inspectedObject,
          currentTab = if (switchToConvert) AppTab.CONVERT else current.currentTab,
        )
      recompute(updated)
    }
  }

  fun setConversionMode(mode: ConversionMode) {
    _uiState.update { recompute(it.copy(conversionMode = mode)) }
  }

  fun setPhysicsMode(mode: PhysicsMode) {
    _uiState.update { recompute(it.copy(physicsMode = mode)) }
  }

  fun updateWeightInput(raw: String) {
    val clean = ConversionEngine.cleanNumberInput(raw)
    _uiState.update { recompute(it.copy(weightInputText = clean)) }
  }

  fun setWeightUnit(unit: WeightUnit) {
    prefs.edit().putString(KEY_WEIGHT_UNIT, unit.name).apply()
    _uiState.update { current ->
      val currentValue = current.weightInputText.toDoubleOrNull() ?: 0.0
      val grams = currentValue * current.weightUnit.gramsPerUnit
      val converted = if (unit.gramsPerUnit > 0) grams / unit.gramsPerUnit else 0.0
      val nextText =
        if (currentValue == 0.0) current.weightInputText else ConversionEngine.formatCompact(converted).replace(",", "")
      recompute(current.copy(weightUnit = unit, weightInputText = nextText))
    }
  }

  fun updateCountInput(raw: String) {
    val clean = ConversionEngine.cleanNumberInput(raw)
    _uiState.update { recompute(it.copy(countInputText = clean)) }
  }

  fun stepCount(delta: Double) {
    _uiState.update { current ->
      val next = ((current.countInputText.toDoubleOrNull() ?: 0.0) + delta).coerceAtLeast(0.0)
      recompute(current.copy(countInputText = ConversionEngine.formatCompact(next).replace(",", "")))
    }
  }

  fun updateLengthInput(raw: String) {
    val clean = ConversionEngine.cleanNumberInput(raw)
    _uiState.update { recompute(it.copy(lengthInputText = clean)) }
  }

  fun setLengthUnit(unit: LengthUnit) {
    prefs.edit().putString(KEY_LENGTH_UNIT, unit.name).apply()
    _uiState.update { current ->
      val currentValue = current.lengthInputText.toDoubleOrNull() ?: 0.0
      val cm = currentValue * current.lengthUnit.cmPerUnit
      val converted = cm / unit.cmPerUnit
      val nextText =
        if (currentValue == 0.0) current.lengthInputText else ConversionEngine.formatCompact(converted).replace(",", "")
      recompute(current.copy(lengthUnit = unit, lengthInputText = nextText))
    }
  }

  fun applyPresetWeight(grams: Double) {
    _uiState.update { current ->
      val inUnit = grams / current.weightUnit.gramsPerUnit
      recompute(current.copy(weightInputText = ConversionEngine.formatCompact(inUnit).replace(",", "")))
    }
  }

  fun applyPresetLength(cm: Double) {
    _uiState.update { current ->
      val inUnit = cm / current.lengthUnit.cmPerUnit
      recompute(current.copy(lengthInputText = ConversionEngine.formatCompact(inUnit).replace(",", "")))
    }
  }

  fun surpriseMe() {
    val currentId = _uiState.value.selectedObject.id
    val pool = ScaleCatalog.items.filter { it.id != currentId }
    val picked = pool[Random.nextInt(pool.size)]
    if (_uiState.value.currentTab == AppTab.COMPARE) {
      val funLengths = listOf("12", "68", "120", "360", "1056")
      val funWeights = listOf("5", "25", "150", "450", "2500")
      _uiState.update { current ->
        if (current.compareMode == CompareInputMode.LENGTH) {
          recompute(
            current.copy(
              compareLengthUnit = LengthUnit.INCHES,
              compareLengthText = funLengths[Random.nextInt(funLengths.size)],
            )
          )
        } else {
          recompute(
            current.copy(
              compareWeightUnit = WeightUnit.POUNDS,
              compareWeightText = funWeights[Random.nextInt(funWeights.size)],
            )
          )
        }
      }
    } else {
      selectObject(picked)
    }
  }

  fun toggleFavorite(id: String) {
    _uiState.update { current ->
      val nextFavs =
        if (id in current.favorites) current.favorites - id else current.favorites + id
      prefs.edit().putStringSet(KEY_FAVORITES, nextFavs).apply()
      recompute(current.copy(favorites = nextFavs))
    }
  }

  // Compare screen actions
  fun setCompareMode(mode: CompareInputMode) {
    _uiState.update { recompute(it.copy(compareMode = mode)) }
  }

  fun updateCompareLength(raw: String) {
    _uiState.update { recompute(it.copy(compareLengthText = ConversionEngine.cleanNumberInput(raw))) }
  }

  fun setCompareLengthUnit(unit: LengthUnit) {
    _uiState.update { current ->
      val v = current.compareLengthText.toDoubleOrNull() ?: 0.0
      val converted = (v * current.compareLengthUnit.cmPerUnit) / unit.cmPerUnit
      val text = if (v == 0.0) current.compareLengthText else ConversionEngine.formatCompact(converted).replace(",", "")
      recompute(current.copy(compareLengthUnit = unit, compareLengthText = text))
    }
  }

  fun updateCompareWeight(raw: String) {
    _uiState.update { recompute(it.copy(compareWeightText = ConversionEngine.cleanNumberInput(raw))) }
  }

  fun setCompareWeightUnit(unit: WeightUnit) {
    _uiState.update { current ->
      val v = current.compareWeightText.toDoubleOrNull() ?: 0.0
      val converted = (v * current.compareWeightUnit.gramsPerUnit) / unit.gramsPerUnit
      val text = if (v == 0.0) current.compareWeightText else ConversionEngine.formatCompact(converted).replace(",", "")
      recompute(current.copy(compareWeightUnit = unit, compareWeightText = text))
    }
  }

  fun setCompareCategory(category: ObjectCategory?) {
    _uiState.update { recompute(it.copy(compareCategory = category)) }
  }

  // Catalog actions
  fun updateCatalogSearch(query: String) {
    _uiState.update { recompute(it.copy(catalogSearch = query)) }
  }

  fun setCatalogCategory(category: ObjectCategory?, favoritesOnly: Boolean = false) {
    _uiState.update {
      recompute(it.copy(catalogCategory = category, catalogFavoritesOnly = favoritesOnly))
    }
  }

  // Sheet controls
  fun setShowObjectPicker(show: Boolean) {
    _uiState.update { it.copy(showObjectPicker = show) }
  }

  fun inspectObject(obj: ScaleObject?) {
    _uiState.update { it.copy(inspectedObject = obj) }
  }

  fun getShareText(): String = ConversionEngine.buildShareMessage(_uiState.value.result)

  companion object {
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_LAST_OBJECT = "last_object_id"
    private const val KEY_WEIGHT_UNIT = "weight_unit"
    private const val KEY_LENGTH_UNIT = "length_unit"
  }
}
