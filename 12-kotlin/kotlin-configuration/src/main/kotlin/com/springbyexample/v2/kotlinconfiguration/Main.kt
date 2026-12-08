package com.springbyexample.v2.kotlinconfiguration

import org.springframework.context.annotation.AnnotationConfigApplicationContext

/**
 * Entry point for the Kotlin Configuration example.
 *
 * @author Mujuzi Moses
 */
fun main() {
    val context = AnnotationConfigApplicationContext(AppConfig::class.java)

    context.use { context ->
        val greetingService = context.getBean(GreetingService::class.java)

        println(greetingService.greet("Moses"))
    }
}
