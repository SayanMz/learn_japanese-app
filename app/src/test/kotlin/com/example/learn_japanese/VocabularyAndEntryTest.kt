package com.example.learn_japanese

import com.example.learn_japanese.data.*
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VocabularyAndEntryTest {
    @Test fun allVocabularyCollectionsAreValidAndUnique() {
        listOf(alphabet, numbers, animals, colors).forEach { entries ->
            assertFalse(entries.isEmpty())
            assertTrue(entries.all { it.en.isNotBlank() && it.jp.isNotBlank() && it.romaji.isNotBlank() })
            assertTrue(entries.map { it.en }.distinct().size == entries.size)
            assertTrue(entries.map { it.jp }.distinct().size == entries.size)
        }
    }

    @Test fun hiraganaHasExpectedGroupsAndSize() {
        assertTrue(alphabet.size >= 46)
        assertTrue(alphabet.any { it.group == "Vowels" })
        assertTrue(alphabet.any { it.group == "W-Group" })
    }
}
