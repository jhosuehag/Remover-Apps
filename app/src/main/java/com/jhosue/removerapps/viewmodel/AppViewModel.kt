package com.jhosue.removerapps.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jhosue.removerapps.model.AppItem
import com.jhosue.removerapps.model.AppsFilter
import com.jhosue.removerapps.model.SortOption
import com.jhosue.removerapps.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppsUiState(
    val allApps: List<AppItem> = emptyList(),
    val displayedApps: List<AppItem> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val filter: AppsFilter = AppsFilter()
)

@HiltViewModel
class AppViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _allApps = MutableStateFlow<List<AppItem>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _isRefreshing = MutableStateFlow(false)
    
    private val _filter = MutableStateFlow(AppsFilter())

    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()
    val filter: StateFlow<AppsFilter> = _filter.asStateFlow()
    val allApps: StateFlow<List<AppItem>> = _allApps.asStateFlow()

    val displayedApps: StateFlow<List<AppItem>> = combine(
        _allApps,
        _filter
    ) { apps, currentFilter ->
        applyFilterAndSort(apps, currentFilter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val apps = repository.getInstalledApps()
                _allApps.value = apps
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshApps(showIndicator: Boolean = true) {
        viewModelScope.launch {
            if (showIndicator) {
                _isRefreshing.value = true
            }
            try {
                val apps = repository.getInstalledApps()
                _allApps.value = apps
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun updateFilter(update: AppsFilter.() -> AppsFilter) {
        _filter.value = _filter.value.update()
    }

    fun setShowUserApps(show: Boolean) {
        _filter.value = _filter.value.copy(showUserApps = show)
    }

    fun setShowSystemApps(show: Boolean) {
        _filter.value = _filter.value.copy(showSystemApps = show)
    }

    fun setShowLauncherAppsOnly(show: Boolean) {
        _filter.value = _filter.value.copy(showLauncherAppsOnly = show)
    }

    fun setSearchQuery(query: String) {
        _filter.value = _filter.value.copy(searchQuery = query)
    }

    fun setSortOption(option: SortOption) {
        _filter.value = _filter.value.copy(sortOption = option)
    }

    fun setSortAscending(ascending: Boolean) {
        _filter.value = _filter.value.copy(sortAscending = ascending)
    }

    fun setShowUninstallWarning(show: Boolean) {
        _filter.value = _filter.value.copy(showUninstallWarning = show)
    }

    fun toggleAppSelection(packageName: String) {
        _allApps.value = _allApps.value.map { app ->
            if (app.packageName == packageName) {
                app.copy(isChecked = !app.isChecked)
            } else {
                app
            }
        }
    }

    fun selectAll() {
        val currentDisplayed = displayedApps.value
        val allSelected = currentDisplayed.all { it.isChecked }
        _allApps.value = _allApps.value.map { app ->
            val isDisplayed = currentDisplayed.any { it.packageName == app.packageName }
            if (isDisplayed) {
                app.copy(isChecked = !allSelected)
            } else {
                app
            }
        }
    }

    suspend fun uninstallApp(app: AppItem): Intent? {
        return if (app.isSystem) {
            val success = repository.uninstallApp(app.packageName, true)
            if (success) {
                refreshApps()
            }
            null
        } else {
            repository.getUninstallIntent(app.packageName)
        }
    }

    fun getSelectedApps(): List<AppItem> {
        return displayedApps.value.filter { it.isChecked }
    }

    private fun applyFilterAndSort(apps: List<AppItem>, filter: AppsFilter): List<AppItem> {
        val showUserApps = filter.showUserApps
        val showSystemApps = filter.showSystemApps
        val showBoth = (!showUserApps && !showSystemApps) || (showUserApps && showSystemApps)
        
        val filtered = apps.filter { app ->
            val typeMatch = showBoth || (showUserApps && !app.isSystem) || (showSystemApps && app.isSystem)
            val launcherMatch = if (filter.showLauncherAppsOnly) app.hasLauncherIntent else true
            val searchMatch = if (filter.searchQuery.isNotEmpty()) {
                app.label.contains(filter.searchQuery, ignoreCase = true) ||
                app.packageName.contains(filter.searchQuery, ignoreCase = true)
            } else true
            typeMatch && launcherMatch && searchMatch
        }

        val sorted = when (filter.sortOption) {
            SortOption.NAME -> filtered.sortedBy { it.label.lowercase() }
            SortOption.SIZE -> filtered.sortedBy { it.size }
            SortOption.DATE -> filtered.sortedBy { it.date }
        }

        return if (filter.sortAscending) sorted else sorted.reversed()
    }
}
