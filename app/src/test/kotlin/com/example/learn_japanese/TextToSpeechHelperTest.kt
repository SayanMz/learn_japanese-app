package com.example.learn_japanese

import androidx.test.core.app.ApplicationProvider
import com.example.learn_japanese.util.TextToSpeechHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TextToSpeechHelperTest {
    @Test fun startsIdleAndIgnoresBlankSpeech() {
        val helper = TextToSpeechHelper(ApplicationProvider.getApplicationContext())
        assertFalse(helper.isSpeakingState.value)
        helper.speak("   ")
        assertFalse(helper.isSpeakingState.value)
        helper.shutdown()
    }

    @Test fun utteranceCallbacksUpdateSpeakingState() {
        val helper = TextToSpeechHelper(ApplicationProvider.getApplicationContext())
        helper.onUtteranceStartForTesting()
        assertTrue(helper.isSpeakingState.value)
        helper.onUtteranceDoneForTesting()
        assertFalse(helper.isSpeakingState.value)
        helper.onUtteranceStartForTesting()
        helper.onUtteranceErrorForTesting()
        assertFalse(helper.isSpeakingState.value)
        helper.shutdown()
    }
}
