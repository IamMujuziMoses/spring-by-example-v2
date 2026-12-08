package com.springbyexample.v2.kotlinconfiguration

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.context.annotation.AnnotationConfigApplicationContext

/**
 * Tests the Spring application configuration.
 *
 * @author Mujuzi Moses
 */
class AppConfigTest {

    @Test
    fun shouldRegisterGreetingFormatterBean() {
        withContext { context -> assertThat(context.containsBean("greetingFormatter")).isTrue()
        }
    }

    @Test
    fun shouldRegisterGreetingServiceBean() {
        withContext { context -> assertThat(context.containsBean("greetingService")).isTrue()
        }
    }

    @Test
    fun shouldRetrieveGreetingFormatterByType() {
        withContext { context -> val formatter = context.getBean(GreetingFormatter::class.java)

            assertThat(formatter).isNotNull()
        }
    }

    @Test
    fun shouldRetrieveGreetingServiceByType() {
        withContext { context -> val service = context.getBean(GreetingService::class.java)

            assertThat(service).isNotNull()
        }
    }

    @Test
    fun shouldInjectGreetingFormatterIntoGreetingService() {
        withContext { context -> val service = context.getBean(GreetingService::class.java)

            assertThat(service.greet("Moses")).isEqualTo("Hello, Moses!")
        }
    }

    @Test
    fun shouldFormatGreetingMessage() {
        withContext { context -> val formatter = context.getBean(GreetingFormatter::class.java)

            assertThat(formatter.format("Sarah")).isEqualTo("Hello, Sarah!")
        }
    }

    @Test
    fun shouldReturnTheSameSingletonGreetingFormatterInstance() {
        withContext { context ->
            val first = context.getBean(GreetingFormatter::class.java)
            val second = context.getBean(GreetingFormatter::class.java)

            assertThat(first).isSameAs(second)
        }
    }

    @Test
    fun shouldReturnTheSameSingletonGreetingServiceInstance() {
        withContext { context ->
            val first = context.getBean(GreetingService::class.java)
            val second = context.getBean(GreetingService::class.java)

            assertThat(first).isSameAs(second)
        }
    }

    private fun withContext(test: (AnnotationConfigApplicationContext) -> Unit) {
        AnnotationConfigApplicationContext(AppConfig::class.java).use { context ->
            test(context)
        }
    }
}
