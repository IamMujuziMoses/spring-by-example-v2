package com.springbyexample.v2.kotlinwebflux

import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.springframework.stereotype.Service

/**
 * Provides greeting operations using Kotlin coroutines and Flow.
 *
 * @author Mujuzi Moses
 */
@Service
class GreetingService(private val greetingFormatter: GreetingFormatter) {

    suspend fun greet(name: String): String {
        require(name.isNotBlank()) {
            "Name must not be blank."
        }

        delay(500.milliseconds)

        return greetingFormatter.format(name)
    }

    fun getGreetings(): List<String> = listOf(
        greetingFormatter.format("Moses"),
        greetingFormatter.format("John"),
        greetingFormatter.format("Sarah")
    )
}
