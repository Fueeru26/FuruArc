package com.furuarc.ui.rpgm

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.sp
import com.furuarc.app.MainViewModel
import com.furuarc.core.common.formatBytes
import com.furuarc.core.rpgm.RpgmSave
import com.furuarc.i18n.r
import com.furuarc.i18n.x
import com.furuarc.ui.components.AppIcons
import com.furuarc.ui.components.AppTextField
import com.furuarc.ui.components.DetailLink
import com.furuarc.ui.components.InfoCard
import com.furuarc.ui.components.PickerCard
import com.furuarc.ui.components.SecondaryButton
import com.furuarc.ui.components.SectionCard
import com.furuarc.ui.components.SegmentedChips
import com.furuarc.ui.components.Text
import com.furuarc.ui.components.optionsTitle
import com.furuarc.ui.nav.VnEngine
import com.furuarc.ui.theme.LabelSection
import com.furuarc.ui.theme.LocalPalette
import com.furuarc.ui.theme.LocalStr
import java.security.SecureRandom
import kotlinx.coroutines.launch

@Composable
fun AssetJobScreen(vm: MainViewModel, engine: VnEngine, encrypt: Boolean, onBack: () -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    var keyText by remember { mutableStateOf("") }
    var recIdx by remember { mutableStateOf(0) } // 0 = this folder only, 1 = include subfolders
    val recLabels = com.furuarc.i18n.fileToolsStr(com.furuarc.ui.theme.LocalLang.current).renRecursive
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.rpgmInputFolder(uri, recIdx == 1)
    }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setOutputTree(uri)
    }
    val pickSys = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.rpgmSystemJson(uri)
    }
    val pickFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) vm.rpgmInputFiles(uris)
    }
    var srcMode by remember { mutableStateOf(0) } // 0 = File, 1 = Folder
    // an uploaded System.json fills the key field automatically
    val cur by vm.state.collectAsState()
    LaunchedEffect(cur.rpgm.sysKeyHex) {
        val k = cur.rpgm.sysKeyHex
        if (k != null) keyText = k
    }
    JobScreen(
        vm, if (encrypt) s.assetEncryptTitle else s.assetDecryptTitle, engine.name, onBack,
    ) { st, onCancel ->
        val r = st.rpgm
        item {
            SegmentedChips(listOf(s.assetSrcFile, s.assetSrcFolder), srcMode) { i -> if (!st.running) srcMode = i }
        }
        item {
            if (srcMode == 0) {
                PickerCard(
                    icon = AppIcons.File,
                    label = s.assetFile,
                    value = r.inName,
                    trailingIcon = AppIcons.FolderPlus,
                    onClick = { if (!st.running) pickFiles.launch(arrayOf("*/*")) },
                )
            } else {
                PickerCard(
                    icon = AppIcons.Folder,
                    label = s.assetFolder,
                    value = r.inName,
                    trailingIcon = AppIcons.FolderPlus,
                    onClick = { if (!st.running) pickFolder.launch(null) },
                )
            }
        }
        if (srcMode == 1) {
            item {
                SegmentedChips(recLabels, recIdx, 14.sp) { i ->
                    if (!st.running && i != recIdx) {
                        recIdx = i
                        vm.rpgmRescanFolder(i == 1)
                    }
                }
            }
        }
        item {
            PickerCard(
                icon = AppIcons.File,
                label = s.sysFileLabel,
                value = r.sysName,
                trailingIcon = AppIcons.Folder,
                onClick = { if (!st.running) pickSys.launch(arrayOf("*/*")) },
            )
        }
        item { Text(s.r.sysHint, color = p.muted, fontSize = 13.sp) }
        val sysErr = r.sysError
        if (sysErr != null) item { ErrorCard(sysErr) }
        if (r.inName != null) {
            item {
                Text(
                    if (r.scanning) s.packScanning else s.rpgmFound(r.found, formatBytes(r.foundBytes)),
                    color = p.muted, fontSize = 13.sp,
                )
            }
            if (!r.scanning && r.found > 0) {
                item { Text(s.r.breakdown(r.imgCount, r.audCount, r.otherCount), color = p.muted, fontSize = 13.sp) }
                item { Text(s.keyInfo(r.keySource, r.keyHex), color = p.muted, fontSize = 13.sp) }
            }
        }
        item {
            LabelSection(optionsTitle(com.furuarc.ui.theme.LocalLang.current)) {
                AppTextField(
                    value = keyText,
                    onValueChange = { keyText = it.filter { ch -> ch.isLetterOrDigit() }.take(32).lowercase() },
                    label = s.keyManualLabel,
                    mono = true,
                )
                if (encrypt) {
                    SecondaryButton(s.btnRandomKey) {
                        val b = ByteArray(16)
                        SecureRandom().nextBytes(b)
                        keyText = b.joinToString("") { x -> String.format("%02x", x.toInt() and 0xFF) }
                    }
                    DetailLink(s.assetEncryptNote, 13.sp, 18.sp)
                }
                if (!r.scanning && r.imgCount > 0) {
                    SecondaryButton(if (r.previewBytes != null) s.r.previewNext else s.r.previewBtn) {
                        if (!st.running) vm.previewAsset(keyText, r.previewBytes != null)
                    }
                    val pe = r.previewError
                    if (pe != null) Text(pe, color = p.muted, fontSize = 13.sp)
                    val pb = r.previewBytes
                    if (pb != null) PreviewCard(r.previewName, pb)
                }
            }
        }
        val err = r.error
        if (err != null) item { ErrorCard(err) }
        item {
            PickerCard(
                icon = AppIcons.FolderUpload,
                label = s.outputDir,
                value = st.outName,
                trailingIcon = AppIcons.FolderPlus,
                onClick = { if (!st.running) pickOut.launch(null) },
            )
        }
        runButton(st, if (encrypt) s.btnEncrypt else s.btnDecrypt, vm.canRunAssets(), onCancel) {
            vm.runAssets(encrypt, keyText)
        }
    }
}

