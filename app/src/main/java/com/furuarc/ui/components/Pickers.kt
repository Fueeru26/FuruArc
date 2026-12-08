package com.furuarc.ui.components

import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/** Folder picker (SAF tree). [onPicked] runs only when the user actually chose a folder. Start it with `launch(null)`. */
@Composable
fun rememberFolderPicker(onPicked: (Uri) -> Unit): ManagedActivityResultLauncher<Uri?, Uri?> =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> if (uri != null) onPicked(uri) }

/** Single file picker (SAF document). [onPicked] runs only when the user actually chose a file. Start it with launch() and an array of MIME types. */
@Composable
fun rememberFilePicker(onPicked: (Uri) -> Unit): ManagedActivityResultLauncher<Array<String>, Uri?> =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) onPicked(uri) }
