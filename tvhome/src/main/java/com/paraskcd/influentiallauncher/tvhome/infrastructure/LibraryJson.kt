// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.tvhome.infrastructure

import com.paraskcd.influentiallauncher.tvhome.domain.model.PcAccount
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcLibrarySnapshot
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcRow
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcRowKind
import com.paraskcd.influentiallauncher.tvhome.domain.model.PcTile
import org.json.JSONArray
import org.json.JSONObject

object LibraryJson {
    private const val ROWS = "rows"
    private const val KIND = "kind"
    private const val TILES = "tiles"
    private const val ID = "id"
    private const val TITLE = "title"
    private const val SUBTITLE = "subtitle"
    private const val INSTALLED = "installed"
    private const val BACKGROUND = "background"
    private const val ART = "art"
    private const val FACES = "faces"
    private const val ACCOUNTS = "accounts"
    private const val NAME = "name"
    private const val DETAIL = "detail"
    private const val ACCENT = "accent"
    private const val ACCENT_DEEP = "accentDeep"
    private const val WALLPAPER = "wallpaper"

    fun parse(text: String): PcLibrarySnapshot {
        val json = JSONObject(text)
        return PcLibrarySnapshot(
            json.text(ACCENT),
            json.text(ACCENT_DEEP),
            json.getJSONArray(ROWS).objects().mapNotNull(::row),
            if (json.has(WALLPAPER)) json.text(WALLPAPER) else null,
        )
    }

    private fun row(json: JSONObject): PcRow? {
        val kind = PcRowKind.of(json.getString(KIND)) ?: return null
        return PcRow(kind, json.getJSONArray(TILES).objects().map(::tile))
    }

    private fun tile(json: JSONObject) = PcTile(
        id = json.getString(ID),
        title = json.getString(TITLE),
        subtitle = json.text(SUBTITLE),
        installed = json.getBoolean(INSTALLED),
        background = json.text(BACKGROUND),
        art = json.getJSONArray(ART).let { slots -> List(slots.length(), slots::getString).toSet() },
        faces = json.optInt(FACES),
        accounts = json.optJSONArray(ACCOUNTS)?.objects().orEmpty().map(::account),
    )

    private fun account(json: JSONObject) = PcAccount(json.getString(ID), json.getString(NAME), json.text(DETAIL))

    private fun JSONObject.text(name: String): String? = if (isNull(name)) null else getString(name)

    private fun JSONArray.objects(): List<JSONObject> = List(length(), ::getJSONObject)
}
