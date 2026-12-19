package com.ecco.textassistant.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Stores settings in SharedPreferences and exposes them as a StateFlow.
 * The UI observes [settings]; the notification service reads [current].
 */
class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AssistantSettings> = _settings.asStateFlow()

    val current: AssistantSettings get() = _settings.value

    // ---- Public actions -------------------------------------------------

    fun setEnabled(enabled: Boolean) = update { it.copy(enabled = enabled) }

    fun addReply(title: String, text: String) = update {
        val reply = Reply(UUID.randomUUID().toString(), title.trim(), text.trim())
        it.copy(
            replies = it.replies + reply,
            activeReplyId = it.activeReplyId ?: reply.id,
        )
    }

    fun updateReply(id: String, title: String, text: String) = update { s ->
        s.copy(replies = s.replies.map {
            if (it.id == id) it.copy(title = title.trim(), text = text.trim()) else it
        })
    }

    fun deleteReply(id: String) = update { s ->
        if (s.replies.size <= 1) return@update s // always keep one reply
        val remaining = s.replies.filterNot { it.id == id }
        s.copy(
            replies = remaining,
            activeReplyId = if (s.activeReplyId == id) remaining.first().id else s.activeReplyId,
        )
    }

    fun setActiveReply(id: String) = update { it.copy(activeReplyId = id) }

    fun setAppSelected(packageName: String, selected: Boolean) = update {
        it.copy(
            selectedPackages =
                if (selected) it.selectedPackages + packageName else it.selectedPackages - packageName,
        )
    }

    fun setCooldownMinutes(minutes: Int) = update { it.copy(cooldownMinutes = minutes) }

    fun setSkipGroups(skip: Boolean) = update { it.copy(skipGroups = skip) }

    fun recordReplySent() = update { it.copy(repliesSent = it.repliesSent + 1) }

    // ---- Persistence ----------------------------------------------------

    @Synchronized
    private fun update(transform: (AssistantSettings) -> AssistantSettings) {
        val next = transform(_settings.value)
        if (next == _settings.value) return
        _settings.value = next
        save(next)
    }

    private fun load(): AssistantSettings {
        val replies = parseReplies(prefs.getString(KEY_REPLIES, null))
            .ifEmpty { listOf(DEFAULT_REPLY) }
        return AssistantSettings(
            enabled = prefs.getBoolean(KEY_ENABLED, false),
            replies = replies,
            activeReplyId = prefs.getString(KEY_ACTIVE_REPLY, null),
            selectedPackages = prefs.getStringSet(KEY_PACKAGES, emptySet()).orEmpty().toSet(),
            cooldownMinutes = prefs.getInt(KEY_COOLDOWN, 5),
            skipGroups = prefs.getBoolean(KEY_SKIP_GROUPS, true),
            repliesSent = prefs.getInt(KEY_SENT, 0),
        )
    }

    private fun save(s: AssistantSettings) {
        val array = JSONArray()
        s.replies.forEach {
            array.put(JSONObject().put("id", it.id).put("title", it.title).put("text", it.text))
        }
        prefs.edit()
            .putBoolean(KEY_ENABLED, s.enabled)
            .putString(KEY_REPLIES, array.toString())
            .putString(KEY_ACTIVE_REPLY, s.activeReplyId)
            .putStringSet(KEY_PACKAGES, HashSet(s.selectedPackages))
            .putInt(KEY_COOLDOWN, s.cooldownMinutes)
            .putBoolean(KEY_SKIP_GROUPS, s.skipGroups)
            .putInt(KEY_SENT, s.repliesSent)
            .apply()
    }

    private fun parseReplies(json: String?): List<Reply> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).map {
                val o = array.getJSONObject(it)
                Reply(o.getString("id"), o.optString("title"), o.getString("text"))
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val PREFS_NAME = "ecco_settings"
        const val KEY_ENABLED = "enabled"
        const val KEY_REPLIES = "replies"
        const val KEY_ACTIVE_REPLY = "active_reply"
        const val KEY_PACKAGES = "packages"
        const val KEY_COOLDOWN = "cooldown_minutes"
        const val KEY_SKIP_GROUPS = "skip_groups"
        const val KEY_SENT = "replies_sent"

        val DEFAULT_REPLY = Reply(
            id = "default",
            title = "Away",
            text = "Thanks for your message! I can't reply right now, but I'll get back to you soon.",
        )
    }
}
