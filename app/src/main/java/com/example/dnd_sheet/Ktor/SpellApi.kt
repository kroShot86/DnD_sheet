package com.example.dnd_sheet.Ktor

import com.example.dnd_sheet.Models.SpellDto
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpellApi @Inject constructor(
    private val ktorClient: KtorClient
) {
    suspend fun getAllSpells(): List<SpellDto> {
        return ktorClient.getClient()
            .get("${KtorClient.BASE_URL}all_spells.json")
            .body()
    }
}