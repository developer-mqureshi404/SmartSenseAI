package com.example.smartsenseai.utils

import com.example.smartsenseai.BuildConfig

object Constants {

    // ── Google Gemini ──────────────────────────────────────────────────────
    // Key is stored in local.properties (never committed to Git)
    // local.properties:  GEMINI_API_KEY=AIza...
    val GEMINI_API_KEY: String get() = BuildConfig.GEMINI_API_KEY

    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"

    // ── Database ───────────────────────────────────────────────────────────
    const val DATABASE_NAME = "smartsense_db"
}
