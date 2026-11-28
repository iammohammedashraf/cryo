// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.h3yk0.cryo.data.ThemeMode

/* Paleta própria "gelo" usada quando as cores do papel de parede (Material You) estão desligadas
 * ou o aparelho é anterior ao Android 12. */
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B6B87), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3EAF2), onPrimaryContainer = Color(0xFF04303D),
    secondary = Color(0xFF5C636D), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE4E7EB), onSecondaryContainer = Color(0xFF101215),
    tertiary = Color(0xFF6B5A9E), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE6E0F5), onTertiaryContainer = Color(0xFF1E1538),
    error = Color(0xFFB8453C), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF8E3E0), onErrorContainer = Color(0xFF5A1D18),
    background = Color(0xFFF6F7F9), onBackground = Color(0xFF0F1215),
    surface = Color(0xFFF6F7F9), onSurface = Color(0xFF0F1215),
    surfaceVariant = Color(0xFFEEF0F3), onSurfaceVariant = Color(0xFF545D67),
    outline = Color(0xFF6A727C), outlineVariant = Color(0xFFE4E7EB),
    inverseSurface = Color(0xFF16181B), inverseOnSurface = Color(0xFFF3F4F6), inversePrimary = Color(0xFF79C7E3),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF1F3F5),
    surfaceContainer = Color(0xFFF6F7F9), surfaceContainerHigh = Color(0xFFEEF0F3),
    surfaceContainerHighest = Color(0xFFE4E7EB),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF72BDD8), onPrimary = Color(0xFF00252F),
    primaryContainer = Color(0xFF1B3A46), onPrimaryContainer = Color(0xFFCDEBF6),
    secondary = Color(0xFF9BA1AA), onSecondary = Color(0xFF101215),
    secondaryContainer = Color(0xFF1E2024), onSecondaryContainer = Color(0xFFF3F4F6),
    tertiary = Color(0xFFB58AE6), onTertiary = Color(0xFF26104A),
    tertiaryContainer = Color(0xFF2B2140), onTertiaryContainer = Color(0xFFE6DAF8),
    error = Color(0xFFDD8A80), onError = Color(0xFF3A0905),
    errorContainer = Color(0xFF3A1F1C), onErrorContainer = Color(0xFFFFDAD5),
    background = Color(0xFF000000), onBackground = Color(0xFFF2F3F5),
    surface = Color(0xFF000000), onSurface = Color(0xFFF2F3F5),
    surfaceVariant = Color(0xFF16181B), onSurfaceVariant = Color(0xFFA4AAB2),
    outline = Color(0xFF858C96), outlineVariant = Color(0xFF24272C),
    inverseSurface = Color(0xFFF3F4F6), inverseOnSurface = Color(0xFF16181B), inversePrimary = Color(0xFF0B6B87),
    surfaceContainerLowest = Color(0xFF000000), surfaceContainerLow = Color(0xFF0A0B0D),
    surfaceContainer = Color(0xFF131518), surfaceContainerHigh = Color(0xFF1B1E22),
    surfaceContainerHighest = Color(0xFF24272C),
)

/** Cores de significado fixo (entrada = verde, saída = vermelho, atenção = âmbar), sempre com bom contraste. */
@Immutable
data class CryoColors(
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    /** DS-ICO-05: o dourado da marca (o C do ícone). Só para a marca e celebrações, nunca para entrada/saída de dinheiro. */
    val gold: Color,
    val goldDeep: Color,
    val isDark: Boolean,
)

/**
 * DS-PROF (1.5): as cores da profundidade, calculadas a partir do esquema de cores do momento (paleta "gelo" ou Material You).
 * [grouped] é o fundo das telas; [card], o dos cartões que ficam por cima; as sombras são largas e claras.
 */
@Immutable
data class CryoDepth(
    val grouped: Color,
    val card: Color,
    val cardFaded: Color,
    val shadow: Color,
    val shadowContact: Color,
    val highlight: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val headerGlow: Color,
    val headerShadow: Color,
)

