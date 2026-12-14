package com.sayan.learnjapanese

import com.sayan.learnjapanese.data.translate
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TranslateServiceTest {
    @Test fun translatesValidResponse() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(200).addHeader("Content-Type", "application/json").setBody("[[[\"こんにちは\",\"hello\"]]]"))
            assertEquals("こんにちは", translate("hello", server.url("/").toString().removeSuffix("/")))
        }
    }

    @Test fun malformedJsonUsesNetworkFallback() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("not-json"))
            assertEquals("Please check your internet connection", translate("hello", server.url("/translate").toString().removeSuffix("/")))
        }
    }

    @Test fun emptyInputIsRejectedWithoutNetworkCall() = runTest {
        assertEquals("Please type only english words", translate("   "))
    }

    @Test fun serverFailureUsesFallback() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(500))
            assertEquals("Please check your internet connection", translate("hello", server.url("/translate").toString().removeSuffix("/")))
        }
    }

    @Test fun decodesEscapedJapaneseResponse() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("[[[\"\\u3053\\u3093\\u306b\\u3061\\u306f\",\"hello\"]]]"))
            assertEquals("こんにちは", translate("hello", server.url("/").toString().removeSuffix("/")))
        }
    }
}
