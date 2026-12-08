package com.springbyexample.v2.kotlindependencyinjection

import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration

/**
 * Defines component scanning for the application.
 *
 * @author Mujuzi Moses
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(basePackageClasses = [NotificationService::class])
class AppConfig
