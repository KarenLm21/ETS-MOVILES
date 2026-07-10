package com.anakaren.bluetoothvideoplayer.utils

import android.content.Context

class HistoryManager(context: Context) {

    private val prefs =
        context.getSharedPreferences("history", Context.MODE_PRIVATE)

    fun add(title: String) {

        val history = getHistory().toMutableList()

        history.add(0, title)

        prefs.edit()
            .putString("items", history.joinToString("|"))
            .apply()
    }

    fun getHistory(): List<String> {

        val data = prefs.getString("items", "")

        if (data.isNullOrEmpty())
            return emptyList()

        return data.split("|")
    }
}