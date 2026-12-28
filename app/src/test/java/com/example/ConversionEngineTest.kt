package com.example

import com.example.data.ConversionEngine
import com.example.data.LengthUnit
import com.example.data.PhysicsMode
import com.example.data.ScaleCatalog
import com.example.data.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversionEngineTest {

  private val banana = ScaleCatalog.defaultObject

  @Test
  fun weightToLength_stackMode_matchesAverageLinearRatio() {
    val result =
      ConversionEngine.convertByWeight(
        scaleObject = banana,
        inputWeight = banana.avgWeightGrams * 3.0,
        weightUnit = WeightUnit.GRAMS,
        physicsMode = PhysicsMode.STACK_END_TO_END,
      )
    assertEquals(3.0, result.unitCount, 1e-6)
    assertEquals(banana.avgLengthCm * 3.0, result.totalLengthCm, 1e-6)
    assertEquals((banana.avgLengthCm * 3.0) / 2.54, result.totalLengthInches, 1e-6)
  }

  @Test
  fun weightToLength_singleSpecimen_usesCubeRootScaling() {
    val result =
      ConversionEngine.convertByWeight(
        scaleObject = banana,
        inputWeight = banana.avgWeightGrams * 8.0,
        weightUnit = WeightUnit.GRAMS,
        physicsMode = PhysicsMode.SINGLE_SPECIMEN,
      )
    assertEquals(8.0, result.unitCount, 1e-6)
    assertEquals(banana.avgLengthCm * 2.0, result.totalLengthCm, 1e-6)
  }

  @Test
  fun lengthToObjects_convertsFeetAndInchesAccurately() {
    val res = ConversionEngine.convertLengthToObjects(banana, 6.0, LengthUnit.FEET)
    assertEquals(182.88, res.totalLengthCm, 1e-4)
    assertEquals(72.0, res.totalLengthInches, 1e-4)
    assertEquals(182.88 / banana.avgLengthCm, res.unitCount, 1e-4)
  }

  @Test
  fun catalog_hasUniqueIdsAndPositiveSpecs() {
    val ids = ScaleCatalog.items.map { it.id }
    assertEquals(ids.size, ids.toSet().size)
    ScaleCatalog.items.forEach { obj ->
      assertTrue("${obj.name} length must be > 0", obj.avgLengthCm > 0.0)
      assertTrue("${obj.name} weight must be > 0", obj.avgWeightGrams > 0.0)
    }
  }
}
