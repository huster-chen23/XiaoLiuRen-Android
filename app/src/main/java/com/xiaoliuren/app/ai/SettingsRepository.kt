package com.xiaoliuren.app.ai

import android.content.Context
import android.content.SharedPreferences
import com.xiaoliuren.app.core.LateZiRule

data class GlmSettings(
    val apiKey: String = "",
    val baseUrl: String = DEFAULT_BASE_URL,
    val model: String = DEFAULT_MODEL,
    val lateZiRule: LateZiRule = LateZiRule.TRADITIONAL_23
) {
    val isConfigured: Boolean
        get() = apiKey.isNotBlank() && baseUrl.isNotBlank() && model.isNotBlank()

    companion object {
        const val DEFAULT_BASE_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions"
        const val DEFAULT_MODEL = "glm-5.3-flash"
        val MODEL_PRESETS = listOf(
            "glm-5.3-flash",
            "glm-4.5-flash",
            "glm-4.5-air",
            "glm-4-flash",
            "glm-4-plus"
        )
    }
}

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("xiaoliuren_glm_prefs", Context.MODE_PRIVATE)

    fun load(): GlmSettings = GlmSettings(
        apiKey = prefs.getString(KEY_API_KEY, "").orEmpty(),
        baseUrl = prefs.getString(KEY_BASE_URL, GlmSettings.DEFAULT_BASE_URL)
            .orEmpty()
            .ifBlank { GlmSettings.DEFAULT_BASE_URL },
        model = prefs.getString(KEY_MODEL, GlmSettings.DEFAULT_MODEL)
            .orEmpty()
            .ifBlank { GlmSettings.DEFAULT_MODEL },
        lateZiRule = LateZiRule.fromCode(prefs.getString(KEY_LATE_ZI_RULE, LateZiRule.TRADITIONAL_23.code))
    )

    fun save(settings: GlmSettings) {
        prefs.edit()
            .putString(KEY_API_KEY, settings.apiKey.trim())
            .putString(KEY_BASE_URL, settings.baseUrl.trim().ifBlank { GlmSettings.DEFAULT_BASE_URL })
            .putString(KEY_MODEL, settings.model.trim().ifBlank { GlmSettings.DEFAULT_MODEL })
            .putString(KEY_LATE_ZI_RULE, settings.lateZiRule.code)
            .apply()
    }

    companion object {
        private const val KEY_API_KEY = "glm_api_key"
        private const val KEY_BASE_URL = "glm_base_url"
        private const val KEY_MODEL = "glm_model"
        private const val KEY_LATE_ZI_RULE = "late_zi_rule"
    }
}
