package com.furuarc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.furuarc.ui.theme.BlossomHeader
import com.furuarc.ui.theme.HeaderState
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import com.furuarc.ui.theme.RowPanel

/** 64dp-tall title bar: 24dp back icon aligned with the content edge, 22sp title. */
@Composable
fun ScreenHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null, fixed: Boolean = false) {
    val p = LocalPalette.current
    val s = LocalStr.current
    // the header shrinks while the user scrolls down (see HeaderScrollConnection)
    val shrink by androidx.compose.animation.core.animateFloatAsState(if (HeaderState.collapsed && !fixed) 1f else 0f)
    Row(
        Modifier.fillMaxWidth().height((64f - 18f * shrink).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            // 48dp touch area, but only 24dp occupies the layout so the icon aligns with the content edge
            modifier = Modifier.layout { m, c ->
                val inset = 12.dp.roundToPx()
                val pl = m.measure(c)
                layout(pl.width - 2 * inset, pl.height) { pl.place(-inset, 0) }
            },
        ) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = s.back, tint = p.text)
        }
        Spacer(Modifier.width(16.dp))
        Text(title, fontSize = (22f - 4f * shrink).sp, fontWeight = FontWeight.SemiBold, color = p.text, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

/** Main tab title (no back button): accented, same height as [ScreenHeader]. */
@Composable
fun HomeHeader(title: String) {
    val p = LocalPalette.current
    if (com.furuarc.ui.theme.AppStyle.ui == com.furuarc.ui.theme.UiStyle.BLOSSOM) {
        BlossomHeader(title)
        return
    }
    Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.CenterStart) {
        val dark = p.background.luminance() < 0.5f
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (dark) Color.White else p.accent)
    }
}

/**
 * Group title for a page with several parts: accent text in the middle with a line on the left and right (the "Translation Area" label).
 * Used above each group of cards or settings.
 */
@Composable
fun GroupTitle(text: String, top: androidx.compose.ui.unit.Dp = 8.dp) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(top = top), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(2.dp).background(p.accent))
        Text(
            text, color = p.accent, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 14.dp),
        )
        Box(Modifier.weight(1f).height(2.dp).background(p.accent))
    }
}

/** A part of a lazy page on its own label background (one item); [title] = centered title with lines. */
fun androidx.compose.foundation.lazy.LazyListScope.panel(title: String?, content: @Composable ColumnScope.() -> Unit) {
    item { LabelSection(title, content = content) }
}

/** A list on a label background with 50 items per page; the page navigation shows only when there are more than [perPage] items. */
@Composable
fun <T> PagedPanel(title: String?, list: List<T>, perPage: Int = 50, resetKey: Any? = null, content: @Composable ColumnScope.(T) -> Unit) {
    var page by androidx.compose.runtime.remember(resetKey) { androidx.compose.runtime.mutableStateOf(0) }
    val n = maxOf(1, (list.size + perPage - 1) / perPage)
    val cur = page.coerceIn(0, n - 1)
    LabelSection(title) {
        if (list.size > perPage) PageNav(cur, n, { page = it })
        list.drop(cur * perPage).take(perPage).forEach { content(it) }
        if (list.size > perPage) PageNav(cur, n, { page = it })
    }
}

/** Section title (above a toggle/choice), equivalent to the Quality/Volume label style. */
@Composable
fun SectionLabel(text: String) {
    Text(text, color = LocalPalette.current.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

/** Text length (characters) from which a description is collapsed into "View details (?)". */
const val DETAIL_MIN_CHARS = 90

/**
 * "View details (?)" text (underlined, theme accent color, same size as the description).
 * Tap -> a window containing [text] without buttons; tap anywhere to close.
 */
@Composable
fun DetailLink(text: String, fontSize: androidx.compose.ui.unit.TextUnit = 13.sp, lineHeight: androidx.compose.ui.unit.TextUnit = 19.sp, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val id = com.furuarc.ui.theme.LocalLang.current == com.furuarc.settings.Lang.ID
    var open by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    Text(
        if (id) "Lihat detail (?)" else "See details (?)",
        color = p.accent, fontSize = fontSize, lineHeight = lineHeight,
        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
        modifier = modifier.clickable { open = true },
    )
    if (open) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { open = false }) {
            RowPanel(Modifier.fillMaxWidth().padding(12.dp).clickable { open = false }) {
                Text(text, color = p.text, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

/** Long description that gets collapsed: [DetailLink]. */
@Composable
fun DetailHint(text: String) = DetailLink(text, 13.sp, 19.sp)

/** Page navigation: ‹  Page x / y  ›. The center text can be tapped to open the "Go to page" dialog. [page] is 0-based. */
@Composable
fun PageNav(page: Int, pages: Int, onPage: (Int) -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    val p = LocalPalette.current
    val lang = com.furuarc.ui.theme.LocalLang.current
    var dlg by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    val word = when (lang) {
        com.furuarc.settings.Lang.ID -> "Halaman"
        com.furuarc.settings.Lang.JA -> "ページ"
        com.furuarc.settings.Lang.ZH -> "第"
        com.furuarc.settings.Lang.KO -> "페이지"
        else -> "Page"
    }
    val label = if (lang == com.furuarc.settings.Lang.ZH) "第 ${page + 1} / $pages 页" else "$word ${page + 1} / $pages"
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { SecondaryButton("‹", page > 0) { onPage(page - 1) } }
        Box(
            Modifier.weight(2f).clip(RoundedCornerShape(8.dp)).clickable { text = (page + 1).toString(); dlg = true }.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) { Text(label, color = p.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, textAlign = TextAlign.Center, maxLines = 1) }
        Box(Modifier.weight(1f)) { SecondaryButton("›", page < pages - 1) { onPage(page + 1) } }
    }
    if (dlg) {
        val title = when (lang) {
            com.furuarc.settings.Lang.ID -> "Pergi ke halaman"
            com.furuarc.settings.Lang.JA -> "ページへ移動"
            com.furuarc.settings.Lang.ZH -> "转到页面"
            com.furuarc.settings.Lang.KO -> "페이지로 이동"
            else -> "Go to page"
        }
        val go = when (lang) {
            com.furuarc.settings.Lang.ID -> "Pergi"
            com.furuarc.settings.Lang.JA -> "移動"
            com.furuarc.settings.Lang.ZH -> "转到"
            com.furuarc.settings.Lang.KO -> "이동"
            else -> "Go"
        }
        val cancel = when (lang) {
            com.furuarc.settings.Lang.ID -> "Batal"
            com.furuarc.settings.Lang.JA -> "キャンセル"
            com.furuarc.settings.Lang.ZH -> "取消"
            com.furuarc.settings.Lang.KO -> "취소"
            else -> "Cancel"
        }
        val target = text.toIntOrNull()
        val doGo = {
            val n = text.toIntOrNull()
            if (n != null) { onPage((n - 1).coerceIn(0, pages - 1)); dlg = false }
        }
        androidx.compose.ui.window.Dialog(onDismissRequest = { dlg = false }) {
            RowPanel(Modifier.padding(12.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.text)
                    AppTextField(text, { s -> text = s.filter { it.isDigit() }.take(6) }, "1 – $pages", number = true)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material.TextButton(onClick = { dlg = false }) { Text(cancel, color = p.text, fontSize = 14.sp) }
                        androidx.compose.material.TextButton(enabled = target != null, onClick = { doGo() }) {
                            Text(go, color = if (target != null) p.accent else p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
