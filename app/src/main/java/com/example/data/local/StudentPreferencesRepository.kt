package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.StudentProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studentDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "speakup_student_prefs"
)

class StudentPreferencesRepository(private val context: Context) {

    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val STUDENT_CLASS = stringPreferencesKey("student_class")
        val CONFIDENCE_BEFORE = intPreferencesKey("confidence_before")
        val CONFIDENCE_AFTER = intPreferencesKey("confidence_after")
        val CHECKED_REFLECTIONS = stringSetPreferencesKey("checked_reflections")
        val REFLECTION_NOTE = stringPreferencesKey("reflection_note")
    }

    val studentProfile: Flow<StudentProfile> = context.studentDataStore.data.map { prefs ->
        StudentProfile(
            name = prefs[Keys.STUDENT_NAME] ?: "Siswa Kelas XI",
            className = prefs[Keys.STUDENT_CLASS] ?: "XI Merdeka 1",
            confidenceBefore = prefs[Keys.CONFIDENCE_BEFORE] ?: 3,
            confidenceAfter = prefs[Keys.CONFIDENCE_AFTER] ?: 4,
            checkedReflections = prefs[Keys.CHECKED_REFLECTIONS] ?: emptySet(),
            reflectionNote = prefs[Keys.REFLECTION_NOTE] ?: ""
        )
    }

    suspend fun updateProfileIdentity(name: String, className: String) {
        context.studentDataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = name.trim().ifEmpty { "Siswa Kelas XI" }
            prefs[Keys.STUDENT_CLASS] = className.trim().ifEmpty { "XI Merdeka 1" }
        }
    }

    suspend fun updateConfidenceBefore(rating: Int) {
        context.studentDataStore.edit { prefs ->
            prefs[Keys.CONFIDENCE_BEFORE] = rating.coerceIn(1, 5)
        }
    }

    suspend fun updateConfidenceAfter(rating: Int) {
        context.studentDataStore.edit { prefs ->
            prefs[Keys.CONFIDENCE_AFTER] = rating.coerceIn(1, 5)
        }
    }

    suspend fun toggleReflectionItem(itemId: String) {
        context.studentDataStore.edit { prefs ->
            val current = prefs[Keys.CHECKED_REFLECTIONS]?.toMutableSet() ?: mutableSetOf()
            if (itemId in current) current.remove(itemId) else current.add(itemId)
            prefs[Keys.CHECKED_REFLECTIONS] = current
        }
    }

    suspend fun updateReflectionNote(note: String) {
        context.studentDataStore.edit { prefs ->
            prefs[Keys.REFLECTION_NOTE] = note
        }
    }
}
