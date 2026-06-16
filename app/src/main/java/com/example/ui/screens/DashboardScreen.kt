package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.Idea
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    ideas: List<Idea>,
    selectedFolder: String?,
    tabFilter: String,
    searchQuery: String,
    onIdeaSelected: (Idea) -> Unit,
    onNewIdeaClicked: () -> Unit,
    onFolderSelected: (String?) -> Unit,
    onTabFilterChanged: (String) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onProtectIdea: (Idea) -> Unit
) {
    // Filter ideas locally based on search, folder, and tab
    val filteredIdeas = remember(ideas, selectedFolder, tabFilter, searchQuery) {
        ideas.filter { idea ->
            val matchTab = when (tabFilter) {
                "Active" -> idea.status != "Archived" && idea.status != "Trash"
                "Archived" -> idea.status == "Archived"
                "Trash" -> idea.status == "Trash"
                else -> true
            }
            val matchFolder = if (selectedFolder != null) idea.folder == selectedFolder else true
            val matchSearch = if (searchQuery.isNotBlank()) {
                idea.title.contains(searchQuery, ignoreCase = true) || idea.abstractText.contains(searchQuery, ignoreCase = true)
            } else true

            matchTab && matchFolder && matchSearch
        }
    }

    // Featured Idea is typically the first pinned or first active item
    val featuredIdea = remember(filteredIdeas) {
        filteredIdeas.firstOrNull { it.isPinned } ?: filteredIdeas.firstOrNull()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBright)
    ) {
        val width = maxWidth
        val isWideDesktop = width >= 1080.dp
        val isMediumTablet = width >= 768.dp && width < 1080.dp

        Row(modifier = Modifier.fillMaxSize()) {
            
            // Left folder management column on medium/wider devices (as required in layout guidelines)
            if (isWideDesktop || isMediumTablet) {
                DashboardSidebar(
                    currentFolder = selectedFolder,
                    onFolderSelected = onFolderSelected,
                    onNewIdeaClicked = onNewIdeaClicked,
                    modifier = Modifier
                        .width(240.dp)
                        .fillMaxHeight()
                )
            }

            // Main central active initiative stream feed
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Header (Search, Category tabs, alerts)
                DashboardHeader(
                    searchQuery = searchQuery,
                    onSearchQueryChanged = onSearchQueryChanged,
                    currentTab = tabFilter,
                    onTabChanged = onTabFilterChanged
                )

                Divider(color = Color(0x0C080C12))

                // Scrollable workspace content
                Row(modifier = Modifier.fillMaxSize()) {
                    
                    // Central Stream list
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(24.dp)
                    ) {
                        WorkspaceHeroSection(
                            itemCount = filteredIdeas.size,
                            selectedFolder = selectedFolder ?: "Tech Startups"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (filteredIdeas.isEmpty()) {
                            EmptyIdeasState(onNewIdeaClicked)
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(if (width >= 600.dp) 2 else 1),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 80.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // If there is a featured initiative, highlight it as wide card span (desktop)
                                if (featuredIdea != null) {
                                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(this.maxLineSpan) }) {
                                        FeaturedIdeaCard(
                                            idea = featuredIdea,
                                            onCardClicked = { onIdeaSelected(featuredIdea) }
                                        )
                                    }
                                }

                                // Secondary items
                                val otherIdeas = filteredIdeas.filter { it.id != featuredIdea?.id }
                                items(otherIdeas) { idea ->
                                    IdeaCard(
                                        idea = idea,
                                        onCardClicked = { onIdeaSelected(idea) }
                                    )
                                }
                            }
                        }
                    }

                    // Right Intelligence rail on desktop only
                    if (isWideDesktop) {
                        IntelligenceRail(
                            featuredIdea = featuredIdea,
                            onProtectIdea = onProtectIdea,
                            modifier = Modifier
                                .width(320.dp)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }

        // Floating action bubble for Compact mobile layout
        if (!isWideDesktop && !isMediumTablet) {
            FloatingActionButton(
                onClick = onNewIdeaClicked,
                containerColor = ObsidianPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("floating_new_idea_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add New Idea")
            }
        }
    }
}

