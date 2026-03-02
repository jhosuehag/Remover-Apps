package com.jhosue.removerapps.model

import android.graphics.Bitmap

data class AppItem(
    val label: String,
    val packageName: String,
    val icon: Bitmap?,
    val isSystem: Boolean,
    val hasLauncherIntent: Boolean,
    val size: Long,
    val date: Long,
    var isChecked: Boolean = false
)

enum class SortOption {
    NAME,
    SIZE,
    DATE
}

data class AppsFilter(
    val showUserApps: Boolean = true,
    val showSystemApps: Boolean = false,
    val showLauncherAppsOnly: Boolean = true,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.NAME,
    val sortAscending: Boolean = true,
    val showUninstallWarning: Boolean = true
)