private val LightExt = CryoColors(
    income = Color(0xFF1F7A4F), incomeContainer = Color(0xFFDDF1E5), onIncomeContainer = Color(0xFF0C3D24),
    expense = Color(0xFFB8453C), expenseContainer = Color(0xFFF8E3E0), onExpenseContainer = Color(0xFF5A1D18),
    warning = Color(0xFF8A5100), warningContainer = Color(0xFFFFDCBE), onWarningContainer = Color(0xFF2C1600),
    gold = Color(0xFFF0A81E), goldDeep = Color(0xFFB9780A),
    isDark = false,
)

private val DarkExt = CryoColors(
    income = Color(0xFF6DBB92), incomeContainer = Color(0xFF17352A), onIncomeContainer = Color(0xFFCBEFDC),
    expense = Color(0xFFDD8A80), expenseContainer = Color(0xFF3A1F1C), onExpenseContainer = Color(0xFFFFDAD5),
    warning = Color(0xFFFFB870), warningContainer = Color(0xFF693C00), onWarningContainer = Color(0xFFFFDCBE),
    gold = Color(0xFFFFC94D), goldDeep = Color(0xFFB9780A),
    isDark = true,
)

/**
 * RF-WID-06 (1.7): as cores do Cryo para quem desenha fora do Compose do app (o widget, com o Glance). As mesmas do app, no
 * claro e no escuro.
 */
object CryoPalette {
    val light: androidx.compose.material3.ColorScheme get() = LightColors
    val dark: androidx.compose.material3.ColorScheme get() = DarkColors
    val lightExt: CryoColors get() = LightExt
    val darkExt: CryoColors get() = DarkExt
}

val LocalCryoColors = staticCompositionLocalOf { LightExt }

/**
 * DS-TOM-01 (reforma visual da 1.6, LA10-1): um tom de prioridade. [container] é o fundo pastel do bloco; [onContainer], o texto
 * (contraste de 4,5:1 ou mais sobre o fundo); [accent], o ícone e o número em destaque.
 */
@Immutable
data class CryoTone(val container: Color, val onContainer: Color, val accent: Color)

/**
 * DS-TOM-01: os quatro tons brandos, por prioridade. São de significado (como o verde e o vermelho): não mudam com o papel de
 * parede. DS-TOM-02: só nos blocos que pedem prioridade, no máximo um ou dois por tela.
 */
@Immutable
data class CryoTones(val alert: CryoTone, val attention: CryoTone, val good: CryoTone, val info: CryoTone)

private val LightTones = CryoTones(
    alert = CryoTone(container = Color(0xFFFBE7E6), onContainer = Color(0xFF561716), accent = Color(0xFFBF3A35)),
    attention = CryoTone(container = Color(0xFFFFF0DC), onContainer = Color(0xFF4A2A00), accent = Color(0xFFA86200)),
    good = CryoTone(container = Color(0xFFE2F3E5), onContainer = Color(0xFF123B1C), accent = Color(0xFF2B7A3B)),
    info = CryoTone(container = Color(0xFFE2F0F7), onContainer = Color(0xFF0D3747), accent = Color(0xFF1C7595)),
)

private val DarkTones = CryoTones(
    alert = CryoTone(container = Color(0xFF3B2324), onContainer = Color(0xFFFFDAD7), accent = Color(0xFFFF8C86)),
    attention = CryoTone(container = Color(0xFF3A2D1B), onContainer = Color(0xFFFFE1BF), accent = Color(0xFFFFB866)),
    good = CryoTone(container = Color(0xFF1D3323), onContainer = Color(0xFFCAEFD1), accent = Color(0xFF88D898)),
    info = CryoTone(container = Color(0xFF1A2F39), onContainer = Color(0xFFCFEAF6), accent = Color(0xFF7DCDE9)),
)

