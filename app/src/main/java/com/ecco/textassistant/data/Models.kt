package com.ecco.textassistant.data

/** A saved auto-reply message. */
data class Reply(
    val id: String,
    val title: String,
    val text: String,
)

/** Everything the user can configure, plus a small usage counter. */
data class AssistantSettings(
    val enabled: Boolean = false,
    val replies: List<Reply> = emptyList(),
    val activeReplyId: String? = null,
    val selectedPackages: Set<String> = emptySet(),
    val cooldownMinutes: Int = 5,
    val skipGroups: Boolean = true,
    val repliesSent: Int = 0,
) {
    /** The reply that will be sent; falls back to the first saved reply. */
    val activeReply: Reply?
        get() = replies.firstOrNull { it.id == activeReplyId } ?: replies.firstOrNull()
}
