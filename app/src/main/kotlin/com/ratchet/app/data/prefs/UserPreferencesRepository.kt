package com.ratchet.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ratchet.app.domain.persona.PersonaMode
import com.ratchet.app.domain.persona.PersonaPolicy
import com.ratchet.app.ui.motion.MotionLevel
import com.ratchet.app.ui.theme.CornerStyle
import com.ratchet.app.ui.theme.DensityMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ratchet_prefs")

data class UserPreferences(
    val darkTheme: Boolean = true,
    val cornerStyle: CornerStyle = CornerStyle.CLIPPED,
    val densityMode: DensityMode = DensityMode.STANDARD,
    val personaPolicy: PersonaPolicy = PersonaPolicy.AUTO,
    val lockedPersonaMode: PersonaMode = PersonaMode.FOCUS,
    val motionLevel: MotionLevel = MotionLevel.FULL,
    val hapticsEnabled: Boolean = true,
    val soundsEnabled: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val CORNER_STYLE = stringPreferencesKey("corner_style")
        val DENSITY_MODE = stringPreferencesKey("density_mode")
        val PERSONA_POLICY = stringPreferencesKey("persona_policy")
        val LOCKED_PERSONA = stringPreferencesKey("locked_persona")
        val MOTION_LEVEL = stringPreferencesKey("motion_level")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val SOUNDS = booleanPreferencesKey("sounds_enabled")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            cornerStyle = runCatching { CornerStyle.valueOf(prefs[Keys.CORNER_STYLE] ?: "") }.getOrDefault(CornerStyle.CLIPPED),
            densityMode = runCatching { DensityMode.valueOf(prefs[Keys.DENSITY_MODE] ?: "") }.getOrDefault(DensityMode.STANDARD),
            personaPolicy = runCatching { PersonaPolicy.valueOf(prefs[Keys.PERSONA_POLICY] ?: "") }.getOrDefault(PersonaPolicy.AUTO),
            lockedPersonaMode = runCatching { PersonaMode.valueOf(prefs[Keys.LOCKED_PERSONA] ?: "") }.getOrDefault(PersonaMode.FOCUS),
            motionLevel = runCatching { MotionLevel.valueOf(prefs[Keys.MOTION_LEVEL] ?: "") }.getOrDefault(MotionLevel.FULL),
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            soundsEnabled = prefs[Keys.SOUNDS] ?: false
        )
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun setCornerStyle(style: CornerStyle) {
        context.dataStore.edit { it[Keys.CORNER_STYLE] = style.name }
    }

    suspend fun setMotionLevel(level: MotionLevel) {
        context.dataStore.edit { it[Keys.MOTION_LEVEL] = level.name }
    }

    suspend fun setPersonaPolicy(policy: PersonaPolicy) {
        context.dataStore.edit { it[Keys.PERSONA_POLICY] = policy.name }
    }

    suspend fun resetAppearance() {
        context.dataStore.edit {
            it.remove(Keys.DARK_THEME)
            it.remove(Keys.CORNER_STYLE)
            it.remove(Keys.DENSITY_MODE)
        }
    }
}
