package com.sayan.learnjapanese

import com.sayan.learnjapanese.widget.WordOfDayWidget
import com.sayan.learnjapanese.widget.WordOfDayWidgetReceiver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetProviderTest {
    @Test fun receiverUsesWordOfDayWidget() {
        val receiver = WordOfDayWidgetReceiver()
        assertTrue(receiver.glanceAppWidget is WordOfDayWidget)
        assertEquals("WordOfDayWidget", receiver.glanceAppWidget::class.simpleName)
    }
}