val LocalCryoTones = staticCompositionLocalOf { LightTones }

/**
 * DS-COR-06 (1.7, RF-ANA-02): a paleta de temperatura do calendário de calor, do frio ao quente. [levels] são os níveis 1 a 5
 * (azul-claro, azul, amarelo, laranja, vermelho; o nível 0, sem gasto, fica no tom do cartão) e [on] é a cor do número do
 * dia em cada um, com contraste de 4,5:1 ou mais. Não muda com o papel de parede: é significado, como os tons (DS-TOM-01).
 */
@Immutable
data class CryoHeat(val levels: List<Color>, val on: List<Color>)

private val LightHeat = CryoHeat(
    levels = listOf(Color(0xFFD6ECFA), Color(0xFF7DBBEA), Color(0xFFF7D774), Color(0xFFF4A259), Color(0xFFC8372D)),
    on = listOf(Color(0xFF0B3550), Color(0xFF062A44), Color(0xFF3D2E00), Color(0xFF3B1D00), Color(0xFFFFFFFF)),
)

private val DarkHeat = CryoHeat(
    levels = listOf(Color(0xFF1F3B52), Color(0xFF2F6FA3), Color(0xFFC9A43A), Color(0xFFD2793A), Color(0xFFC63E35)),
    on = listOf(Color(0xFFCFE8FA), Color(0xFFFFFFFF), Color(0xFF1F1600), Color(0xFF1F0E00), Color(0xFFFFFFFF)),
)

val LocalCryoHeat = staticCompositionLocalOf { LightHeat }

/** O degradê do ícone (DS-ICO-02), usado no cabeçalho do Início quando as cores do papel de parede estão desligadas. */
private val IconStart = Color(0xFF0A4F66)
private val IconEnd = Color(0xFF168FAD)

private fun depthFor(scheme: ColorScheme, dark: Boolean, dynamic: Boolean): CryoDepth {
    // Com Material You, o cabeçalho segue a cor principal do papel de parede (mais escura em cima, como a luz do ícone).
    val start = if (dynamic) lerp(scheme.primary, Color.Black, if (dark) 0.62f else 0.38f) else if (dark) lerp(IconStart, Color.Black, 0.35f) else IconStart
    val end = if (dynamic) lerp(scheme.primary, Color.Black, if (dark) 0.40f else 0.08f) else if (dark) lerp(IconEnd, Color.Black, 0.40f) else IconEnd
    return if (dark) CryoDepth(
        grouped = scheme.surfaceContainerLowest, card = scheme.surfaceContainer, cardFaded = scheme.surfaceContainerLow,
        shadow = Color(0x00000000), shadowContact = Color(0x00000000), highlight = Color(0x00FFFFFF),
        headerStart = if (dynamic) start else Color(0xFF16181B), headerEnd = if (dynamic) end else Color(0xFF0D0E10), headerGlow = Color(0x0079C7E3), headerShadow = Color(0x00000000),
    ) else CryoDepth(
        grouped = scheme.surfaceContainer, card = scheme.surfaceContainerLowest, cardFaded = scheme.surfaceContainerLow,
        shadow = Color(0x00000000), shadowContact = Color(0x00000000), highlight = Color(0x00FFFFFF),
        headerStart = if (dynamic) start else Color(0xFF0B6B87), headerEnd = if (dynamic) end else Color(0xFF0B6B87), headerGlow = Color(0x003CC6E3), headerShadow = Color(0x00000000),
    )
}

val LocalCryoDepth = staticCompositionLocalOf { depthFor(LightColors, dark = false, dynamic = false) }

object CryoTheme {
    val colors: CryoColors
        @Composable get() = LocalCryoColors.current

    /** DS-PROF: cores da profundidade (fundo agrupado, cartões, sombras, cabeçalho). */
    val depth: CryoDepth
        @Composable get() = LocalCryoDepth.current

