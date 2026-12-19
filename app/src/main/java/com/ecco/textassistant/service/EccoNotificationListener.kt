package com.ecco.textassistant.service

import android.app.Notification
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.ecco.textassistant.EccoApp

/**
 * Watches incoming notifications. When one comes from a selected app and carries
 * an inline "Reply" action, it fires that action with the configured reply text.
 */
class EccoNotificationListener : NotificationListenerService() {

    private val throttle = ReplyThrottle()

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        runCatching { handle(sbn) }
    }

    override fun onListenerDisconnected() {
        // Ask the system to reconnect us instead of silently staying dead.
        NotificationListenerService.requestRebind(ComponentName(this, EccoNotificationListener::class.java))
    }

    private fun handle(sbn: StatusBarNotification) {
        val repo = (application as EccoApp).settings
        val settings = repo.current

        if (!settings.enabled) return
        if (sbn.packageName == packageName) return
        if (sbn.packageName !in settings.selectedPackages) return
        val replyText = settings.activeReply?.text?.takeIf { it.isNotBlank() } ?: return

        val notification = sbn.notification
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        if (notification.flags and Notification.FLAG_ONGOING_EVENT != 0) return
        if (settings.skipGroups && notification.extras.getBoolean(EXTRA_IS_GROUP_CONVERSATION)) return

        val action = findReplyAction(notification) ?: return

        val key = conversationKey(sbn)
        if (!throttle.tryAcquire(key, settings.cooldownMinutes * 60_000L)) return

        if (sendReply(action, replyText)) {
            repo.recordReplySent()
        } else {
            throttle.release(key)
        }
    }

    /** Looks for a free-text reply action in the normal and Wear-style action lists. */
    private fun findReplyAction(notification: Notification): NotificationCompat.Action? {
        val actions = buildList {
            for (i in 0 until NotificationCompat.getActionCount(notification)) {
                NotificationCompat.getAction(notification, i)?.let { add(it) }
            }
            addAll(NotificationCompat.WearableExtender(notification).actions)
        }
        return actions.firstOrNull { action ->
            action.actionIntent != null &&
                action.remoteInputs?.any { it.allowFreeFormInput } == true
        }
    }

    private fun sendReply(action: NotificationCompat.Action, text: String): Boolean {
        val inputs = action.remoteInputs
            ?.filter { it.allowFreeFormInput }
            ?.toTypedArray()
            ?.takeIf { it.isNotEmpty() }
            ?: return false

        val results = Bundle()
        inputs.forEach { results.putCharSequence(it.resultKey, text) }

        val fillIn = Intent()
        RemoteInput.addResultsToIntent(inputs, fillIn, results)

        val pending = action.actionIntent ?: return false
        return try {
            pending.send(this, 0, fillIn)
            true
        } catch (e: Exception) {
            false // PendingIntent.CanceledException or the app rejected it
        }
    }

    /** One key per chat: package + contact/chat title (falls back to the notification key). */
    private fun conversationKey(sbn: StatusBarNotification): String {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
            ?: extras.getCharSequence(Notification.EXTRA_TITLE)
        return "${sbn.packageName}|${title?.toString()?.takeIf { it.isNotBlank() } ?: sbn.key}"
    }

    private companion object {
        // Same value as Notification.EXTRA_IS_GROUP_CONVERSATION (API 28); literal keeps minSdk 26 clean.
        const val EXTRA_IS_GROUP_CONVERSATION = "android.isGroupConversation"
    }
}
