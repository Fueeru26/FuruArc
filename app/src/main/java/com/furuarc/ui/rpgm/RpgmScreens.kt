package com.furuarc.ui.rpgm

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.furuarc.i18n.pl
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.MenuCard
import com.furuarc.ui.components.ScreenGap
import com.furuarc.ui.components.ScreenHeader
import com.furuarc.ui.components.ScreenPadding
import com.furuarc.ui.components.rememberScrollState
import com.furuarc.ui.game.EngineGrid
import com.furuarc.ui.game.EngineTile
import com.furuarc.ui.nav.RPGM_ENGINES
import com.furuarc.ui.nav.VnEngine
import com.furuarc.ui.theme.LocalStr

/** RPGM Tools menu: Engine List, Data Translation, Cheat Editor. */
@Composable
fun RpgmToolsScreen(onAssets: () -> Unit, onTranslate: () -> Unit, onCheat: () -> Unit, onBack: () -> Unit, onPlugins: () -> Unit = {}) {
    val s = LocalStr.current
    Column(
        Modifier.fillMaxSize().padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ScreenGap),
    ) {
        ScreenHeader(s.menuRpgmTitle, onBack)
        MenuCard(AppIcons.Image, s.rpgmAssetsTitle, s.rpgmAssetsSub, onAssets)
        MenuCard(AppIcons.Translate, s.rpgmTranslateTitle, s.rpgmTranslateSub, onTranslate)
        MenuCard(AppIcons.Edit, s.rpgmCheatTitle, s.rpgmCheatSub, onCheat)
        val plg = s.pl
        MenuCard(AppIcons.Build, plg.mgrTitle, plg.mgrSub, onPlugins)
    }
}

/** RPGM engine list (Daftar Engine): 3 columns, icon = first 2 letters of the RPGM name. */
@Composable
fun RpgmAssetsScreen(onEngine: (VnEngine) -> Unit, onBack: () -> Unit) {
    val s = LocalStr.current
    EngineGrid(s.rpgmAssetsTitle, RPGM_ENGINES.map { e -> EngineTile(e.badge, e.name, e.id) { onEngine(e) } }, onBack)
}

/** Menu with two rows (Export / Import). */
@Composable
fun TwoMenuScreen(
    title: String,
    aIcon: ImageVector, aTitle: String, aSub: String, onA: () -> Unit,
    bIcon: ImageVector, bTitle: String, bSub: String, onB: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(ScreenGap),
    ) {
        ScreenHeader(title, onBack)
        MenuCard(aIcon, aTitle, aSub, onA)
        MenuCard(bIcon, bTitle, bSub, onB)
    }
}

/** Menu list with any number of items (used by Cheat Editor: Export, Import, Value Editor). */
class MenuSpec(val icon: ImageVector, val title: String, val sub: String, val onClick: () -> Unit)

@Composable
fun MenuListScreen(title: String, items: List<MenuSpec>, onBack: () -> Unit, scroll: androidx.compose.foundation.ScrollState = rememberScrollState()) {
    // verticalScroll: long menu lists (e.g. File Check, 6 cards) are no longer cut off on small screens
    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp)) {
        ScreenHeader(title, onBack)
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ScreenGap),
    ) {
        items.forEach { m -> MenuCard(m.icon, m.title, m.sub, m.onClick) }
    }
    }
}

// ---------- Value Editor ----------
