package com.springbyexample.v2.kotlintesting

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Entry point for the Kotlin Testing application.
 *
 * @author Mujuzi Moses
 */
@SpringBootApplication(proxyBeanMethods = false)
class KotlinTestingApplication

fun main(args: Array<String>) {
    runApplication<KotlinTestingApplication>(*args)
}
