package com.example.utils

import java.util.Locale

/**
 * High-fidelity conversions for metric and imperial fitness units.
 */
object UnitConverter {
    fun kgToLbs(kg: Double): Double {
        return kg * 2.20462
    }

    fun lbsToKg(lbs: Double): Double {
        return lbs / 2.20462
    }

    fun cmToFeetInches(cm: Double): Pair<Int, Int> {
        val totalInches = cm / 2.54
        val feet = (totalInches / 12).toInt()
        val inches = (totalInches % 12).toInt()
        return Pair(feet, inches)
    }

    fun feetInchesToCm(feet: Int, inches: Int): Double {
        val totalInches = (feet * 12) + inches
        return totalInches * 2.54
    }

    fun formatCmToFeetInchesString(cm: Double): String {
        val (feet, inches) = cmToFeetInches(cm)
        return "$feet' $inches\""
    }

    fun formatWeight(kg: Double, useMetric: Boolean = true): String {
        return if (useMetric) {
            String.format(Locale.getDefault(), "%.1f kg", kg)
        } else {
            String.format(Locale.getDefault(), "%.1f lbs", kgToLbs(kg))
        }
    }

    fun mlToGlasses(ml: Int): Double {
        return ml / 250.0
    }

    fun glassesToMl(glasses: Double): Int {
        return (glasses * 250).toInt()
    }
}
