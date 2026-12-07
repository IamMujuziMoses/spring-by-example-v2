package com.springbyexample.v2.kotlinextensionfunctions

/**
 * Returns the number of words in the string.
 *
 * Consecutive whitespace characters are treated as a single separator.
 *
 * @author Mujuzi Moses
 */
fun String.wordCount(): Int {
    return trim().takeIf { it.isNotEmpty() }?.split(Regex("\\s+"))?.size ?: 0
}

/**
 * Checks whether the string is a palindrome.
 *
 * Non-alphanumeric characters are ignored, and comparison is case-insensitive.
 */
fun String.isPalindrome(): Boolean {
    val normalized = filter { it.isLetterOrDigit() }.lowercase()
    return normalized == normalized.reversed()
}

/**
 * Returns the string or a default value when the receiver is null.
 *
 * This demonstrates an extension function on a nullable receiver.
 */
fun String?.orDefault(default: String = "N/A"): String {
    return this ?: default
}
