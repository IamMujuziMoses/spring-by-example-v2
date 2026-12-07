package com.springbyexample.v2.kotlinnullsafety

/**
 * Demonstrates Kotlin null-safety features.
 *
 * @author Mujuzi Moses
 */
class NullSafety {

    // Nullable and non-nullable values
    fun getDisplayName(name: String?): String {
        return name ?: "Guest"
    }

    // Safe call operator
    fun getEmailLength(email: String?): Int {
        return email?.length ?: 0
    }

    // Chained safe calls
    fun getCity(profile: UserProfile?): String? {
        return profile?.address?.city
    }

    // Elvis operator
    fun getNameOrDefault(profile: UserProfile?): String {
        return profile?.name ?: "Guest"
    }

    // let with nullable values
    fun getUppercaseName(name: String?): String? {
        return name?.let {
            it.uppercase()
        }
    }

    // Nullable return values
    fun parseInteger(value: String?): Int? {
        return value?.toIntOrNull()
    }

    // Safe casts
    fun getStringValue(value: Any?): String? {
        return value as? String
    }

    // Filtering null values from collections
    fun getNonNullNames(names: List<String?>): List<String> {
        return names.filterNotNull()
    }

    // Explicitly throwing an exception when a required value is absent
    fun requireName(name: String?): String {
        return name ?: throw IllegalArgumentException("Name must not be null.")
    }

    // Demonstrates the not-null assertion operator
    fun forceUnwrap(value: String?): String {
        return value!!
    }
}
