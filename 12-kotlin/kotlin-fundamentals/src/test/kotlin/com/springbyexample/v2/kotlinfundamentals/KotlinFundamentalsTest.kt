package com.springbyexample.v2.kotlinfundamentals

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Tests for Kotlin language fundamentals.
 *
 * @author Mujuzi Moses
 */
class KotlinFundamentalsTest {

    private val fundamentals = KotlinFundamentals()

    @Test
    fun shouldDemonstrateVariables() {
        assertThat(fundamentals.demonstrateVariables()).isEqualTo("Kotlin experience: 2")
    }

    @Test
    fun shouldCalculateTotal() {
        assertThat(fundamentals.calculateTotal(25.0, 3)).isEqualTo(75.0)
    }

    @Test
    fun shouldClassifyPositiveNumber() {
        assertThat(fundamentals.classifyNumber(10)).isEqualTo("Positive")
    }

    @Test
    fun shouldClassifyNumber() {
        assertThat(fundamentals.classifyNumber(10)).isEqualTo("Positive")
    }

    @Test
    fun shouldCalculateRangeSum() {
        assertThat(fundamentals.sumRange(1, 5)).isEqualTo(15)
    }

    @Test
    fun shouldReturnActiveNames() {
        val names = listOf("Moses", "  Sarah  ", "", "John")

        assertThat(fundamentals.getActiveNames(names)).containsExactly("Moses", "Sarah", "John")
    }

    @Test
    fun shouldReturnSortedNumbers() {
        val numbers = listOf(5, 2, 8, 1, 3)

        assertThat(fundamentals.getSortedNumbers(numbers)).containsExactly(1, 2, 3, 5, 8)
    }

    @Test
    fun shouldClassifyNegativeNumber() {
        assertThat(fundamentals.classifyNumber(-5)).isEqualTo("Negative")
    }

    @Test
    fun shouldClassifyZero() {
        assertThat(fundamentals.classifyNumber(0)).isEqualTo("Zero")
    }

}
