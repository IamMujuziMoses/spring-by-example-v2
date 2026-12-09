package com.springbyexample.v2.kotlintesting

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Tests the Calculator class.
 *
 * @author Mujuzi Moses
 */
class CalculatorTest {

    private lateinit var calculator: Calculator

    @BeforeEach
    fun setUp() {
        calculator = Calculator()
    }

    @Test
    fun shouldAddTwoNumbers() {
        assertThat(calculator.add(10, 5)).isEqualTo(15)
    }

    @Test
    fun shouldSubtractTwoNumbers() {
        assertThat(calculator.subtract(10, 5)).isEqualTo(5)
    }

    @Test
    fun shouldMultiplyTwoNumbers() {
        assertThat(calculator.multiply(10, 5)).isEqualTo(50)
    }

    @Test
    fun shouldDivideTwoNumbers() {
        assertThat(calculator.divide(10, 5)).isEqualTo(2)
    }

    @Test
    fun shouldReturnZeroWhenAddingOppositeNumbers() {
        assertThat(calculator.add(10, -10)).isZero()
    }

    @Test
    fun shouldReturnNegativeResultWhenSubtractingLargerNumber() {
        assertThat(calculator.subtract(5, 10)).isEqualTo(-5)
    }

    @Test
    fun shouldThrowArithmeticExceptionWhenDividingByZero() {
        assertThatThrownBy {
            calculator.divide(10, 0)
        }.isInstanceOf(ArithmeticException::class.java)
    }
}
