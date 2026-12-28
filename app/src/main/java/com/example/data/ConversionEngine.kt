package com.example.data

import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object ConversionEngine {

  private const val EPS = 1e-9

  fun convertByWeight(
    scaleObject: ScaleObject,
    inputWeight: Double,
    weightUnit: WeightUnit,
    physicsMode: PhysicsMode,
  ): ConversionResult {
    val safeInput = max(0.0, inputWeight)
    val grams = safeInput * weightUnit.gramsPerUnit
    val count = if (scaleObject.avgWeightGrams > EPS) grams / scaleObject.avgWeightGrams else 0.0
    val lengthCm =
      when (physicsMode) {
        PhysicsMode.STACK_END_TO_END -> count * scaleObject.avgLengthCm
        PhysicsMode.SINGLE_SPECIMEN -> {
          if (count <= 0.0) 0.0 else scaleObject.avgLengthCm * cbrt(count)
        }
      }
    return ConversionResult(
      scaleObject = scaleObject,
      mode = ConversionMode.BY_WEIGHT,
      physicsMode = physicsMode,
      unitCount = count,
      totalLengthCm = lengthCm,
      totalWeightGrams = grams,
    )
  }

  fun convertByCount(scaleObject: ScaleObject, count: Double): ConversionResult {
    val safeCount = max(0.0, count)
    return ConversionResult(
      scaleObject = scaleObject,
      mode = ConversionMode.BY_COUNT,
      physicsMode = PhysicsMode.STACK_END_TO_END,
      unitCount = safeCount,
      totalLengthCm = safeCount * scaleObject.avgLengthCm,
      totalWeightGrams = safeCount * scaleObject.avgWeightGrams,
    )
  }

  fun convertLengthToObjects(
    scaleObject: ScaleObject,
    inputLength: Double,
    lengthUnit: LengthUnit,
  ): ConversionResult {
    val safeInput = max(0.0, inputLength)
    val cm = safeInput * lengthUnit.cmPerUnit
    val count = if (scaleObject.avgLengthCm > EPS) cm / scaleObject.avgLengthCm else 0.0
    return ConversionResult(
      scaleObject = scaleObject,
      mode = ConversionMode.TO_OBJECTS,
      physicsMode = PhysicsMode.STACK_END_TO_END,
      unitCount = count,
      totalLengthCm = cm,
      totalWeightGrams = count * scaleObject.avgWeightGrams,
    )
  }

  fun compareAllByLength(inputLength: Double, lengthUnit: LengthUnit): List<CompareEntry> {
    val cm = max(0.0, inputLength) * lengthUnit.cmPerUnit
    return ScaleCatalog.items.map { obj ->
      CompareEntry(scaleObject = obj, count = cm / obj.avgLengthCm)
    }
  }

  fun compareAllByWeight(inputWeight: Double, weightUnit: WeightUnit): List<CompareEntry> {
    val grams = max(0.0, inputWeight) * weightUnit.gramsPerUnit
    return ScaleCatalog.items.map { obj ->
      CompareEntry(scaleObject = obj, count = grams / obj.avgWeightGrams)
    }
  }

  fun buildSanityChecks(lengthCm: Double, currentObjectId: String): List<SanityCheck> {
    if (lengthCm <= 0.0) return emptyList()
    val candidates =
      listOfNotNull(
        ScaleCatalog.findById("banana").takeIf { it.id != currentObjectId },
        ScaleCatalog.findById("corgi").takeIf { it.id != currentObjectId },
        ScaleCatalog.findById("soda_can").takeIf { it.id != currentObjectId },
        ScaleCatalog.findById("school_bus").takeIf { it.id != currentObjectId },
      )
    val dynamic =
      candidates.take(2).map { ref ->
        val ratio = lengthCm / ref.avgLengthCm
        SanityCheck(
          label = if (abs(ratio - 1.0) < 0.05) ref.name else ref.pluralName,
          emoji = ref.emoji,
          ratio = ratio,
          detail = "${formatCompact(ratio)} ${if (abs(ratio - 1.0) < 0.05) ref.name else ref.pluralName}",
        )
      }
    val humanRatio = lengthCm / 175.0
    val humanCheck =
      SanityCheck(
        label = "avg adults",
        emoji = "🧍",
        ratio = humanRatio,
        detail = "${formatCompact(humanRatio)} avg adults",
      )
    return dynamic + humanCheck
  }

  fun formatCompact(value: Double): String {
    if (!value.isFinite() || value == 0.0) return "0"
    val absVal = abs(value)
    return when {
      absVal >= 10000 -> String.format("%.0f", value)
      absVal >= 1000 -> String.format("%,.0f", value)
      absVal >= 100 -> String.format("%.1f", value).trimEnd('0').trimEnd('.')
      absVal >= 10 -> String.format("%.1f", value)
      absVal >= 1 -> String.format("%.2f", value).trimEnd('0').trimEnd('.')
      absVal >= 0.01 -> String.format("%.2f", value)
      absVal >= 0.001 -> String.format("%.3f", value)
      else -> String.format("%.4f", value)
    }
  }

  fun formatWeightDual(grams: Double): String {
    val metric =
      if (grams >= 1000.0) {
        "${formatCompact(grams / 1000.0)} kg"
      } else {
        "${formatCompact(grams)} g"
      }
    val pounds = grams / 453.59237
    val imperial =
      if (pounds >= 1.0) {
        "${formatCompact(pounds)} lb"
      } else {
        "${formatCompact(grams / 28.349523125)} oz"
      }
    return "$imperial  ·  $metric"
  }

  fun formatWeightSingle(grams: Double, metricPreferred: Boolean): String {
    return if (metricPreferred) {
      if (grams >= 1000.0) "${formatCompact(grams / 1000.0)} kg" else "${formatCompact(grams)} g"
    } else {
      val pounds = grams / 453.59237
      if (pounds >= 1.0) "${formatCompact(pounds)} lb" else "${formatCompact(grams / 28.349523125)} oz"
    }
  }

  fun formatLengthFeetAndInches(totalInches: Double): String {
    if (totalInches < 12.0) return "${formatCompact(totalInches)} in"
    val wholeFeet = (totalInches / 12.0).toLong()
    val remInches = ((totalInches - wholeFeet * 12.0) * 10.0).roundToInt() / 10.0
    return if (remInches >= 12.0) {
      "${wholeFeet + 1} ft 0 in"
    } else {
      "$wholeFeet ft ${formatCompact(remInches)} in"
    }
  }

  fun formatLengthMetersOrCm(cm: Double): String {
    return if (cm >= 100.0) {
      "${formatCompact(cm / 100.0)} m"
    } else {
      "${formatCompact(cm)} cm"
    }
  }

  fun buildShareMessage(result: ConversionResult): String {
    val obj = result.scaleObject
    val label = if (abs(result.unitCount - 1.0) < 0.05) obj.name else obj.pluralName
    val countText = formatCompact(result.unitCount)
    val inText = formatCompact(result.totalLengthInches)
    val cmText = formatCompact(result.totalLengthCm)
    val wtText = formatWeightDual(result.totalWeightGrams)
    return when (result.mode) {
      ConversionMode.BY_WEIGHT -> {
        if (result.physicsMode == PhysicsMode.SINGLE_SPECIMEN) {
          "One ${wtText} ${obj.name.lowercase()} ≈ ${inText} in (${cmText} cm) long. — Anything but the Metric System"
        } else {
          "${wtText} of ${obj.pluralName.lowercase()} ≈ $countText $label laid end-to-end (${inText} in / ${cmText} cm). — Anything but the Metric System"
        }
      }
      ConversionMode.BY_COUNT -> {
        "$countText $label ${obj.emoji} ≈ $inText in (${cmText} cm), est. weight $wtText. — Anything but the Metric System"
      }
      ConversionMode.TO_OBJECTS -> {
        "$inText in ($cmText cm) ≈ $countText $label ${obj.emoji} laid end-to-end ($wtText). — Anything but the Metric System"
      }
    }
  }

  fun cleanNumberInput(raw: String): String {
    val filtered = buildString {
      var dotSeen = false
      for (ch in raw) {
        when {
          ch.isDigit() -> append(ch)
          ch == '.' && !dotSeen -> {
            dotSeen = true
            append(ch)
          }
        }
      }
    }
    return filtered.take(9)
  }

  fun roundedCountHint(value: Double): String {
    return if (value >= 100) value.roundToLong().toString() else formatCompact(value)
  }
}
