package com.sayan.learnjapanese.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

suspend fun translate(text: String, endpoint: String = "https://translate.googleapis.com/translate_a/single") = withContext(Dispatchers.IO) {
    if (text.trim().isEmpty()) return@withContext "Please type only english words"
    var connection: HttpURLConnection? = null
    try {
        connection = URL(endpoint + "?client=gtx&sl=en&tl=ja&dt=t&q=" + URLEncoder.encode(text, "UTF-8")).openConnection() as HttpURLConnection
        connection.connectTimeout = 5_000
        connection.readTimeout = 5_000
        connection.requestMethod = "GET"
        if (connection.responseCode !in 200..299) return@withContext "Please check your internet connection"
        connection.inputStream.bufferedReader().use { parseTranslation(it.readText()) }
    } catch (e: Exception) {
        "Please check your internet connection"
    } finally {
        connection?.disconnect()
    }
}

private fun parseTranslation(body: String): String {
    val value = Regex("""\[\s*\[\s*\[\s*\"((?:\\.|[^\"\\])*)""").find(body)?.groupValues?.get(1)
        ?: error("Malformed translation response")
    return value.replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\")
}
