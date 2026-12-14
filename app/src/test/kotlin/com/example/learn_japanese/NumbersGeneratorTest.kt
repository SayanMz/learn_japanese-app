package com.example.learn_japanese

import org.junit.Assert.assertEquals
import org.junit.Test
import com.example.learn_japanese.util.NumbersGenerator

class NumbersGeneratorTest {
    @Test fun zero() = assertEquals("0 (ぜろ)", NumbersGenerator.getFormattedJapanese(0.0))
    @Test fun hundredsUseSoundChanges() = assertEquals("300 (さんびゃく)", NumbersGenerator.getFormattedJapanese(300.0))
    @Test fun largeUnits() = assertEquals("123,456 (じゅうにまんさんぜんよんひゃくごじゅうろく)", NumbersGenerator.getFormattedJapanese(123456.0))
    @Test fun negativeDecimal() = assertEquals("-12.5 (まいなす じゅうに てん ご)", NumbersGenerator.getFormattedJapanese(-12.5))
    @Test fun trillion() = assertEquals("1,000,000,000,000. (いちちょう)", NumbersGenerator.getFormattedJapanese(1_000_000_000_000.0))
    @Test fun soundChanges() {
        assertEquals("300 (さんびゃく)", NumbersGenerator.getFormattedJapanese(300.0))
        assertEquals("600 (ろっぴゃく)", NumbersGenerator.getFormattedJapanese(600.0))
        assertEquals("800 (はっぴゃく)", NumbersGenerator.getFormattedJapanese(800.0))
        assertEquals("3,000 (さんぜん)", NumbersGenerator.getFormattedJapanese(3000.0))
        assertEquals("8,000 (はっせん)", NumbersGenerator.getFormattedJapanese(8000.0))
    }

    @Test fun okuAndManUnits() {
        assertEquals("100,000,000. (いちおく)", NumbersGenerator.getFormattedJapanese(100_000_000.0))
        assertEquals("10,000 (いちまん)", NumbersGenerator.getFormattedJapanese(10_000.0))
    }
}
