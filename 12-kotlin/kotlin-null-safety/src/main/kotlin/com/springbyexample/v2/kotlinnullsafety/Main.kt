package com.springbyexample.v2.kotlinnullsafety

/**
 * Entry point for the Kotlin Null Safety example.
 *
 * @author Mujuzi Moses
 */
fun main() {
    val nullSafety = NullSafety()

    // Nullable and non-nullable values
    println("Display name: ${nullSafety.getDisplayName("Moses")}")
    println("Default display name: ${nullSafety.getDisplayName(null)}")

    // Safe call operator
    println("Email length: ${nullSafety.getEmailLength("moses@example.com")}")
    println("Missing email length: ${nullSafety.getEmailLength(null)}")

    // Chained safe calls
    val profile = UserProfile(name = "Moses", email = "moses@example.com", address = Address("Kampala"))

    println("City: ${nullSafety.getCity(profile)}")
    println("Missing city: ${nullSafety.getCity(UserProfile("Sarah", null, null))}")

    // Elvis operator
    println("Profile name: ${nullSafety.getNameOrDefault(profile)}")
    println("Default profile name: ${nullSafety.getNameOrDefault(null)}")

    // let with nullable values
    println("Uppercase name: ${nullSafety.getUppercaseName("Moses")}")
    println("Missing uppercase name: ${nullSafety.getUppercaseName(null)}")

    // Nullable return values
    println("Parsed age: ${nullSafety.parseInteger("30")}")
    println("Invalid age: ${nullSafety.parseInteger("unknown")}")

    // Safe casts
    println("String value: ${nullSafety.getStringValue("Kotlin")}")
    println("Non-string value: ${nullSafety.getStringValue(42)}")

    // Filtering null values from collections
    val names = listOf("Moses", null, "Sarah", null, "John")

    println("Non-null names: ${nullSafety.getNonNullNames(names)}")
}
