package com.example.dnd_sheet

import com.example.dnd_sheet.Ktor.ItemApi
import com.example.dnd_sheet.Ktor.SpellApi
import com.example.dnd_sheet.Models.ItemDto
import com.example.dnd_sheet.Models.SpellDto
import javax.inject.Inject
import javax.inject.Singleton

data class CachedList<T>(
    val data: List<T>,
    val lastUpdated: Long?,
    val lastError: String?
)

@Singleton
class CatalogCacheRepository @Inject constructor(
    private val cacheDao: CacheDao,
    private val itemApi: ItemApi,
    private val spellApi: SpellApi
) {
    companion object {
        const val KEY_ITEMS = "items"
        const val KEY_SPELLS = "spells"
        const val SEARCH_LIMIT = 10
    }

    suspend fun getItems(): CachedList<ItemDto> {
        val items = cacheDao.getAllItems().map { it.toDto() }
        val meta = cacheDao.getMeta(KEY_ITEMS)
        return CachedList(items, meta?.lastUpdated, meta?.lastError)
    }

    suspend fun searchItems(query: String): CachedList<ItemDto> {
        val items = cacheDao.searchItems(query, SEARCH_LIMIT).map { it.toDto() }
        val meta = cacheDao.getMeta(KEY_ITEMS)
        return CachedList(items, meta?.lastUpdated, meta?.lastError)
    }

    suspend fun refreshItems(): Result<Unit> = runCatching {
        val remote = itemApi.getAllItems()
        cacheDao.replaceItems(remote.map { it.toEntity() })
        cacheDao.upsertMeta(CacheMetaEntity(KEY_ITEMS, System.currentTimeMillis(), null))
    }.onFailure { e ->
        cacheDao.upsertMeta(
            CacheMetaEntity(
                key = KEY_ITEMS,
                lastUpdated = cacheDao.getMeta(KEY_ITEMS)?.lastUpdated ?: 0L,
                lastError = e.message
            )
        )
    }

    suspend fun getSpells(): CachedList<SpellDto> {
        val spells = cacheDao.getAllSpells().map { it.toDto() }
        val meta = cacheDao.getMeta(KEY_SPELLS)
        return CachedList(spells, meta?.lastUpdated, meta?.lastError)
    }

    suspend fun searchSpells(query: String): CachedList<SpellDto> {
        val spells = cacheDao.searchSpells(query, SEARCH_LIMIT).map { it.toDto() }
        val meta = cacheDao.getMeta(KEY_SPELLS)
        return CachedList(spells, meta?.lastUpdated, meta?.lastError)
    }

    suspend fun refreshSpells(): Result<Unit> = runCatching {
        val remote = spellApi.getAllSpells()
        cacheDao.replaceSpells(remote.map { it.toEntity() })
        cacheDao.upsertMeta(CacheMetaEntity(KEY_SPELLS, System.currentTimeMillis(), null))
    }.onFailure { e ->
        cacheDao.upsertMeta(
            CacheMetaEntity(
                key = KEY_SPELLS,
                lastUpdated = cacheDao.getMeta(KEY_SPELLS)?.lastUpdated ?: 0L,
                lastError = e.message
            )
        )
    }
}