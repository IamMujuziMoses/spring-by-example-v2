package com.springbyexample.v2.kotlincoroutines

import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

/**
 * Provides operations using Kotlin coroutines.
 *
 * @author Mujuzi Moses
 */
class CoroutineService {

    suspend fun fetchGreeting(name: String): String {
        require(name.isNotBlank()) {
            "Name must not be blank."
        }

        delay(1_000.milliseconds)

        return "Hello, $name!"
    }

    suspend fun fetchProfile(): String {
        delay(1_000.milliseconds)
        return "Profile loaded"
    }

    suspend fun fetchNotifications(): String {
        delay(1_000.milliseconds)
        return "Notifications loaded"
    }

    suspend fun fetchDashboard(): Dashboard = coroutineScope {
        val profile = async {
            fetchProfile()
        }

        val notifications = async {
            fetchNotifications()
        }

        Dashboard(profile = profile.await(), notifications = notifications.await())
    }
}

/**
 * Represents dashboard information.
 */
data class Dashboard(val profile: String, val notifications: String)
