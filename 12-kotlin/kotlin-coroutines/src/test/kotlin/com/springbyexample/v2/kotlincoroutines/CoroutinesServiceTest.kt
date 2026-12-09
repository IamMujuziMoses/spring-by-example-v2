package com.springbyexample.v2.kotlincoroutines

import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

/**
 * Tests the CoroutineService class.
 *
 * @author Mujuzi Moses
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CoroutineServiceTest {

    private val coroutineService = CoroutineService()

    @Test
    fun shouldReturnGreetingAfterDelay() = runTest {
        val greeting = coroutineService.fetchGreeting("Moses")

        assertThat(greeting).isEqualTo("Hello, Moses!")
    }

    @Test
    fun shouldSuspendBeforeReturningGreeting() = runTest {
        val greeting = async {
            coroutineService.fetchGreeting("Moses")
        }

        advanceTimeBy(999.milliseconds)

        assertThat(greeting.isCompleted).isFalse()

        advanceUntilIdle()

        assertThat(greeting.await()).isEqualTo("Hello, Moses!")
    }

    @Test
    fun shouldThrowIllegalArgumentExceptionWhenNameIsBlank() = runTest {
        try {
            coroutineService.fetchGreeting("")
            throw AssertionError("Expected IllegalArgumentException")
        } catch (exception: IllegalArgumentException) {
            assertThat(exception.message).isEqualTo("Name must not be blank.")
        }
    }

    @Test
    fun shouldThrowIllegalArgumentExceptionWhenNameContainsOnlyWhitespace() = runTest {
        try {
            coroutineService.fetchGreeting("   ")
            throw AssertionError("Expected IllegalArgumentException")
        } catch (exception: IllegalArgumentException) {
            assertThat(exception.message).isEqualTo("Name must not be blank.")
        }
    }

    @Test
    fun shouldFetchProfile() = runTest {
        val profile = coroutineService.fetchProfile()

        assertThat(profile).isEqualTo("Profile loaded")
    }

    @Test
    fun shouldFetchNotifications() = runTest {
        val notifications = coroutineService.fetchNotifications()

        assertThat(notifications).isEqualTo("Notifications loaded")
    }

    @Test
    fun shouldFetchDashboardUsingConcurrentCoroutines() = runTest {
        val dashboard = coroutineService.fetchDashboard()

        assertThat(dashboard.profile).isEqualTo("Profile loaded")
        assertThat(dashboard.notifications).isEqualTo("Notifications loaded")
    }

    @Test
    fun shouldCompleteConcurrentDashboardOperationsWithinOneSecond() = runTest {
        val dashboard = coroutineService.fetchDashboard()

        assertThat(dashboard.profile).isEqualTo("Profile loaded")
        assertThat(dashboard.notifications).isEqualTo("Notifications loaded")
        assertThat(currentTime).isEqualTo(1_000)
    }

    @Test
    fun shouldReturnDashboardContainingProfileAndNotifications() = runTest {
        val dashboard = coroutineService.fetchDashboard()

        assertThat(dashboard)
            .isEqualTo(
                Dashboard(profile = "Profile loaded", notifications = "Notifications loaded")
            )
    }

}