    /** DS-TOM: os tons pastel por prioridade (alerta, atenção, bom, informação). */
    val tones: CryoTones
        @Composable get() = LocalCryoTones.current

    /** DS-COR-06: a paleta de temperatura do calendário de calor. */
    val heat: CryoHeat
        @Composable get() = LocalCryoHeat.current
}

/** 4.0.0: a fonte Inter vem de três arquivos de texto base64 em assets/fonts, decodificados uma vez para o cache do app. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun loadInter(ctx: android.content.Context): FontFamily = runCatching {
    fun f(name: String, w: FontWeight): Font {
        val out = java.io.File(ctx.cacheDir, "$name.ttf")
        if (!out.exists() || out.length() == 0L) {
            val b = ctx.assets.open("fonts/$name.b64").use { it.readBytes() }
            out.writeBytes(android.util.Base64.decode(b, android.util.Base64.DEFAULT))
        }
        return Font(out, w)
    }
    FontFamily(
        f("inter_regular", FontWeight.Normal), f("inter_medium", FontWeight.Medium),
        f("inter_semibold", FontWeight.SemiBold), f("inter_semibold", FontWeight.Bold),
    )
}.getOrDefault(FontFamily.Default)

private fun cryoTypography(ff: FontFamily): Typography = Typography().let { t ->
    fun TextStyle.s(w: FontWeight? = null, ls: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified) =
        copy(fontFamily = ff, fontWeight = w ?: fontWeight, fontFeatureSettings = "tnum", letterSpacing = if (ls == androidx.compose.ui.unit.TextUnit.Unspecified) letterSpacing else ls)
    t.copy(
        displayLarge = t.displayLarge.s(FontWeight.SemiBold), displayMedium = t.displayMedium.s(FontWeight.SemiBold),
        displaySmall = t.displaySmall.s(FontWeight.SemiBold, (-0.5).sp),
        headlineLarge = t.headlineLarge.s(FontWeight.SemiBold), headlineMedium = t.headlineMedium.s(FontWeight.SemiBold),
        headlineSmall = t.headlineSmall.s(FontWeight.SemiBold),
        titleLarge = t.titleLarge.s(FontWeight.SemiBold), titleMedium = t.titleMedium.s(FontWeight.Medium),
        titleSmall = t.titleSmall.s(FontWeight.Medium),
        bodyLarge = t.bodyLarge.s(), bodyMedium = t.bodyMedium.s(), bodySmall = t.bodySmall.s(),
        labelLarge = t.labelLarge.s(FontWeight.Medium), labelMedium = t.labelMedium.s(FontWeight.Medium),
        labelSmall = t.labelSmall.s(FontWeight.Medium),
    )
}

private val CryoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun isDarkTheme(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun CryoTheme(mode: ThemeMode = ThemeMode.SYSTEM, dynamicColor: Boolean = true, content: @Composable () -> Unit) {
    val dark = isDarkTheme(mode)
    val ctx = LocalContext.current
    val typography = androidx.compose.runtime.remember { cryoTypography(loadInter(ctx.applicationContext)) }
    val scheme: ColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> DarkColors
        else -> LightColors
    }
    val dynamic = dynamicColor && Build.VERSION.SDK_INT >= 31
    val depth = depthFor(scheme, dark, dynamic)
    // DS-PROF-02: o fundo das telas (e das barras de cima) é o "agrupado"; os cartões ficam por cima, mais claros.
    val grouped = io.github.h3yk0.cryo.ui.screens.blackened(scheme.copy(background = depth.grouped, surface = depth.grouped), dark)
    CompositionLocalProvider(
        LocalCryoColors provides if (dark) DarkExt else LightExt,
        LocalCryoDepth provides depth,
        LocalCryoTones provides if (dark) DarkTones else LightTones,
        LocalCryoHeat provides if (dark) DarkHeat else LightHeat,
    ) {
        MaterialTheme(colorScheme = grouped, typography = typography, shapes = CryoShapes, content = content)
    }
}
