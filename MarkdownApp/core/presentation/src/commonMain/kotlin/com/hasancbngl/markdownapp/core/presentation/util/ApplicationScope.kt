package com.hasancbngl.markdownapp.core.presentation.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * A scope that outlives screens, for work that must finish after a screen is gone, such as
 * saving a note's last edit when its ViewModel is cleared.
 */
class ApplicationScope : CoroutineScope by CoroutineScope(SupervisorJob() + Dispatchers.Default)
