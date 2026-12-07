package com.springbyexample.v2.kotlinextensionfunctions

/**
 * Provides extension functions for integer values.
 *
 * Checks whether the integer is even.
 *
 * @author Mujuzi Moses
 */
fun Int.isEven(): Boolean {
    return this % 2 == 0
}

/**
 * Checks whether the integer is odd.
 */
fun Int.isOdd(): Boolean {
    return this % 2 != 0
}

/**
 * Returns the square of the integer as a Long to reduce overflow risk.
 */
fun Int.square(): Long {
    return toLong() * toLong()
}
