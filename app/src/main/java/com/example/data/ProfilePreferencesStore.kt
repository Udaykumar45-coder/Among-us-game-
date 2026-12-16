package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.profileDataStore by preferencesDataStore(name = "space_mates_profile")

class ProfilePreferencesStore(private val context: Context) {
    private val keyNickname = stringPreferencesKey("nickname")
    private val keySuitColor = stringPreferencesKey("suit_color")
    private val keyHat = stringPreferencesKey("hat")
    private val keyPet = stringPreferencesKey("pet")
    private val keyMatchesPlayed = longPreferencesKey("matches_played")
    private val keyWins = longPreferencesKey("wins")

    val profileFlow: Flow<UserProfile> = context.profileDataStore.data.map { prefs ->
        UserProfile(
            nickname = prefs[keyNickname] ?: "Orange",
            suitColor = prefs[keySuitColor] ?: "#F37021",
            hat = HatType.fromId(prefs[keyHat]),
            pet = PetType.fromId(prefs[keyPet]),
            matchesPlayed = prefs[keyMatchesPlayed] ?: 0L,
            wins = prefs[keyWins] ?: 0L,
        )
    }

    suspend fun saveAppearance(
        nickname: String,
        suitColor: String,
        hat: HatType,
        pet: PetType,
    ) {
        val safeNick = nickname.trim().ifBlank { "Orange" }.take(12)
        context.profileDataStore.edit { prefs ->
            prefs[keyNickname] = safeNick
            prefs[keySuitColor] = suitColor
            prefs[keyHat] = hat.id
            prefs[keyPet] = pet.id
        }
    }

    suspend fun recordMatchResult(won: Boolean) {
        context.profileDataStore.edit { prefs ->
            val currentPlayed = prefs[keyMatchesPlayed] ?: 0L
            val currentWins = prefs[keyWins] ?: 0L
            prefs[keyMatchesPlayed] = currentPlayed + 1L
            if (won) {
                prefs[keyWins] = currentWins + 1L
            }
        }
    }
}
