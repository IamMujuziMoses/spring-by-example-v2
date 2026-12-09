package com.springbyexample.v2.kotlintesting

import org.springframework.stereotype.Component

/**
 * Formats greeting messages.
 *
 * @author Mujuzi Moses
 */
@Component
class GreetingFormatter {

    fun format(name: String): String {
        return "Hello, $name!"
    }
}
