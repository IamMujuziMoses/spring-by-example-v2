package com.springbyexample.v2.kotlindependencyinjection

import org.springframework.stereotype.Repository

/**
 * Stores notification messages.
 *
 * @author Mujuzi Moses
 */
@Repository
class NotificationRepository {

    private val notifications = mutableListOf<String>()

    fun save(notification: String) {
        notifications.add(notification)
    }

    fun findAll(): List<String> = notifications.toList()
}
