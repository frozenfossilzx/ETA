package com.ecco.textassistant.ui

import android.app.Application
import android.content.Intent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ecco.textassistant.EccoApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isMessaging: Boolean,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as EccoApp).settings

    val settings = repo.settings

    private val _apps = MutableStateFlow<List<AppInfo>?>(null)
    /** null while loading. */
    val apps: StateFlow<List<AppInfo>?> = _apps.asStateFlow()

    init {
        loadApps()
    }

    // ---- Actions used by the UI ----
    fun setEnabled(on: Boolean) = repo.setEnabled(on)
    fun addReply(title: String, text: String) = repo.addReply(title, text)
    fun updateReply(id: String, title: String, text: String) = repo.updateReply(id, title, text)
    fun deleteReply(id: String) = repo.deleteReply(id)
    fun setActiveReply(id: String) = repo.setActiveReply(id)
    fun setAppSelected(pkg: String, selected: Boolean) = repo.setAppSelected(pkg, selected)
    fun setCooldownMinutes(minutes: Int) = repo.setCooldownMinutes(minutes)
    fun setSkipGroups(skip: Boolean) = repo.setSkipGroups(skip)

    @Suppress("DEPRECATION")
    private fun loadApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val app = getApplication<Application>()
            val pm = app.packageManager
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

            val list = pm.queryIntentActivities(launcher, 0)
                .map { it.activityInfo.packageName to it }
                .distinctBy { it.first }
                .filter { it.first != app.packageName }
                .map { (pkg, info) ->
                    AppInfo(
                        packageName = pkg,
                        label = info.loadLabel(pm).toString(),
                        icon = runCatching { info.loadIcon(pm).toBitmap(96, 96).asImageBitmap() }.getOrNull(),
                        isMessaging = pkg in KNOWN_MESSAGING,
                    )
                }
                .sortedWith(
                    compareByDescending<AppInfo> { it.isMessaging }
                        .thenBy { it.label.lowercase() },
                )
            _apps.value = list
        }
    }

    private companion object {
        val KNOWN_MESSAGING = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "com.facebook.orca",              // Messenger
            "com.facebook.mlite",             // Messenger Lite
            "org.telegram.messenger",
            "org.thoughtcrime.securesms",     // Signal
            "com.google.android.apps.messaging", // Google Messages (SMS)
            "com.samsung.android.messaging",  // Samsung Messages (SMS)
            "com.android.mms",                // AOSP / MIUI SMS
            "com.instagram.android",
            "com.viber.voip",
            "com.imo.android.imoim",
        )
    }
}
