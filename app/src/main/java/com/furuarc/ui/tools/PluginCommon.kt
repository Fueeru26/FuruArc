package com.furuarc.ui.tools

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.furuarc.i18n.PluginStr
import com.furuarc.i18n.pl
import com.furuarc.ui.components.GroupTitle
import com.furuarc.ui.components.PageNav

internal const val PLUGIN_PAGE = 50

internal val OK_GREEN = Color(0xFF81C784)

internal val BAD_RED = Color(0xFFE57373)

internal val WARN_AMBER = Color(0xFFFFB74D)

@Composable
internal fun PluginPager(page: Int, pages: Int, label: String, onPage: (Int) -> Unit) {
    PageNav(page, pages, onPage)
}

/** Section title: accent text in the center with a line on the left and right (like Translation Area). */
@Composable
internal fun PluginSectionTitle(text: String) = GroupTitle(text)

internal fun levelColor(level: Int) = when (level) { 3 -> BAD_RED; 2 -> WARN_AMBER; else -> Color(0xFF90A4AE) }

internal fun levelLabel(pl: PluginStr, level: Int) = when (level) { 3 -> pl.lvlErr; 2 -> pl.lvlWarn; else -> pl.lvlInfo }
