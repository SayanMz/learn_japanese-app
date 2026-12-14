package com.sayan.learnjapanese

import com.sayan.learnjapanese.data.*
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VocabularyAndEntryTest {
    @Test fun allVocabularyCollectionsAreValidAndUnique() {
        listOf(alphabet, katakana, numbers, animals, colors).forEach { entries ->
            assertFalse(entries.isEmpty())
            assertTrue(entries.all { it.en.isNotBlank() && it.jp.isNotBlank() && it.romaji.isNotBlank() })
            assertTrue(entries.map { it.en }.distinct().size == entries.size)
            assertTrue(entries.map { it.jp }.distinct().size == entries.size)
        }
    }

    @Test fun katakanaContainsThe46BasicCharacters() {
        assertEquals(46, katakana.size)
        assertEquals(setOf("ア", "イ", "ウ", "エ", "オ"), katakana.take(5).map { it.jp }.toSet())
        assertTrue(katakana.map { it.jp }.distinct().size == 46)
    }

    @Test fun hiraganaHasExpectedGroupsAndSize() {
        assertTrue(alphabet.size >= 46)
        assertTrue(alphabet.any { it.group == "Vowels" })
        assertTrue(alphabet.any { it.group == "W-Group" })
    }
}