// ---------- Data Translation ----------

@Composable
fun SaveScreen(vm: MainViewModel, import: Boolean, onBack: () -> Unit) {
    val s = LocalStr.current
    val p = LocalPalette.current
    // save format created on import: 0 = MV, 1 = MZ (automatic from the JSON file name if recognized)
    var target by remember { mutableStateOf(if (vm.pref("save_target", "mv") == "mz") 1 else 0) }
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.rpgmInputFile(uri)
    }
    val pickOut = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) vm.setOutputTree(uri)
    }
    var backup by remember { mutableStateOf(false) }
    val detected by vm.state.collectAsState()
    LaunchedEffect(detected.rpgm.saveKind) {
        if (import && detected.rpgm.saveKind > 0) target = detected.rpgm.saveKind - 1
    }
    JobScreen(vm, if (import) s.saveImportTitle else s.saveExportTitle, null, onBack) { st, onCancel ->
        val r = st.rpgm
        item {
            PickerCard(
                icon = AppIcons.File,
                label = if (import) s.jsonFile else s.saveFile,
                value = r.fileName,
                trailingIcon = AppIcons.Folder,
                onClick = { if (!st.running) pickFile.launch(arrayOf("*/*")) },
            )
        }
        if (!import && r.saveKind > 0 && r.error == null) {
            item { InfoCard(listOf(Pair(s.infoFormat, s.saveKindName(r.saveKind)))) }
        }
        if (import) {
            item {
                SectionCard(s.saveTargetLabel) {
                    SegmentedChips(listOf("RPGM MV", "RPGM MZ"), target) { i ->
                        if (!st.running) {
                            target = i
                            vm.setPref("save_target", if (i == 1) "mz" else "mv")
                        }
                    }
                }
            }
            item { Text(s.saveBackupNote, color = p.muted, fontSize = 13.sp) }
        } else {
            item { Text(s.saveExportNote, color = p.muted, fontSize = 13.sp) }
        }
        val err = r.error
        if (err != null) item { ErrorCard(err) }
        val warn = r.warn
        if (import && warn != null && err == null) item { WarnCard(warn) }
        item {
            PickerCard(
                icon = AppIcons.FolderUpload,
                label = s.outputDir,
                value = st.outName,
                trailingIcon = AppIcons.FolderPlus,
                onClick = { if (!st.running) pickOut.launch(null) },
            )
        }
        if (import) item { BackupCheck(backup, !st.running) { v -> backup = v } }
        runButton(st, if (import) s.btnSaveImport else s.btnSaveExport, vm.canRunSave(), onCancel) {
            if (import) vm.saveImport(if (target == 1) RpgmSave.MZ else RpgmSave.MV, backup) else vm.saveExport()
        }
    }
}
