package com.example.data

enum class ObjectCategory(val label: String) {
  PRODUCE("Produce"),
  ANIMALS("Animals"),
  EVERYDAY("Everyday"),
  GIANTS("Icons"),
}

enum class ConversionMode {
  BY_WEIGHT,
  BY_COUNT,
  TO_OBJECTS,
}

enum class PhysicsMode {
  STACK_END_TO_END,
  SINGLE_SPECIMEN,
}

enum class WeightUnit(val symbol: String, val label: String, val gramsPerUnit: Double) {
  GRAMS("g", "Grams", 1.0),
  KILOGRAMS("kg", "Kilograms", 1000.0),
  OUNCES("oz", "Ounces", 28.349523125),
  POUNDS("lb", "Pounds", 453.59237),
}

enum class LengthUnit(val symbol: String, val label: String, val cmPerUnit: Double) {
  INCHES("in", "Inches", 2.54),
  FEET("ft", "Feet", 30.48),
  CENTIMETERS("cm", "Centimeters", 1.0),
  METERS("m", "Meters", 100.0),
}

enum class CompareInputMode {
  LENGTH,
  WEIGHT,
}

data class ScaleObject(
  val id: String,
  val name: String,
  val pluralName: String,
  val category: ObjectCategory,
  val emoji: String,
  val avgLengthCm: Double,
  val avgWeightGrams: Double,
  val dimensionLabel: String,
  val fieldNote: String,
) {
  val avgLengthInches: Double
    get() = avgLengthCm / 2.54

  val avgWeightOunces: Double
    get() = avgWeightGrams / 28.349523125

  val avgWeightPounds: Double
    get() = avgWeightGrams / 453.59237

  val gramsPerCm: Double
    get() = avgWeightGrams / avgLengthCm

  val ouncesPerInch: Double
    get() = avgWeightOunces / avgLengthInches
}

data class ConversionResult(
  val scaleObject: ScaleObject,
  val mode: ConversionMode,
  val physicsMode: PhysicsMode,
  val unitCount: Double,
  val totalLengthCm: Double,
  val totalWeightGrams: Double,
) {
  val totalLengthInches: Double
    get() = totalLengthCm / 2.54

  val totalLengthFeet: Double
    get() = totalLengthInches / 12.0

  val totalLengthMeters: Double
    get() = totalLengthCm / 100.0

  val totalWeightOunces: Double
    get() = totalWeightGrams / 28.349523125

  val totalWeightPounds: Double
    get() = totalWeightGrams / 453.59237

  val totalWeightKg: Double
    get() = totalWeightGrams / 1000.0
}

data class CompareEntry(
  val scaleObject: ScaleObject,
  val count: Double,
)

data class SanityCheck(
  val label: String,
  val emoji: String,
  val ratio: Double,
  val detail: String,
)
