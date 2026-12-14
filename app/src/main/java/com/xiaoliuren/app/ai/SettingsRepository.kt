package com.xiaoliuren.app.ai

import android.content.Context
import android.content.SharedPreferences
import com.xiaoliuren.app.core.LateZiRule
import com.xiaoliuren.app.core.ZodiacMatchEngine

enum class ThemeMode(val code: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "宣纸浅色"),
    DARK("dark", "墨韵暗夜");

    companion object {
        fun fromCode(code: String?): ThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

data class UserProfile(
    val enabled: Boolean = false,
    val birthYear: Int = 1998,
    val birthLunarMonth: Int = 1,
    val birthLunarDay: Int = 1,
    val birthShichen: Int = 7, // 默认午时
    val isMale: Boolean = true,
    val houseIndex: Int = 1 // 默认坎宅(坐北朝南)
) {
    val zodiacIndex: Int
        get() = ((birthYear - 4) % 12 + 12) % 12

    val zodiacName: String
        get() = ZodiacMatchEngine.ZODIACS[zodiacIndex]
}

data class GlmSettings(
    val apiKey: String = "",
    val baseUrl: String = DEFAULT_BASE_URL,
    val model: String = DEFAULT_MODEL,
    val lateZiRule: LateZiRule = LateZiRule.TRADITIONAL_23,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val userProfile: UserProfile = UserProfile()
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
        lateZiRule = LateZiRule.fromCode(prefs.getString(KEY_LATE_ZI_RULE, LateZiRule.TRADITIONAL_23.code)),
        themeMode = ThemeMode.fromCode(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.code)),
        userProfile = UserProfile(
            enabled = prefs.getBoolean(KEY_PROFILE_ENABLED, false),
            birthYear = prefs.getInt(KEY_PROFILE_BIRTH_YEAR, 1998).coerceIn(1920, 2030),
            birthLunarMonth = prefs.getInt(KEY_PROFILE_BIRTH_MONTH, 1).coerceIn(1, 12),
            birthLunarDay = prefs.getInt(KEY_PROFILE_BIRTH_DAY, 1).coerceIn(1, 30),
            birthShichen = prefs.getInt(KEY_PROFILE_BIRTH_SHICHEN, 7).coerceIn(1, 12),
            isMale = prefs.getBoolean(KEY_PROFILE_IS_MALE, true),
            houseIndex = prefs.getInt(KEY_PROFILE_HOUSE_IDX, 1).coerceIn(0, 7)
        )
    )

    fun save(settings: GlmSettings) {
        prefs.edit()
            .putString(KEY_API_KEY, settings.apiKey.trim())
            .putString(KEY_BASE_URL, settings.baseUrl.trim().ifBlank { GlmSettings.DEFAULT_BASE_URL })
            .putString(KEY_MODEL, settings.model.trim().ifBlank { GlmSettings.DEFAULT_MODEL })
            .putString(KEY_LATE_ZI_RULE, settings.lateZiRule.code)
            .putString(KEY_THEME_MODE, settings.themeMode.code)
            .putBoolean(KEY_PROFILE_ENABLED, settings.userProfile.enabled)
            .putInt(KEY_PROFILE_BIRTH_YEAR, settings.userProfile.birthYear)
            .putInt(KEY_PROFILE_BIRTH_MONTH, settings.userProfile.birthLunarMonth)
            .putInt(KEY_PROFILE_BIRTH_DAY, settings.userProfile.birthLunarDay)
            .putInt(KEY_PROFILE_BIRTH_SHICHEN, settings.userProfile.birthShichen)
            .putBoolean(KEY_PROFILE_IS_MALE, settings.userProfile.isMale)
            .putInt(KEY_PROFILE_HOUSE_IDX, settings.userProfile.houseIndex)
            .apply()
    }

    fun loadRecentModules(): List<String> =
        prefs.getString(KEY_RECENT_MODULES, "").orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(3)

    fun recordRecentModule(moduleName: String): List<String> {
        val next = (listOf(moduleName) + loadRecentModules().filterNot { it == moduleName }).take(3)
        prefs.edit().putString(KEY_RECENT_MODULES, next.joinToString(",")).apply()
        return next
    }

    fun isProfilePromptDismissed(): Boolean = prefs.getBoolean(KEY_PROFILE_PROMPT_DISMISSED, false)

    fun dismissProfilePrompt() {
        prefs.edit().putBoolean(KEY_PROFILE_PROMPT_DISMISSED, true).apply()
    }

    companion object {
        private const val KEY_API_KEY = "glm_api_key"
        private const val KEY_BASE_URL = "glm_base_url"
        private const val KEY_MODEL = "glm_model"
        private const val KEY_LATE_ZI_RULE = "late_zi_rule"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_PROFILE_ENABLED = "user_profile_enabled"
        private const val KEY_PROFILE_BIRTH_YEAR = "user_profile_birth_year"
        private const val KEY_PROFILE_BIRTH_MONTH = "user_profile_birth_month"
        private const val KEY_PROFILE_BIRTH_DAY = "user_profile_birth_day"
        private const val KEY_PROFILE_BIRTH_SHICHEN = "user_profile_birth_shichen"
        private const val KEY_PROFILE_IS_MALE = "user_profile_is_male"
        private const val KEY_PROFILE_HOUSE_IDX = "user_profile_house_idx"
        private const val KEY_RECENT_MODULES = "recent_toolbox_modules"
        private const val KEY_PROFILE_PROMPT_DISMISSED = "profile_prompt_dismissed"
    }
}
