package com.springbyexample.v2.kotlinextensionfunctions

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * Tests collection extension functions.
 *
 * @author Mujuzi Moses
 */
class CollectionExtensionsTest {

    @Test
    fun shouldReturnTheSecondElementOfAList() {
        assertThat(listOf("Moses", "Sarah", "John").secondOrNull()).isEqualTo("Sarah")
    }

    @Test
    fun shouldReturnNullWhenListIsEmpty() {
        assertThat(emptyList<String>().secondOrNull()).isNull()
    }

    @Test
    fun shouldReturnNullWhenListContainsOnlyOneElement() {
        assertThat(listOf("Moses").secondOrNull()).isNull()
    }

    @Test
    fun shouldReturnTheFrequencyOfEachElement() {
        val fruits = listOf("Apple", "Banana", "Apple", "Orange", "Banana", "Apple")

        assertThat(fruits.frequencies())
            .containsExactlyInAnyOrderEntriesOf(mapOf("Apple" to 3, "Banana" to 2, "Orange" to 1))
    }

    @Test
    fun shouldReturnAnEmptyMapForAnEmptyCollection() {
        assertThat(emptyList<String>().frequencies()).isEmpty()
    }
}