// Left side folder panel component
@Composable
fun DashboardSidebar(
    currentFolder: String?,
    onFolderSelected: (String?) -> Unit,
    onNewIdeaClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text(
                text = "IdeaVault",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianPrimary
            )
            Text(
                text = "IP PROTECTION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

        // Built-in fixed folders list
        Text(
            text = "FOLDERS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        val folders = listOf(
            "All" to null,
            "Tech Startups" to "12",
            "Design Concepts" to "5",
            "Personal Log" to "24"
        )

        folders.forEach { (name, count) ->
            val isSelected = (name == "All" && currentFolder == null) || (name == currentFolder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isSelected) Color(0xFFF6F3F3) else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable {
                        onFolderSelected(if (name == "All") null else name)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = name,
                    tint = if (isSelected) CamelSecondary else Color.LightGray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = name,
                    fontSize = 13.sp,
                    color = if (isSelected) ObsidianPrimary else Color.DarkGray,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
                if (count != null) {
                    Text(
                        text = count,
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        // Create quick draft
        Button(
            onClick = onNewIdeaClicked,
            colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("New Idea", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
    Divider(
        color = Color(0x10080C12),
        modifier = Modifier
            .fillMaxHeight()
            .width(1.dp)
    )
}
}

// Active hero top row
@Composable
fun WorkspaceHeroSection(
    itemCount: Int,
    selectedFolder: String
) {
    Column {
        Text(
            text = "Active Workspace",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            color = ObsidianPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Managing $itemCount primary IP initiatives in $selectedFolder",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}

// Featured high design card component
@Composable
fun FeaturedIdeaCard(
    idea: Idea,
    onCardClicked: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x0C080C12), RoundedCornerShape(8.dp))
            .clickable { onCardClicked() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(CamelAccent, RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = idea.status.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CamelSecondary,
                        letterSpacing = 0.5.sp
                    )
                }

                if (idea.isPinned) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Pinned",
                        tint = CamelAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = idea.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianPrimary,
                lineHeight = 26.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = idea.abstractText,
                fontSize = 14.sp,
                color = Color.DarkGray,
                lineHeight = 20.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tag chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tags = listOf("#Blockchain", "#GreenTech", "#Infrastructure")
                tags.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFF6F3F3), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0x0C080C12), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(tag, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Divider(color = Color(0x08080C12))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Avatars
                Row {
                    AsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuAFFXCRlWbwt4z18daOfahU6WHi3e2iaTUEwtGbNC9zSCSxWvYfEJXDixxC3-HRDaBzFDZn3Ja_7yjCvimJuusL0Fl6JC4irg667a7v8ZiYVVKoP19XzEJxhQEJzTWfEPTZUsVLQlCgCholkl7BS5Jtliq3WV7NdJX8DmlXDYtCk7diFzDa4oIHXXW2HHvJB7J7u61HtYSASrTnktGKwgByS35JWsbIGmoFBJxn8MSidy9O1RVHNu_ehOWyw-cHNh4vzkskGlXYNVw",
                        contentDescription = "User",
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White, RoundedCornerShape(12.dp))
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "View Blueprint",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Forward arrow",
                        modifier = Modifier.size(14.dp),
                        tint = ObsidianPrimary
                    )
                }
            }
        }
    }
}

// Single card list widget
@Composable
fun IdeaCard(
    idea: Idea,
    onCardClicked: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x0C080C12), RoundedCornerShape(8.dp))
            .clickable { onCardClicked() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = if (idea.status == "Verified IP") Color(0xFF4CAF50) else Color.Gray,
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                    Text(
                        text = idea.status,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = idea.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = idea.abstractText,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID: ${idea.referenceId.ifBlank { "882-X9" }}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = CamelSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = idea.lastSync,
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }
        }
    }
}

