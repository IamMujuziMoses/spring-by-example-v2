package com.springbyexample.v2.kotlinspringboot

import org.springframework.stereotype.Component

/**
 * Formats greeting messages.
 *
 * @author Mujuzi Moses
 */
@Component
class GreetingFormatter {

    fun format(name: String): String {
        return "Hello, $name! Welcome to Kotlin and Spring Boot."
    }
}
