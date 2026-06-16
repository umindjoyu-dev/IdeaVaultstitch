package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var selectedAlg by remember { mutableStateOf("Quantum Lattice (NTRU)") }
    var autoSyncEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBright)
            .padding(24.dp)
            .verticalScroll(scrollState)
    ) {
        Text("Vault Configurations", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = ObsidianPrimary)
        Text("Manage offline security credentials, cryptographic algorithms and cloud relays.", fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        // Profile details
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x0C080C12), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("INTELLIGENT CREDENTIAL MANAGER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AccountCircle, "Admin", tint = CamelSecondary, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Joyumind Administrator", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ObsidianPrimary)
                        Text("Active node: node-04-alpha-mfa", fontSize = 12.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("Sign Out", fontSize = 12.sp, color = ErrorColor)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Cryptographic keys configurations
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x0C080C12), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("OFFLINE ENCRYPTION CONFIGURATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                // Config 1: Selection Dropdown style
                Text("Primary Cryptographic Algorithm", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ObsidianPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                val algorithms = listOf("Quantum Lattice (NTRU)", "AES-GCM (256-bit)", "RSA Signature (4096-bit)")
                algorithms.forEach { alg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAlg = alg }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedAlg == alg, onClick = { selectedAlg = alg })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(alg, fontSize = 14.sp, color = ObsidianPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color(0x0C080C12))
                Spacer(modifier = Modifier.height(16.dp))

                // Config 2: Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Automatic Ledger Sync", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ObsidianPrimary)
                        Text("Replicate local drafts securely on node startup stream.", fontSize = 12.sp, color = Color.Gray)
                    }
                    Switch(checked = autoSyncEnabled, onCheckedChange = { autoSyncEnabled = it })
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Footer version brand notes
        Text(
            text = "IdeaVault IP protection client version v1.2.4-stable-replicate.\nAuthenticated under quantum signature act guidelines.",
            fontSize = 11.sp,
            color = Color.LightGray,
            textAlign = java.text.Normalizer.Form.NFD.let { androidx.compose.ui.text.style.TextAlign.Center },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
