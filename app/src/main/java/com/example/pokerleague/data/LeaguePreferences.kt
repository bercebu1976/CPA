package com.example.pokerleague.data

import android.content.Context
import android.net.Uri

class LeaguePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("poker_league_prefs", Context.MODE_PRIVATE)

    var leagueLogoUri: String?
        get() = prefs.getString(KEY_LOGO_URI, null)
        set(value) {
            prefs.edit().putString(KEY_LOGO_URI, value).apply()
        }

    fun getLogoUri(): Uri? {
        return leagueLogoUri?.let { Uri.parse(it) }
    }

    companion object {
        private const val KEY_LOGO_URI = "league_logo_uri"
    }
}
