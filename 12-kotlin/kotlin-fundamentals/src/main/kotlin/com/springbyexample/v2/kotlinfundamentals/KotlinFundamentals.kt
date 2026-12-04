package com.springbyexample.v2.kotlinfundamentals

/**
 * Demonstrates fundamental Kotlin language features.
 *
 * @author Mujuzi Moses
 */
class KotlinFundamentals {

    // Variables and type inference
    fun demonstrateVariables(): String {
        val language = "Kotlin"
        var experience = 1

        experience++

        return "$language experience: $experience"
    }

    // Functions, parameters, and return types
    fun calculateTotal(price: Double, quantity: Int): Double {
        return price * quantity
    }

    // Conditional expressions
    fun classifyNumber(number: Int): String {
        return if (number > 0) {
            "Positive"
        } else if (number < 0) {
            "Negative"
        } else {
            "Zero"
        }
    }

    // Loops and ranges
    fun sumRange(start: Int, endInclusive: Int): Int {
        var total = 0

        for (number in start..endInclusive) {
            total += number
        }

        return total
    }

    // Collections and collection operations
    fun getActiveNames(names: List<String>): List<String> {
        return names
            .filter { it.isNotBlank() }
            .map { it.trim() }
    }

    // Demonstrates collection transformations
    fun getSortedNumbers(numbers: List<Int>): List<Int> {
        return numbers.sorted()
    }
}
