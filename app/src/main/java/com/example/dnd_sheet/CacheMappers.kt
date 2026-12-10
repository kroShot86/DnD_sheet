package com.example.dnd_sheet

import com.example.dnd_sheet.Models.ItemDto
import com.example.dnd_sheet.Models.SpellDto

fun ItemDto.toEntity() = CachedItemEntity(
    name = name, itemType = itemType, weight = weight, count = count,
    damage = damage, damageType = damageType, armorClass = armorClass,
    armorType = armorType, effect = effect, description = description
)

fun CachedItemEntity.toDto() = ItemDto(
    itemType = itemType, name = name, weight = weight, count = count,
    damage = damage, damageType = damageType, armorClass = armorClass,
    armorType = armorType, effect = effect, description = description
)

fun SpellDto.toEntity() = CachedSpellEntity(
    nameRu = nameRu, nameEn = nameEn, level = level, school = school,
    time = time, distance = distance, components = components,
    duration = duration, characterClass = characterClass, text = text
)

fun CachedSpellEntity.toDto() = SpellDto(
    nameRu = nameRu, nameEn = nameEn, level = level, school = school,
    time = time, distance = distance, components = components,
    duration = duration, characterClass = characterClass, text = text
)