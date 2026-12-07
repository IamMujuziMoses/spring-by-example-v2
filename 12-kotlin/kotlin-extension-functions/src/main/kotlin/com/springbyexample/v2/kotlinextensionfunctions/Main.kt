package com.springbyexample.v2.kotlinextensionfunctions

/**
 * Entry point for the Kotlin Extension Functions example.
 *
 * @author Mujuzi Moses
 */
fun main() {
    // String extension functions
    val message = "Kotlin extension functions are useful"

    println("Message: $message")
    println("Word count: ${message.wordCount()}")
    println("Is palindrome: ${"Never odd or even".isPalindrome()}")

    // Nullable receiver extension function
    val missingName: String? = null

    println("Name: ${missingName.orDefault()}")
    println("Custom default: ${missingName.orDefault("Guest")}")

    // Collection extension functions
    val names = listOf("Moses", "Sarah", "John")

    println("Second name: ${names.secondOrNull()}")
    println("Second element of empty list: ${emptyList<String>().secondOrNull()}")

    val fruits = listOf("Apple", "Banana", "Apple", "Orange", "Banana", "Apple")

    println("Fruit frequencies: ${fruits.frequencies()}")

    // Number extension functions
    val number = 6

    println("$number is even: ${number.isEven()}")
    println("$number is odd: ${number.isOdd()}")
    println("Square of $number: ${number.square()}")
}
