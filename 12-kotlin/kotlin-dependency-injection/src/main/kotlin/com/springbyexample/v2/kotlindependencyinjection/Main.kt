package com.springbyexample.v2.kotlindependencyinjection

import org.springframework.context.annotation.AnnotationConfigApplicationContext

/**
 * Entry point for the Kotlin Dependency Injection example.
 *
 * @author Mujuzi Moses
 */
fun main() {
    AnnotationConfigApplicationContext(AppConfig::class.java).use { context ->
        val notificationService = context.getBean(NotificationService::class.java)

        println(notificationService.send("Moses", "Welcome to Kotlin Dependency Injection!"))
        println("Stored notifications:")
        notificationService.getNotifications().forEach(::println)
    }
}
