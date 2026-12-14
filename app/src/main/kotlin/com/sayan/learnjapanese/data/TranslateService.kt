package com.sayan.learnjapanese.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class TranslateService(
    private val overrideTranslator: (suspend (String) -> String)? = null,
) {
    suspend fun translate(text: String, endpoint: String = DEFAULT_ENDPOINT): String {
        overrideTranslator?.let { return it(text) }
        return translateRequest(text, endpoint)
    }
}

suspend fun translate(text: String, endpoint: String = DEFAULT_ENDPOINT): String = translateRequest(text, endpoint)

private suspend fun translateRequest(text: String, endpoint: String) = withContext(Dispatchers.IO) {
    if (text.trim().isEmpty()) return@withContext "Please type only english words"
    var connection: HttpURLConnection? = null
    try {
        connection = URL(endpoint + "?client=gtx&sl=en&tl=ja&dt=t&q=" + URLEncoder.encode(text, "UTF-8")).openConnection() as HttpURLConnection
        connection.connectTimeout = 5_000
        connection.readTimeout = 5_000
        connection.requestMethod = "GET"
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "LearnJapanese/1.0 Android")
        if (connection.responseCode !in 200..299) return@withContext "Please check your internet connection"
        connection.inputStream.bufferedReader().use { parseTranslation(it.readText()) }
    } catch (e: Exception) {
        "Please check your internet connection"
    } finally {
        connection?.disconnect()
    }
}

private const val DEFAULT_ENDPOINT = "https://translate.googleapis.com/translate_a/single"

private fun parseTranslation(body: String): String {
    val value = Regex("""\[\s*\[\s*\[\s*\"((?:\\.|[^\"\\])*)""").find(body)?.groupValues?.get(1)
        ?: error("Malformed translation response")
    return value
        .replace("\\\"", "\"")
        .replace("\\n", "\n")
        .replace("\\r", "\r")
        .replace("\\t", "\t")
        .replace("\\\\", "\\")
        .replace(Regex("\\\\u([0-9a-fA-F]{4})")) { match -> match.groupValues[1].toInt(16).toChar().toString() }
}
