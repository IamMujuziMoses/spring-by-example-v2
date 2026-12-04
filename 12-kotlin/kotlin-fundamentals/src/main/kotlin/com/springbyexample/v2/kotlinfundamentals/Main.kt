package com.springbyexample.v2.kotlinfundamentals

/**
 * Entry point for the Kotlin Fundamentals example.
 *
 * @author Mujuzi Moses
 */
fun main() {
    val fundamentals = KotlinFundamentals()

    println(fundamentals.demonstrateVariables())
    println("Total: ${fundamentals.calculateTotal(25.0, 3)}")
    println("Number classification: ${fundamentals.classifyNumber(10)}")
    println("Range sum: ${fundamentals.sumRange(1, 5)}")

    val names = listOf("Moses", "  Sarah  ", "", "John")
    println("Active names: ${fundamentals.getActiveNames(names)}")

    val numbers = listOf(5, 2, 8, 1, 3)
    println("Sorted numbers: ${fundamentals.getSortedNumbers(numbers)}")
}
