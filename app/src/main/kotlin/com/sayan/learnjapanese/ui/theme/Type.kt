package com.sayan.learnjapanese.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.sayan.learnjapanese.R

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val englishFont = FontFamily(Font(googleFont = GoogleFont("Quicksand"), fontProvider = provider))
val japaneseFont = FontFamily(Font(googleFont = GoogleFont("M PLUS Rounded 1c"), fontProvider = provider))
