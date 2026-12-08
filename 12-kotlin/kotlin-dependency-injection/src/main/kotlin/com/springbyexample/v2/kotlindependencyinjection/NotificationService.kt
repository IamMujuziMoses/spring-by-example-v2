package com.springbyexample.v2.kotlindependencyinjection

import org.springframework.stereotype.Service

/**
 * Provides notification operations.
 *
 * @author Mujuzi Moses
 */
@Service
class NotificationService(private val notificationFormatter: NotificationFormatter,
    private val notificationRepository: NotificationRepository) {

    fun send(recipient: String, message: String): String {
        val notification = notificationFormatter.format(recipient, message)

        notificationRepository.save(notification)

        return notification
    }

    fun getNotifications(): List<String> {
        return notificationRepository.findAll()
    }
}
