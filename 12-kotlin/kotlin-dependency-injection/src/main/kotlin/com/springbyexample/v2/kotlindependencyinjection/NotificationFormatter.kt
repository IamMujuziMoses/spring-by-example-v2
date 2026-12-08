package com.springbyexample.v2.kotlindependencyinjection

import org.springframework.stereotype.Component

/**
 * Formats notification messages.
 *
 * @author Mujuzi Moses
 */
@Component
class NotificationFormatter {

    fun format(recipient: String, message: String): String {
        return "Notification for $recipient: $message"
    }
}
