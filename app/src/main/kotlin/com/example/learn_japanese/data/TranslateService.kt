package com.example.learn_japanese.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

suspend fun translate(text: String, endpoint: String = "https://translate.googleapis.com/translate_a/single") = withContext(Dispatchers.IO) {
    if (text.trim().isEmpty()) return@withContext "Please type only english words"
    try {
        val c = URL(endpoint + "?client=gtx&sl=en&tl=ja&dt=t&q=" + URLEncoder.encode(text, "UTF-8")).openConnection() as HttpURLConnection
        c.connectTimeout = 5_000
        c.readTimeout = 5_000
        c.inputStream.bufferedReader().use { parseTranslation(it.readText()) }
    } catch (e: Exception) {
        "Please check your internet connection"
    }
}

private fun parseTranslation(body: String): String {
    val value = Regex("""\[\s*\[\s*\[\s*\"((?:\\.|[^\"\\])*)""").find(body)?.groupValues?.get(1)
        ?: error("Malformed translation response")
    return value.replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\")
}