// Right panel intelligence component
@Composable
fun IntelligenceRail(
    featuredIdea: Idea?,
    onProtectIdea: (Idea) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(modifier = modifier) {
        Divider(
            color = Color(0x10080C12),
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
        // AI Header Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "AI Intel",
                tint = CamelSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Intelligence Rail",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianPrimary,
                letterSpacing = 1.sp
            )
        }

        // SWOT Analysis Box
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SWOT ANALYSIS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Box(
                modifier = Modifier
                    .background(Color(0xFFFFF3E0), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text("AI GEN", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CamelSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Strength / Weakness list
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x0C080C12), RoundedCornerShape(6.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBFB))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Strength", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ObsidianPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = featuredIdea?.strength ?: "High barrier to entry due to cryptographic complexity.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color(0x08080C12))
                Spacer(modifier = Modifier.height(12.dp))

                Text("Weakness", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = featuredIdea?.weakness ?: "Dependence on physical edge networking hardware.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Value Proposition card
        Text("VALUE PROPOSITION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x0C080C12), RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "\"${featuredIdea?.valueProposition ?: "Localized secure cryptographic protection protocols.\" "}\"",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = ObsidianPrimary,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color(0x0C080C12))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Confidence Score", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "${featuredIdea?.confidenceScore ?: 92}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CamelSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Execution Timelines
        Text("EXECUTION PLAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ExecutionStep("IP Filing Phase", "Patent draft submitted via secure cryptographic secure tunnel.", true)
            ExecutionStep("Prototype Validation", "Awaiting verification simulation from network nodes.", false)
        }

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(32.dp))

        // Protect Active button CTA
        if (featuredIdea != null && featuredIdea.status != "Verified IP") {
            Button(
                onClick = { onProtectIdea(featuredIdea) },
                colors = ButtonDefaults.buttonColors(containerColor = CamelSecondary),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Lock, contentDescription = "Protect", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Protect Active Idea", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
}

// Single step checklist indicator
@Composable
fun ExecutionStep(
    title: String,
    desc: String,
    isDone: Boolean
) {
    Row {
        Icon(
            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Star,
            contentDescription = "Status",
            tint = if (isDone) CamelSecondary else Color.LightGray,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDone) ObsidianPrimary else Color.Gray
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = desc, fontSize = 11.sp, color = Color.Gray, lineHeight = 14.sp)
        }
    }
}

// Search plus categories top layout bar
@Composable
fun DashboardHeader(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    currentTab: String,
    onTabChanged: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Search bar on left
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = { Text("Search assets...", color = Color.LightGray, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", modifier = Modifier.size(18.dp), tint = Color.Gray) },
            modifier = Modifier
                .width(260.dp)
                .height(44.dp),
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CamelAccent,
                unfocusedBorderColor = Color(0x20080C12),
                focusedContainerColor = Color(0xFFF9F9F9),
                unfocusedContainerColor = Color(0xFFF9F9F9)
            )
        )

        // Tabs category filtering in middle
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf("Active", "Archived", "Trash")
            tabs.forEach { tab ->
                val isSelected = tab == currentTab
                Column(
                    modifier = Modifier
                        .clickable { onTabChanged(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tab,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) ObsidianPrimary else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(24.dp)
                            .background(if (isSelected) CamelSecondary else Color.Transparent)
                    )
                }
            }
        }

        // Profile avatar on right
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Filled.Notifications, contentDescription = "Alerts", tint = Color.Gray, modifier = Modifier.size(20.dp))
            Icon(Icons.Filled.Lock, contentDescription = "Integrity secure", tint = Color.Gray, modifier = Modifier.size(20.dp))

            AsyncImage(
                model = "https://lh3.googleusercontent.com/aida-public/AB6AXuAFxCRlWbwt4z18daOfahU6WHi3e2iaTUEwtGbNC9zSCSxWvYfEJXDixxC3-HRDaBzFDZn3Ja_7yjCvimJuusL0Fl6JC4irg667a7v8ZiYVVKoP19XzEJxhQEJzTWfEPTZUsVLQlCgCholkl7BS5Jtliq3WV7NdJX8DmlXDYtCk7diFzDa4oIHXXW2HHvJB7J7u61HtYSASrTnktGKwgByS35JWsbIGmoFBJxn8MSidy9O1RVHNu_ehOWyw-cHNh4vzkskGlXYNVw",
                contentDescription = "User profile",
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0x10080C12), RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun EmptyIdeasState(onNewIdeaClicked: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Menu, "Empty folder", modifier = Modifier.size(48.dp), tint = Color.LightGray)
        Spacer(modifier = Modifier.height(16.dp))
        Text("No intellectual assets active in this filter.", fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onNewIdeaClicked,
            colors = ButtonDefaults.buttonColors(containerColor = CamelSecondary)
        ) {
            Text("Create First Draft")
        }
    }
}
