package com.springbyexample.v2.kotlinconfiguration

/**
 * Provides greeting operations.
 *
 * @author Mujuzi Moses
 */
class GreetingService(private val greetingFormatter: GreetingFormatter) {

    fun greet(name: String): String {
        return greetingFormatter.format(name)
    }
}
