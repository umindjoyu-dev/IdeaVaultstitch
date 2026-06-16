package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.IdeaViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: IdeaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val isAuthenticated by viewModel.isAuthenticated.collectAsState()
                val currentScreen by viewModel.currentScreen.collectAsState()

                if (!isAuthenticated) {
                    AuthScreen(
                        onLoginSuccess = { email, key ->
                            viewModel.login(email, key)
                        }
                    )
                } else {
                    SecureAppContainer(
                        currentScreen = currentScreen,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecureAppContainer(
    currentScreen: AppScreen,
    viewModel: IdeaViewModel
) {
    val ideas by viewModel.ideas.collectAsState()
    val jobs by viewModel.jobs.collectAsState()
    val logs by viewModel.logs.collectAsState()

    val selectedIdea by viewModel.selectedIdea.collectAsState()
    val draftTitle by viewModel.draftTitle.collectAsState()
    val draftContent by viewModel.draftContent.collectAsState()
    val draftHash by viewModel.draftHash.collectAsState()
    val isGeneratingAI by viewModel.isGeneratingAI.collectAsState()

    val selectedFolder by viewModel.selectedFolder.collectAsState()
    val tabFilter by viewModel.tabFilter.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val width = maxWidth
        val isMobile = width < 768.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (isMobile) {
                    Column {
                        Divider(color = Color(0x10080C12), thickness = 1.dp)
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 1.dp,
                            modifier = Modifier.background(Color.White)
                        ) {
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.DASHBOARD,
                                onClick = { viewModel.selectScreen(AppScreen.DASHBOARD) },
                                icon = { Icon(Icons.Filled.Home, contentDescription = "Dashboard") },
                                label = { Text("Workspace", fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CamelSecondary,
                                    selectedTextColor = ObsidianPrimary,
                                    indicatorColor = Color(0xFFF6F3F3)
                                )
                            )
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.EDITOR,
                                onClick = { viewModel.addNewIdea() },
                                icon = { Icon(Icons.Filled.Edit, contentDescription = "Editor") },
                                label = { Text("Draft", fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CamelSecondary,
                                    selectedTextColor = ObsidianPrimary,
                                    indicatorColor = Color(0xFFF6F3F3)
                                )
                            )
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.HISTORY,
                                onClick = { viewModel.selectScreen(AppScreen.HISTORY) },
                                icon = { Icon(Icons.Filled.List, contentDescription = "Audit logs") },
                                label = { Text("Operations", fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CamelSecondary,
                                    selectedTextColor = ObsidianPrimary,
                                    indicatorColor = Color(0xFFF6F3F3)
                                )
                            )
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.SETTINGS,
                                onClick = { viewModel.selectScreen(AppScreen.SETTINGS) },
                                icon = { Icon(Icons.Filled.Settings, contentDescription = "Configurations") },
                                label = { Text("Settings", fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CamelSecondary,
                                    selectedTextColor = ObsidianPrimary,
                                    indicatorColor = Color(0xFFF6F3F3)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Desktop left nav column
                if (!isMobile) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        Column(
                            modifier = Modifier
                                .width(80.dp)
                                .fillMaxHeight()
                                .background(Color.White)
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Logo / lock icon
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Logo",
                                    tint = ObsidianPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(32.dp))

                                // Nav Items
                                NavIcon(
                                    icon = Icons.Filled.Home,
                                    text = "Desk",
                                    isSelected = currentScreen == AppScreen.DASHBOARD,
                                    onSelect = { viewModel.selectScreen(AppScreen.DASHBOARD) }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                NavIcon(
                                    icon = Icons.Filled.Edit,
                                    text = "Editor",
                                    isSelected = currentScreen == AppScreen.EDITOR,
                                    onSelect = { viewModel.addNewIdea() }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                NavIcon(
                                    icon = Icons.Filled.List,
                                    text = "Audit",
                                    isSelected = currentScreen == AppScreen.HISTORY,
                                    onSelect = { viewModel.selectScreen(AppScreen.HISTORY) }
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                NavIcon(
                                    icon = Icons.Filled.Settings,
                                    text = "Config",
                                    isSelected = currentScreen == AppScreen.SETTINGS,
                                    onSelect = { viewModel.selectScreen(AppScreen.SETTINGS) }
                                )
                            }

                            // Logout Actions
                            NavIcon(
                                icon = Icons.Filled.ExitToApp,
                                text = "Exit",
                                isSelected = false,
                                onSelect = { viewModel.logout() }
                            )
                        }
                        Divider(
                            color = Color(0x10080C12),
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                        )
                    }
                }

                // Render dynamic screens in layout slot
                Box(modifier = Modifier.weight(1f)) {
                    when (currentScreen) {
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                ideas = ideas,
                                selectedFolder = selectedFolder,
                                tabFilter = tabFilter,
                                searchQuery = searchQuery,
                                onFolderSelected = { viewModel.selectFolder(it) },
                                onTabFilterChanged = { viewModel.setTabFilter(it) },
                                onSearchQueryChanged = { viewModel.setSearchQuery(it) },
                                onIdeaSelected = { viewModel.selectIdea(it) },
                                onNewIdeaClicked = { viewModel.addNewIdea() },
                                onProtectIdea = { viewModel.protectIdea(it) }
                            )
                        }
                        AppScreen.EDITOR -> {
                            EditorScreen(
                                selectedIdea = selectedIdea,
                                draftTitle = draftTitle,
                                draftContent = draftContent,
                                draftHash = draftHash,
                                isGeneratingAI = isGeneratingAI,
                                onTitleChanged = { viewModel.updateDraftTitle(it) },
                                onContentChanged = { viewModel.updateDraftContent(it) },
                                onTriggerAIEnhancement = { viewModel.triggerAIEnhancement() },
                                onSaveDraft = { viewModel.saveDraft() },
                                onBack = { viewModel.selectScreen(AppScreen.DASHBOARD) }
                            )
                        }
                        AppScreen.HISTORY -> {
                            HistoryScreen(
                                jobs = jobs,
                                logs = logs,
                                onDownloadAuditLog = { onDone ->
                                    viewModel.downloadFullAuditLog(onDone)
                                },
                                onBack = { viewModel.selectScreen(AppScreen.DASHBOARD) }
                            )
                        }
                        AppScreen.SETTINGS -> {
                            SettingsScreen(
                                onLogout = { viewModel.logout() }
                            )
                        }
                        else -> {
                            // Empty space fallback
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(56.dp)
            .background(
                if (isSelected) Color(0xFFF6F3F3) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable { onSelect() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = if (isSelected) CamelSecondary else Color.Gray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) ObsidianPrimary else Color.Gray
        )
    }
}
