package com.sayan.learnjapanese.ui.screens

import android.content.SharedPreferences
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sayan.learnjapanese.R
import com.sayan.learnjapanese.data.alphabet
import com.sayan.learnjapanese.data.animals
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.ui.components.LearningGrid
import com.sayan.learnjapanese.ui.theme.LearnJapaneseTheme
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.util.TextToSpeechHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnJapaneseApp(ttsHelper: TextToSpeechHelper) {
    val context = LocalContext.current
    val repository = remember { LearningRepository(AppDatabase.get(context)) }
    val prefs = remember { context.getSharedPreferences("learn_japanese", 0) }
    var dark by remember { mutableStateOf(prefs.getBoolean("themeModeKey", true)) }
    var page by remember { mutableStateOf("home") }
    var stack by remember { mutableStateOf(emptyList<String>()) }

    val pagerState = rememberPagerState(pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

    fun go(p: String) { stack = stack + page; page = p }
    fun back() { if (stack.isNotEmpty()) { page = stack.last(); stack = stack.dropLast(1) } }

    LearnJapaneseTheme(darkTheme = dark, dynamicColor = false) {
        if (stack.isEmpty() && (page == "home" || page == "translate")) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Learn Japanese", fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = englishFont) },
                        actions = {
                            IconButton({
                                dark = !dark
                                prefs.edit().putBoolean("themeModeKey", dark).apply()
                            }) { Icon(if (dark) Icons.Default.DarkMode else Icons.Default.LightMode, "Toggle dark mode") }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = pagerState.currentPage == 0,
                            onClick = {
                                page = "home"
                                coroutineScope.launch { pagerState.animateScrollToPage(0, animationSpec = tween(400, easing = FastOutSlowInEasing)) }
                            },
                            icon = { Icon(Icons.Default.Home, null) },
                            label = { Text("Homepage", fontFamily = englishFont) }
                        )
                        NavigationBarItem(
                            selected = pagerState.currentPage == 1,
                            onClick = {
                                page = "translate"
                                coroutineScope.launch { pagerState.animateScrollToPage(1, animationSpec = tween(400, easing = FastOutSlowInEasing)) }
                            },
                            icon = { Icon(Icons.Default.Translate, null) },
                            label = { Text("Google Translate", fontFamily = englishFont) }
                        )
                    }
                }
            ) { pad ->
                Box(Modifier.padding(pad)) {
                    HorizontalPager(state = pagerState) { currentPage ->
                        if (currentPage == 0) HomeScreen(::go) else TranslatorScreen(ttsHelper, repository = repository)
                    }
                }
            }
        } else {
            Screen(page, ::go, ::back, ttsHelper, prefs, repository)
        }
    }
}

@Composable
private fun Screen(page: String, go: (String) -> Unit, back: () -> Unit, ttsHelper: TextToSpeechHelper, prefs: SharedPreferences, repository: LearningRepository) {
    when (page) {
        "hiragana" -> HiraganaScreen(go, back)
        "alphabets" -> LearningGrid("Learning Hiragana", alphabet, "learnedHiragana", back, { ttsHelper.speak(it, "ja-JP") }, prefs, true, null, repository)
        "numbers" -> NumbersScreen(back, { ttsHelper.speak(it, "ja-JP") }, prefs, repository)
        "words" -> WordsScreen(go, back)
        "animals" -> LearningGrid("Animal Names", animals, "learnedAnimals", back, { ttsHelper.speak(it, "ja-JP") }, prefs, false, {
            Icon(painterResource(R.drawable.ic_dog), null, modifier = Modifier.size(24.dp), tint = if (isSystemInDarkTheme()) Color.White else Color.Black)
        }, repository)
        "colors" -> ColorsScreen(back, { ttsHelper.speak(it, "ja-JP") }, prefs, repository)
    }
}
