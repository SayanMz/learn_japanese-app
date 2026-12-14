package com.example.learn_japanese.util

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** Kotlin port of the original Flutter NumbersGenerator. */
object NumbersGenerator {
    fun getFormattedJapanese(n: Double): String {
        if (n == 0.0) return "0 (ぜろ)"
        val negative = n < 0
        val text = BigDecimal.valueOf(kotlin.math.abs(n)).toPlainString()
        val parts = text.split('.')
        val integer = parts[0].toLong()
        val fraction = parts.getOrNull(1).orEmpty()
        val formatter = DecimalFormat("#,###.${"#".repeat(fraction.length)}", DecimalFormatSymbols(Locale.US))
        val formatted = formatter.format(n)
        var hiragana = getHiragana(integer)
        if (fraction.isNotEmpty() && fraction.any { it != '0' }) {
            hiragana += " てん"
            val digits = listOf("ぜろ", "いち", "に", "さん", "よん", "ご", "ろく", "なな", "はち", "きゅう")
            fraction.forEach { hiragana += " ${digits[it - '0']}" }
        }
        if (negative) hiragana = "まいなす $hiragana"
        return "$formatted ($hiragana)"
    }

    fun getHiragana(n: Long): String {
        if (n == 0L) return ""
        val units = listOf("", "いち", "に", "さん", "よん", "ご", "ろく", "なな", "はち", "きゅう")
        fun base(block: Long): String {
            var value = block
            var result = ""
            if (value >= 1000) {
                val digit = (value / 1000).toInt()
                result += when (digit) { 1 -> "せん"; 3 -> "さんぜん"; 8 -> "はっせん"; else -> units[digit] + "せん" }
                value %= 1000
            }
            if (value >= 100) {
                val digit = (value / 100).toInt()
                result += when (digit) { 1 -> "ひゃく"; 3 -> "さんびゃく"; 6 -> "ろっぴゃく"; 8 -> "はっぴゃく"; else -> units[digit] + "ひゃく" }
                value %= 100
            }
            if (value >= 10) {
                val digit = (value / 10).toInt()
                result += if (digit == 1) "じゅう" else units[digit] + "じゅう"
                value %= 10
            }
            return result + units[value.toInt()]
        }
        var value = n
        var result = ""
        if (value >= 1_000_000_000_000L) { result += base(value / 1_000_000_000_000L) + "ちょう"; value %= 1_000_000_000_000L }
        if (value >= 100_000_000) { result += base(value / 100_000_000) + "おく"; value %= 100_000_000 }
        if (value >= 10_000) { result += base(value / 10_000) + "まん"; value %= 10_000 }
        result += base(value)
        return result.ifEmpty { "ぜろ" }
    }
}
