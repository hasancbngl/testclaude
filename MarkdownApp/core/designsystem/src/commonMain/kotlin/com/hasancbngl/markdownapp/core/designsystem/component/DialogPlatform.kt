package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties

/** Full-screen, edge-to-edge dialog window without a platform scrim; [MarkyDialog] draws its own. */
internal expect fun markyDialogProperties(): DialogProperties

/** Turns off the platform's dim behind the dialog window, where there is one. */
@Composable
internal expect fun DisablePlatformDialogDim()
