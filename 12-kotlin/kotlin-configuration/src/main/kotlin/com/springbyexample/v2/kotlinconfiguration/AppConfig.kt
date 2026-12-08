package com.springbyexample.v2.kotlinconfiguration

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Defines the Spring application configuration.
 *
 * @author Mujuzi Moses
 */
@Configuration(proxyBeanMethods = false)
class AppConfig {

    @Bean
    fun greetingFormatter(): GreetingFormatter {
        return GreetingFormatter()
    }

    @Bean
    fun greetingService(greetingFormatter: GreetingFormatter): GreetingService {
        return GreetingService(greetingFormatter)
    }
}
