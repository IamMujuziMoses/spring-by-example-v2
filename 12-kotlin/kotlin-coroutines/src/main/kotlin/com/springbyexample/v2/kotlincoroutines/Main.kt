package com.springbyexample.v2.kotlincoroutines

import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/**
 * Entry point for the Kotlin Coroutines example.
 *
 * @author Mujuzi Moses
 */
fun main() = runBlocking {
    val coroutineService = CoroutineService()

    println("Starting Kotlin Coroutines example...")

    launch {
        println("Executing a coroutine using launch.")
    }

    val greeting = coroutineService.fetchGreeting("Moses")
    println(greeting)

    val dashboard = coroutineService.fetchDashboard()

    println("Dashboard:")
    println(dashboard.profile)
    println(dashboard.notifications)
}
