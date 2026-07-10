package com.anakaren.bluetoothvideoplayer.utils

import android.content.Context

class FavoritesManager(context: Context) {

    private val prefs =
        context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun save(title: String) {

        val favorites = getFavorites().toMutableSet()

        favorites.add(title)

        prefs.edit()
            .putStringSet("items", favorites)
            .apply()
    }

    fun getFavorites(): List<String> {

        return prefs
            .getStringSet("items", emptySet())
            ?.sorted()
            ?: emptyList()
    }
}