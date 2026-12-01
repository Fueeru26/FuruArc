package com.furuarc.ui.textedit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.furuarc.i18n.textEditStr
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.rpgm.MenuListScreen
import com.furuarc.ui.rpgm.MenuSpec
import com.furuarc.ui.theme.LocalLang

/** Structured Text File: choose a format (JSON, CSV/TSV, INI/CFG, XML, Markdown), then open its editor. */
@Composable
fun StructuredHubScreen(onBack: () -> Unit) {
    val te = textEditStr(LocalLang.current)
    // a file handed over by "Open with" opens straight in the editor of its format
    var sel by remember { mutableStateOf(TextViewHandoff.structIndex()) }
    // a file handed over while this hub is already open: go to the editor of its format
    val handoffToken = TextViewHandoff.token
    LaunchedEffect(handoffToken) {
        val i = TextViewHandoff.structIndex()
        if (i != 0 && i != sel) sel = i
    }
    when (sel) {
        1 -> JsonEditScreen { sel = 0 }
        2 -> CsvEditScreen { sel = 0 }
        3 -> IniEditScreen { sel = 0 }
        4 -> PlainTextScreen({ sel = 0 }, title = "XML", exts = "xml, html, htm, svg, xaml, plist, resx, rss", forcedKind = "xml", xmlTools = true)
        5 -> PlainTextScreen({ sel = 0 }, title = "Markdown", exts = "md, markdown, txt", forcedKind = "md")
        else -> MenuListScreen(
            te.structTitle,
            listOf(
                MenuSpec(AppIcons.Description, "JSON", te.hubJsonSub) { sel = 1 },
                MenuSpec(AppIcons.Library, "CSV / TSV", te.hubCsvSub) { sel = 2 },
                MenuSpec(AppIcons.Tune, "INI / CFG", te.hubIniSub) { sel = 3 },
                MenuSpec(AppIcons.Language, "XML", te.hubXmlSub) { sel = 4 },
                MenuSpec(AppIcons.MenuBook, "Markdown", te.hubMdSub) { sel = 5 },
            ),
            onBack,
        )
    }
}

// ============================ CSV / TSV ============================
