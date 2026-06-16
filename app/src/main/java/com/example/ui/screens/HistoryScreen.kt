package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.JobItem
import com.example.data.local.HistoryLog
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    jobs: List<JobItem>,
    logs: List<HistoryLog>,
    onDownloadAuditLog: (() -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBright)
    ) {
        val width = maxWidth
        val isDesktop = width >= 960.dp

        Row(modifier = Modifier.fillMaxSize()) {
            
            // Left main section
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(24.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "System Operations",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Monitoring asynchronous background processes and IP cryptographic verifications in real-time.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.widthIn(max = 600.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF4CAF50).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Color(0xFF4CAF50), RoundedCornerShape(3.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "ACTIVE NODES: 04",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stats row (Pending, Processing, Latency)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatCard("JOBS PENDING", "12", 0.25f, CamelSecondary, modifier = Modifier.weight(1f))
                    StatCard("PROCESSING", "03", 0.5f, Color(0xFF1E88E5), modifier = Modifier.weight(1f))
                    StatCard("AVG LATENCY", "1.2s", 0.8f, ObsidianPrimary, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Data Table card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .border(1.dp, Color(0x0C080C12), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Job Queue", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ObsidianPrimary)
                            Icon(Icons.Filled.Settings, "Filter table", tint = Color.Gray, modifier = Modifier.size(18.dp))
                        }

                        // Table header row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF9F9F9), RoundedCornerShape(4.dp))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Job Identifier", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1.2f))
                            Text("Process Type", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1.5f))
                            Text("Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1f))
                            Text("Initiated", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Table content
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(jobs) { job ->
                                JobRow(job)
                            }
                        }
                    }
                }
            }

            // Right side Immutable timeline log on desktop
            if (isDesktop) {
                ImmutableHistoryRail(
                    logs = logs,
                    onDownload = {
                        onDownloadAuditLog {
                            Toast.makeText(context, "Cryptographic audit file downloaded successfully.", Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight()
                )
            }
        }
    }
}

// Stats widget element with percentage visual slider
@Composable
fun StatCard(
    title: String,
    value: String,
    percentage: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.border(1.dp, Color(0x0C080C12), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = ObsidianPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            // Loading pill line progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color(0xFFF0EDED), RoundedCornerShape(2.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(percentage)
                        .height(4.dp)
                        .background(barColor, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

// Table row content design
@Composable
fun JobRow(job: JobItem) {
    // animated soft pulse for currently processing tasks
    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x06080C12), RoundedCornerShape(6.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = job.id,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            color = ObsidianPrimary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1.2f)
        )

        Text(
            text = job.processType,
            fontSize = 13.sp,
            color = Color.DarkGray,
            modifier = Modifier.weight(1.5f)
        )

        // Status chip
        Box(
            modifier = Modifier
                .weight(1f)
                .alpha(if (job.status == "Processing") pulseAlpha else 1f)
                .background(
                    color = when (job.status) {
                        "Processing" -> Color(0xFFE3F2FD)
                        "Pending" -> Color(0xFFFFF8E1)
                        else -> Color(0xFFE8F5E9)
                    },
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = job.status.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = when (job.status) {
                    "Processing" -> Color(0xFF1565C0)
                    "Pending" -> Color(0xFFF57F17)
                    else -> Color(0xFF2E7D32)
                }
            )
        }

        Text(
            text = job.initiated,
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

// Immutable right side rail history entries
@Composable
fun ImmutableHistoryRail(
    logs: List<HistoryLog>,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("IMMUTABLE HISTORY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Icon(Icons.Filled.Lock, "Immutable", tint = CamelSecondary, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Log items scrollable vertical stack
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(logs) { log ->
                    HistoryEventNode(log)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // CTA Trigger Download file
            Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("download_audit_log_btn")
            ) {
                Icon(Icons.Filled.Menu, contentDescription = "Terminal", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download Full Audit Log", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HistoryEventNode(log: HistoryLog) {
    Row {
        // Dot line design indicator
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(CamelAccent, RoundedCornerShape(6.dp))
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(80.dp)
                    .background(Color.LightGray.copy(alpha = 0.4f))
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.eventType,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CamelSecondary
                )
                Text(
                    text = log.timestamp,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color.LightGray
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0x06080C12), RoundedCornerShape(4.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBFB))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = log.details,
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        lineHeight = 15.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (log.extra.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = log.extra,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}
