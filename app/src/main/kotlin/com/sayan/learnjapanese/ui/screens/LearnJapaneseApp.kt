package com.sayan.learnjapanese.ui.screens

import android.content.SharedPreferences
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.sayan.learnjapanese.R
import com.sayan.learnjapanese.data.alphabet
import com.sayan.learnjapanese.data.animals
import com.sayan.learnjapanese.data.katakana
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.ui.components.LearningGrid
import com.sayan.learnjapanese.ui.theme.LearnJapaneseTheme
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.util.TextToSpeechHelper
import com.sayan.learnjapanese.ui.navigation.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnJapaneseApp(ttsHelper: TextToSpeechHelper, injectedRepository: LearningRepository? = null) {
    val context = LocalContext.current
    val repository = remember(injectedRepository, context) { injectedRepository ?: LearningRepository(AppDatabase.get(context)) }
    val prefs = remember { context.getSharedPreferences("learn_japanese", 0) }
    var dark by remember { mutableStateOf(prefs.getBoolean("themeModeKey", true)) }
    var neoTokyo by remember { mutableStateOf(prefs.getBoolean("neoTokyoThemeKey", false)) }
    var titleTaps by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val isHome = currentEntry?.destination?.hasRoute(HomeRoute::class) == true
    val isTranslator = currentEntry?.destination?.hasRoute(TranslatorRoute::class) == true
    // NavHost installs its graph after the first composition. Keep the shell
    // visible during that frame so the app never renders without its app bar.
    val isRoot = currentEntry == null || isHome || isTranslator

    LearnJapaneseTheme(darkTheme = dark, dynamicColor = false, neoTokyo = neoTokyo) {
        // Keep one scaffold around the NavHost so the bottom navigation remains
        // mounted while typed destinations are being resolved.
        Scaffold(
            topBar = {
                if (isRoot) {
                    TopAppBar(
                        title = {
                            Text(
                                "Learn Japanese",
                                modifier = Modifier.clickable {
                                    titleTaps++
                                    if (titleTaps == 5) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        neoTokyo = !neoTokyo
                                        prefs.edit().putBoolean("neoTokyoThemeKey", neoTokyo).apply()
                                        titleTaps = 0
                                        Toast.makeText(context, if (neoTokyo) "Neo-Tokyo mode on" else "Neo-Tokyo mode off", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = englishFont,
                            )
                        },
                        actions = {
                            IconButton({
                                dark = !dark
                                prefs.edit().putBoolean("themeModeKey", dark).apply()
                            }) { Icon(if (dark) Icons.Default.DarkMode else Icons.Default.LightMode, "Toggle dark mode") }
                        }
                    )
                }
            },
            bottomBar = {
                if (isRoot) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = isHome,
                            onClick = {
                                navController.navigate(HomeRoute) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Homepage", fontFamily = englishFont) }
                        )
                        NavigationBarItem(
                            selected = isTranslator,
                            onClick = {
                                navController.navigate(TranslatorRoute) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Default.Translate, contentDescription = "Translator") },
                            label = { Text("Google Translate", fontFamily = englishFont) }
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad)) { NavigationGraph(navController, ttsHelper, prefs, repository) }
        }
    }
}

@OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)
@Composable
private fun NavigationGraph(navController: androidx.navigation.NavHostController, ttsHelper: TextToSpeechHelper, prefs: SharedPreferences, repository: LearningRepository) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(280)) + fadeIn(tween(280))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(280)) + fadeOut(tween(220))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(280)) + fadeIn(tween(280))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(280)) + fadeOut(tween(220))
        },
    ) {
        composable<HomeRoute> { HomeScreen { navController.navigateRoute(it) } }
        composable<TranslatorRoute> { TranslatorScreen(ttsHelper, repository = repository) }
        composable<QuizRoute> { QuizScreen(ttsHelper, { navController.popBackStack() }, repository) }
        composable<TracingRoute> { TracingScreen(ttsHelper, { navController.popBackStack() }) }
        composable<HiraganaRoute> { HiraganaScreen({ navController.navigateRoute(it) }) { navController.popBackStack() } }
        composable<KatakanaRoute> { LearningGrid("Learning Katakana", katakana, "learnedKatakana", { navController.popBackStack() }, { ttsHelper.speak(it, "ja-JP") }, prefs, true, null, repository) }
        composable<AlphabetsRoute> { LearningGrid("Learning Hiragana", alphabet, "learnedHiragana", { navController.popBackStack() }, { ttsHelper.speak(it, "ja-JP") }, prefs, true, null, repository) }
        composable<NumbersRoute> { NumbersScreen({ navController.popBackStack() }, { ttsHelper.speak(it, "ja-JP") }, prefs, repository) }
        composable<WordsRoute> { WordsScreen({ navController.navigateRoute(it) }) { navController.popBackStack() } }
        composable<AnimalsRoute> { LearningGrid("Animal Names", animals, "learnedAnimals", { navController.popBackStack() }, { ttsHelper.speak(it, "ja-JP") }, prefs, false, {
            Icon(painterResource(R.drawable.ic_dog), null, modifier = Modifier.size(24.dp), tint = if (isSystemInDarkTheme()) Color.White else Color.Black)
        }, repository) }
        composable<ColorsRoute> { ColorsScreen({ navController.popBackStack() }, { ttsHelper.speak(it, "ja-JP") }, prefs, repository) }
    }
}

private fun androidx.navigation.NavHostController.navigateRoute(page: String) {
    when (page) {
        "hiragana" -> navigate(HiraganaRoute)
        "katakana" -> navigate(KatakanaRoute)
        "quiz" -> navigate(QuizRoute)
        "tracing" -> navigate(TracingRoute)
        "alphabets" -> navigate(AlphabetsRoute)
        "numbers" -> navigate(NumbersRoute)
        "words" -> navigate(WordsRoute)
        "animals" -> navigate(AnimalsRoute)
        "colors" -> navigate(ColorsRoute)
    }
}
