package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class AppLanguage(val code: String) {
    EN("en"),
    MS("ms");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == MS.code) MS else EN
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): ThemeMode = when (code) {
            LIGHT.code -> LIGHT
            DARK.code -> DARK
            else -> SYSTEM
        }
    }
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tuluscar_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val IS_PRO = booleanPreferencesKey("is_pro")
        val IS_GUEST_MODE = booleanPreferencesKey("is_guest_mode")
        val ACTIVE_VEHICLE_ID = stringPreferencesKey("active_vehicle_id")
        val DEMO_SEEDED = booleanPreferencesKey("demo_seeded")
        val CLEARED_LEGACY_PRESEED = booleanPreferencesKey("cleared_legacy_preseed_v1")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PENDING_CLOUD_SYNC = booleanPreferencesKey("pending_cloud_sync")
        val LAST_SYNCED_UID = stringPreferencesKey("last_synced_uid")
        val PENDING_DELETED_VEHICLE_IDS = stringSetPreferencesKey("pending_deleted_vehicle_ids")
    }

    val isProFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_PRO] ?: false
    }

    val isGuestModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_GUEST_MODE] ?: true
    }

    val activeVehicleIdFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_VEHICLE_ID] ?: ""
    }

    val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
    }

    val themeModeFlow: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        ThemeMode.fromCode(prefs[Keys.THEME_MODE])
    }

    val pendingCloudSyncFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.PENDING_CLOUD_SYNC] ?: false
    }

    suspend fun isPro(): Boolean =
        context.dataStore.data.first()[Keys.IS_PRO] ?: false

    suspend fun getLanguage(): AppLanguage =
        AppLanguage.fromCode(context.dataStore.data.first()[Keys.APP_LANGUAGE])

    suspend fun getLastSyncedUid(): String =
        context.dataStore.data.first()[Keys.LAST_SYNCED_UID] ?: ""

    suspend fun setLastSyncedUid(uid: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNCED_UID] = uid
        }
    }

    suspend fun hasPendingCloudSync(): Boolean =
        context.dataStore.data.first()[Keys.PENDING_CLOUD_SYNC] ?: false

    suspend fun setPendingCloudSync(pending: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PENDING_CLOUD_SYNC] = pending
        }
    }

    suspend fun getPendingDeletedVehicleIds(): Set<String> =
        context.dataStore.data.first()[Keys.PENDING_DELETED_VEHICLE_IDS] ?: emptySet()

    suspend fun addPendingDeletedVehicleId(vehicleId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PENDING_DELETED_VEHICLE_IDS] ?: emptySet()
            prefs[Keys.PENDING_DELETED_VEHICLE_IDS] = current + vehicleId
        }
    }

    suspend fun removePendingDeletedVehicleId(vehicleId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PENDING_DELETED_VEHICLE_IDS] ?: emptySet()
            val updated = current - vehicleId
            if (updated.isEmpty()) prefs.remove(Keys.PENDING_DELETED_VEHICLE_IDS)
            else prefs[Keys.PENDING_DELETED_VEHICLE_IDS] = updated
        }
    }

    suspend fun clearPendingDeletedVehicleIds() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.PENDING_DELETED_VEHICLE_IDS)
        }
    }

    suspend fun hasSeededDemo(): Boolean {
        return context.dataStore.data.first()[Keys.DEMO_SEEDED] ?: false
    }

    suspend fun markDemoSeeded(seeded: Boolean = true) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEMO_SEEDED] = seeded
        }
    }

    suspend fun hasClearedLegacyPreseed(): Boolean {
        return context.dataStore.data.first()[Keys.CLEARED_LEGACY_PRESEED] ?: false
    }

    suspend fun markClearedLegacyPreseed(cleared: Boolean = true) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CLEARED_LEGACY_PRESEED] = cleared
        }
    }

    suspend fun setProMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_PRO] = enabled
        }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_GUEST_MODE] = enabled
        }
    }

    suspend fun setActiveVehicleId(vehicleId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_VEHICLE_ID] = vehicleId
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.code
        }
    }
}
