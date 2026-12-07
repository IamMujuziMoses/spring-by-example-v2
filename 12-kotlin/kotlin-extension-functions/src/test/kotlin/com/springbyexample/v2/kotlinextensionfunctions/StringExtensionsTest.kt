package com.springbyexample.v2.kotlinextensionfunctions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Tests String extension functions.
 *
 * @author Mujuzi Moses
 */
class StringExtensionsTest {

    @Test
    fun shouldCountWordsInAString() {
        assertThat("Kotlin extension functions".wordCount()).isEqualTo(3)
    }

    @Test
    fun shouldHandleConsecutiveWhitespaceWhenCountingWords() {
        assertThat("Kotlin   extension  functions".wordCount()).isEqualTo(3)
    }

    @Test
    fun shouldReturnZeroForAnEmptyOrWhitespaceOnlyString() {
        assertThat("".wordCount()).isZero()
        assertThat("   ".wordCount()).isZero()
    }

    @Test
    fun shouldIdentifyAPalindrome() {
        assertThat("Never odd or even".isPalindrome()).isTrue()
    }

    @Test
    fun shouldIgnorePunctuationAndCaseWhenCheckingAPalindrome() {
        assertThat("A man, a plan, a canal: Panama!".isPalindrome()).isTrue()
    }

    @Test
    fun shouldIdentifyANonPalindrome() {
        assertThat("Kotlin".isPalindrome()).isFalse()
    }

    @Test
    fun shouldReturnTheOriginalValueWhenNullableReceiverIsNotNull() {
        val name: String? = "Moses"

        assertThat(name.orDefault()).isEqualTo("Moses")
    }

    @Test
    fun shouldReturnTheDefaultValueWhenNullableReceiverIsNull() {
        val name: String? = null

        assertThat(name.orDefault()).isEqualTo("N/A")
    }

    @Test
    fun shouldUseACustomDefaultValueForANullReceiver() {
        val name: String? = null

        assertThat(name.orDefault("Guest")).isEqualTo("Guest")
    }
}
