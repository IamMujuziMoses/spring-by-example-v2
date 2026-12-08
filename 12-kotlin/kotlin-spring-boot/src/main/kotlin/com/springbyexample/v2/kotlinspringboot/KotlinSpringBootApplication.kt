package com.springbyexample.v2.kotlinspringboot

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Entry point for the Kotlin and Spring Boot application.
 *
 * @author Mujuzi Moses
 */
@SpringBootApplication(proxyBeanMethods = false)
class KotlinSpringBootApplication

fun main(args: Array<String>) {
    runApplication<KotlinSpringBootApplication>(*args)
}
