package com.springbyexample.v2.kotlindependencyinjection

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.AnnotationConfigApplicationContext

/**
 * Tests Spring dependency injection for notification components.
 *
 * @author Mujuzi Moses
 */
class NotificationServiceTest {

    @Test
    fun shouldRegisterNotificationFormatterBean() {
        withContext { context -> assertThat(context.containsBean("notificationFormatter")).isTrue()
        }
    }

    @Test
    fun shouldRegisterNotificationRepositoryBean() {
        withContext { context -> assertThat(context.containsBean("notificationRepository")).isTrue()
        }
    }

    @Test
    fun shouldRegisterNotificationServiceBean() {
        withContext { context -> assertThat(context.containsBean("notificationService")).isTrue()
        }
    }

    @Test
    fun shouldRetrieveNotificationServiceByType() {
        withContext { context -> val service = context.getBean(NotificationService::class.java)

            assertThat(service).isNotNull()
        }
    }

    @Test
    fun shouldInjectDependenciesIntoNotificationService() {
        withContext { context ->
            val service = context.getBean(NotificationService::class.java)
            val notification = service.send("Moses", "Welcome!")

            assertThat(notification).isEqualTo("Notification for Moses: Welcome!")
            assertThat(service.getNotifications()).containsExactly(notification)
        }
    }

    @Test
    fun shouldFormatNotificationMessage() {
        withContext { context -> val formatter = context.getBean(NotificationFormatter::class.java)

            assertThat(formatter.format("Sarah", "Hello!"))
                .isEqualTo("Notification for Sarah: Hello!")
        }
    }

    @Test
    fun shouldStoreNotificationMessage() {
        withContext { context -> val repository = context.getBean(NotificationRepository::class.java)

            repository.save("Notification message")

            assertThat(repository.findAll()).containsExactly("Notification message")
        }
    }

    @Test
    fun shouldReturnAnEmptyListWhenNoNotificationsHaveBeenStored() {
        withContext { context -> val service = context.getBean(NotificationService::class.java)

            assertThat(service.getNotifications()).isEmpty()
        }
    }

    private fun withContext(test: (AnnotationConfigApplicationContext) -> Unit) {
        AnnotationConfigApplicationContext(AppConfig::class.java).use { context ->
            test(context)
        }
    }
}
