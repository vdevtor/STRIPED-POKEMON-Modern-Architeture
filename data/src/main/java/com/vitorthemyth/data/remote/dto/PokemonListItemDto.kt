package com.vitorthemyth.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
internal data class PokemonListItemDto(
    @field:Json(name = "name") val name: String,
    @field:Json(name = "url") val url: String
)
