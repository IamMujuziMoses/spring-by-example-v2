package com.springbyexample.v2.kotlinspringboot

import org.springframework.stereotype.Service

/**
 * Provides greeting operations.
 *
 * @author Mujuzi Moses
 */
@Service
class GreetingService(private val greetingFormatter: GreetingFormatter) {

    fun greet(name: String): String {
        return greetingFormatter.format(name)
    }
}
