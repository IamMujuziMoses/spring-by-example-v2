package com.springbyexample.v2.kotlinextensionfunctions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Tests integer extension functions.
 *
 * @author Mujuzi Moses
 */
class NumberExtensionsTest {

    @Test
    fun shouldIdentifyAnEvenNumber() {
        assertThat(6.isEven()).isTrue()
    }

    @Test
    fun shouldIdentifyANegativeEvenNumber() {
        assertThat((-4).isEven()).isTrue()
    }

    @Test
    fun shouldIdentifyAnOddNumber() {
        assertThat(7.isOdd()).isTrue()
    }

    @Test
    fun shouldIdentifyANegativeOddNumber() {
        assertThat((-3).isOdd()).isTrue()
    }

    @Test
    fun shouldCalculateTheSquareOfAPositiveNumber() {
        assertThat(6.square()).isEqualTo(36L)
    }

    @Test
    fun shouldCalculateTheSquareOfANegativeNumber() {
        assertThat((-5).square()).isEqualTo(25L)
    }

    @Test
    fun shouldCalculateTheSquareOfZero() {
        assertThat(0.square()).isZero()
    }

    @Test
    fun shouldIdentifyZeroAsAnEvenNumber() {
        assertThat(0.isEven()).isTrue()
    }

    @Test
    fun shouldIdentifyZeroAsNotAnOddNumber() {
        assertThat(0.isOdd()).isFalse()
    }

    @Test
    fun shouldIdentifyAnEvenNumberAsNotOdd() {
        assertThat(6.isOdd()).isFalse()
    }

    @Test
    fun shouldIdentifyAnOddNumberAsNotEven() {
        assertThat(7.isEven()).isFalse()
    }
}
