package com.harryai.app.service

import android.app.Notification
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

data class Incoming(
    val key: String,
    val sender: String,
    val text: String,
    val replyAction: Notification.Action?
)

object NotificationStore {
    private val items = ArrayDeque<Incoming>()

    @Synchronized fun add(item: Incoming) {
        items.removeAll { it.key == item.key }
        items.addFirst(item)
        while (items.size > 10) items.removeLast()
    }

    @Synchronized fun remove(key: String) { items.removeAll { it.key == key } }

    @Synchronized fun latest(): Incoming? = items.firstOrNull()

    fun reply(context: Context, target: Incoming, message: String): Boolean {
        val action = target.replyAction ?: return false
        val inputs = action.remoteInputs ?: return false
        val results = Bundle()
        inputs.forEach { results.putCharSequence(it.resultKey, message) }
        val intent = Intent()
        RemoteInput.addResultsToIntent(inputs, intent, results)
        return runCatching { action.actionIntent.send(context, 0, intent) }.isSuccess
    }
}

class HarryNotificationListener : NotificationListenerService() {
    private val secret = Regex(
        "otp|one.?time|password|passcode|verification|\\bpin\\b|\\bcvv\\b",
        RegexOption.IGNORE_CASE
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val n = sbn.notification
        if (sbn.packageName == packageName || sbn.isOngoing) return
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        if (n.visibility == Notification.VISIBILITY_SECRET) return

        val sender = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        val text = n.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return
        if (secret.containsMatchIn("$sender $text")) return

        val reply = n.actions?.firstOrNull { !it.remoteInputs.isNullOrEmpty() }
        NotificationStore.add(Incoming(sbn.key, sender, text, reply))
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        NotificationStore.remove(sbn.key)
    }
}