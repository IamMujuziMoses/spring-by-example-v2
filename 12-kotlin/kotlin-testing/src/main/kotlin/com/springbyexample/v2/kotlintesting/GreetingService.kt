package com.springbyexample.v2.kotlintesting

import org.springframework.stereotype.Service

/**
 * Provides greeting operations.
 *
 * @author Mujuzi Moses
 */
@Service
class GreetingService(private val greetingFormatter: GreetingFormatter) {

    fun greet(name: String): String {
        require(name.isNotBlank()) { "Name must not be blank." }

        return greetingFormatter.format(name)
    }
}
