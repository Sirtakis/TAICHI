package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MeditativeSoundscape
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.audioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tai_chi_audio_prefs"
)

data class SavedAudioPreferences(
    val track: MeditativeSoundscape = MeditativeSoundscape.BAMBOO_GARDEN,
    val volume: Float = 0.55f,
)

class AudioPreferencesRepository(private val context: Context) {

    private object Keys {
        val AMBIENT_TRACK = stringPreferencesKey("ambient_track")
        val AMBIENT_VOLUME = floatPreferencesKey("ambient_volume")
    }

    val audioPreferences: Flow<SavedAudioPreferences> = context.audioDataStore.data.map { prefs ->
        SavedAudioPreferences(
            track = MeditativeSoundscape.fromId(prefs[Keys.AMBIENT_TRACK]),
            volume = (prefs[Keys.AMBIENT_VOLUME] ?: 0.55f).coerceIn(0f, 1f),
        )
    }

    suspend fun getCurrentPreferences(): SavedAudioPreferences = audioPreferences.first()

    suspend fun saveTrack(track: MeditativeSoundscape) {
        context.audioDataStore.edit { prefs ->
            prefs[Keys.AMBIENT_TRACK] = track.id
        }
    }

    suspend fun saveVolume(volume: Float) {
        context.audioDataStore.edit { prefs ->
            prefs[Keys.AMBIENT_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }
}
