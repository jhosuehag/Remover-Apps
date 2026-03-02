package com.jhosue.removerapps

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jhosue.removerapps.model.AppItem
import com.jhosue.removerapps.model.SortOption
import com.jhosue.removerapps.ui.theme.RemoverAppsTheme
import com.jhosue.removerapps.viewmodel.AppViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RemoverAppsTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: AppViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val listState = rememberLazyListState()

    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val displayedApps by viewModel.displayedApps.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val allAppsList by viewModel.allApps.collectAsStateWithLifecycle()

    val allApps = displayedApps
    val showUserApps = filter.showUserApps
    val showSystemApps = filter.showSystemApps
    val showLauncherAppsOnly = filter.showLauncherAppsOnly
    val showUninstallWarning = filter.showUninstallWarning

    var showMenu by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val totalUserApps = remember(allAppsList) {
        allAppsList.count { !it.isSystem }
    }
    val totalSystemApps = remember(allAppsList) {
        allAppsList.count { it.isSystem }
    }

    fun onRefresh() {
        viewModel.refreshApps()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        viewModel.setSearchQuery(query)
    }

    fun onSortChange(option: SortOption) {
        viewModel.setSortOption(option)
    }

    fun onSortAscendingChange(ascending: Boolean) {
        viewModel.setSortAscending(ascending)
    }

    fun toggleSelection(app: AppItem) {
        viewModel.toggleAppSelection(app.packageName)
    }

    fun selectAll() {
        viewModel.selectAll()
    }

    fun executeUninstall() {
        val selectedApps = viewModel.getSelectedApps()
        selectedApps.forEach { app ->
            scope.launch {
                val intent = viewModel.uninstallApp(app)
                if (intent != null) {
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshApps(showIndicator = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    BackHandler(enabled = true) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (isSearchActive) {
            isSearchActive = false
            searchQuery = ""
            viewModel.setSearchQuery("")
        } else {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastBackPressTime < 2000) {
                (context as? ComponentActivity)?.finish()
            } else {
                lastBackPressTime = currentTime
                Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Sort Apps") },
            text = {
                Column {
                    SortOption.entries.forEach { option ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { 
                                    onSortChange(option)
                                    showSortDialog = false
                                }
                        ) {
                            RadioButton(
                                selected = (filter.sortOption == option),
                                onClick = { 
                                    onSortChange(option)
                                    showSortDialog = false
                                }
                            )
                            Text(text = option.name.lowercase().replaceFirstChar { it.uppercase() })
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSortAscendingChange(!filter.sortAscending) }
                    ) {
                        Checkbox(
                            checked = filter.sortAscending,
                            onCheckedChange = { onSortAscendingChange(it) }
                        )
                        Text("Ascending Order")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text("Done")
                }
            }
        )
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Uninstallation") },
            text = { Text("Are you sure you want to uninstall ${displayedApps.count { it.isChecked }} selected apps?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        executeUninstall()
                    }
                ) {
                    Text("Uninstall", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Uninstaller",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Manage your apps easily",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))

                NavigationDrawerItem(
                    label = { Text("User Apps") },
                    selected = !showSystemApps,
                    onClick = {
                        viewModel.setShowUserApps(true)
                        viewModel.setShowSystemApps(false)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    badge = {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Text(
                                text = "$totalUserApps",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("System Apps") },
                    selected = showSystemApps,
                    onClick = {
                        viewModel.setShowUserApps(false)
                        viewModel.setShowSystemApps(true)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Info, contentDescription = null) },
                    badge = {
                        Text(text = "$totalSystemApps")
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("All Apps") },
                    selected = !showUserApps && !showSystemApps,
                    onClick = {
                        viewModel.setShowUserApps(false)
                        viewModel.setShowSystemApps(false)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (isSearchActive) {
                    TopAppBar(
                        title = {
                            TextField(
                                value = searchQuery,
                                onValueChange = { onSearchQueryChange(it) },
                                placeholder = { Text("Search apps...") },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { 
                                isSearchActive = false 
                                onSearchQueryChange("")
                            }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        },
                        actions = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        }
                    )
                } else {
                    TopAppBar(
                        title = { Text("App Uninstaller", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            IconButton(onClick = { isSearchActive = true }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(onClick = { showSortDialog = true }) {
                                Icon(Icons.Default.List, contentDescription = "Sort")
                            }
                            Box {
                                IconButton(onClick = { showMenu = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Show user apps only") },
                                        onClick = {
                                            viewModel.setShowUserApps(true)
                                            viewModel.setShowSystemApps(false)
                                        },
                                        leadingIcon = {
                                            if (showUserApps && !showSystemApps) {
                                                Icon(Icons.Default.Check, contentDescription = null)
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Show system apps only") },
                                        onClick = {
                                            viewModel.setShowUserApps(false)
                                            viewModel.setShowSystemApps(true)
                                        },
                                        leadingIcon = {
                                            if (!showUserApps && showSystemApps) {
                                                Icon(Icons.Default.Check, contentDescription = null)
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Show all apps") },
                                        onClick = {
                                            viewModel.setShowUserApps(false)
                                            viewModel.setShowSystemApps(false)
                                        },
                                        leadingIcon = {
                                            if (!showUserApps && !showSystemApps) {
                                                Icon(Icons.Default.Check, contentDescription = null)
                                            }
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("Show applications that exists on launcher only") },
                                        onClick = { 
                                            viewModel.setShowLauncherAppsOnly(!showLauncherAppsOnly)
                                        },
                                        leadingIcon = {
                                            if (showLauncherAppsOnly) Icon(Icons.Default.Check, null)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Show warning before uninstall") },
                                        onClick = { viewModel.setShowUninstallWarning(!showUninstallWarning) },
                                        leadingIcon = {
                                            if (showUninstallWarning) Icon(Icons.Default.Check, null)
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    if (displayedApps.any { it.isChecked }) {
                        if (showUninstallWarning) {
                            showConfirmDialog = true
                        } else {
                            executeUninstall()
                        }
                    }
                }) {
                    Icon(Icons.Default.Delete, contentDescription = "Uninstall")
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Apps (${displayedApps.size})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = { selectAll() }) {
                        Text(if (displayedApps.isNotEmpty() && displayedApps.all { it.isChecked }) "Deselect All" else "Select All")
                    }
                }

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { onRefresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isLoading && displayedApps.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(displayedApps, key = { it.packageName }) { app ->
                                AppItemRow(app = app, onToggle = { toggleSelection(app) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppItemRow(app: AppItem, onToggle: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (app.icon != null) {
                Image(
                    painter = BitmapPainter(app.icon.asImageBitmap()),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = app.label.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Checkbox(checked = app.isChecked, onCheckedChange = { onToggle() })
        }
    }
}
