package com.jie.ondot.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.gangwon_bold
import ondot.composeapp.generated.resources.gangwon_light
import ondot.composeapp.generated.resources.misaeng
import ondot.composeapp.generated.resources.wanted_sans_bold
import ondot.composeapp.generated.resources.wanted_sans_medium
import ondot.composeapp.generated.resources.wanted_sans_regular
import ondot.composeapp.generated.resources.wanted_sans_semi_bold
import org.jetbrains.compose.resources.Font


@Composable
fun wantedSansFontFamily() = FontFamily(
    Font(resource = Res.font.wanted_sans_bold, weight = FontWeight.Bold),
    Font(resource = Res.font.wanted_sans_semi_bold, weight = FontWeight.SemiBold),
    Font(resource = Res.font.wanted_sans_medium, weight = FontWeight.Medium),
    Font(resource = Res.font.wanted_sans_regular, weight = FontWeight.Normal)
)

@Composable
fun misaengFontFamily() = FontFamily(
    Font(resource = Res.font.misaeng, weight = FontWeight.Bold),
)

@Composable
fun gangwonFontFamily() = FontFamily(
    Font(resource = Res.font.gangwon_bold, weight = FontWeight.Bold),
    Font(resource = Res.font.gangwon_light, weight = FontWeight.Normal),
)