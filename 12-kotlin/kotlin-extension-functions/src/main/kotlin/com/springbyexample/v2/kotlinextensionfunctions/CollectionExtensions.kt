package com.springbyexample.v2.kotlinextensionfunctions

/**
 * Provides extension functions for collection types.
 *
 * Returns the second element of the list, or null when it does not exist.
 *
 * @author Mujuzi Moses
 */
fun <T> List<T>.secondOrNull(): T? {
    return getOrNull(1)
}

/**
 * Returns a map containing each element and its occurrence count.
 */
fun <T> Iterable<T>.frequencies(): Map<T, Int> {
    return groupingBy { it }.eachCount()
}
