package com.springbyexample.v2.kotlinwebflux

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/**
 * Entry point for the Kotlin WebFlux application.
 *
 * @author Mujuzi Moses
 */
@SpringBootApplication(proxyBeanMethods = false)
class KotlinWebFluxApplication

fun main(args: Array<String>) {
    runApplication<KotlinWebFluxApplication>(*args)
}
