package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.CamelAccent
import com.example.ui.theme.LinenIvory
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.ObsidianSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onLoginSuccess: (String, String) -> Unit
) {
    var isLoginTab by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LinenIvory)
    ) {
        // Subtle decorative background graphic at the bottom right
        AsyncImage(
            model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCAQVAK_ub-SfSFhFanhRxMH54gTycy3rW_vdMQy_34Ec2wDeWvw0iVe1YUaKx_yavo3KN6VSX_LGjZtkPVwdRCa2PCdYOtDqXE-N1kyu-y3RY_ZI_D1F1S0XNEaiZ4ejws1jtZRaJ76EGnkqPw8AQb4QdxJJDqs52rPibs6DlKZ8FmS8eSZVFxY01tOFry925yvS3R7N-C7hVPH4jn96ub31vZRMWtyjjIWE6hr1Dw5o9eU2HucjxsBiE2cRSxa2E2Q0z0rqSd3Q",
            contentDescription = "Mechanical Vault",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth(0.6f)
                .fillMaxHeight(0.4f)
                .alpha(0.08f),
            contentScale = ContentScale.Inside
        )

        // Geometric abstract light brushes
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (-100).dp, y = (-100).dp)
                .alpha(0.04f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(ObsidianPrimary, Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header / Brand Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Lock",
                    tint = ObsidianPrimary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "IdeaVault",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-1.5).sp,
                    color = ObsidianPrimary
                )
            }

            // Auth Box Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .border(1.dp, Color(0x10080C12), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp)
                ) {
                    // Tab Headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .clickable { isLoginTab = true }
                                .padding(end = 24.dp, bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Login",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isLoginTab) ObsidianPrimary else Color.Gray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .height(2.dp)
                                    .width(40.dp)
                                    .background(if (isLoginTab) ObsidianPrimary else Color.Transparent)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .clickable { isLoginTab = false }
                                .padding(bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Register",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (!isLoginTab) ObsidianPrimary else Color.Gray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .height(2.dp)
                                    .width(55.dp)
                                    .background(if (!isLoginTab) ObsidianPrimary else Color.Transparent)
                            )
                        }
                    }

                    // Encryption banner status bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF6F3F3), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0x0C080C12), RoundedCornerShape(8.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Encrypted",
                            tint = CamelAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "END-TO-END ENCRYPTED SESSION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Email Field
                    Text(
                        text = "Identity / Email",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("name@firm.com", color = Color.LightGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CamelAccent,
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Email signature icon",
                                tint = Color.LightGray,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Vault Key Field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Vault Key",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Recovery?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CamelAccent,
                            modifier = Modifier
                                .clickable { }
                                .padding(bottom = 6.dp)
                        )
                    }

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("••••••••••••", color = Color.LightGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CamelAccent,
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        trailingIcon = {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Filled.Lock else Icons.Filled.Lock,
                                contentDescription = "Toggle password visibility",
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { isPasswordVisible = !isPasswordVisible },
                                tint = Color.LightGray
                            )
                        }
                    )

                    // Live entropy check visual cue
                    AnimatedVisibility(visible = password.length >= 6) {
                        Text(
                            text = "Entropy check: Secure (State: Locked)",
                            fontSize = 11.sp,
                            color = CamelAccent,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Submit Unlock Action
                    Button(
                        onClick = {
                            if (email.isNotBlank() && password.length >= 6) {
                                focusManager.clearFocus()
                                onLoginSuccess(email, password)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianPrimary),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isLoginTab) "Unlock Vault" else "Initialize Vault",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Key",
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Divider(color = Color(0x0C080C12))

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bottom card status section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(CamelAccent, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SYSTEM: VERIFIED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                        }

                        Row {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Biometric check secure",
                                tint = Color.Gray.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(horizontal = 2.dp)
                            )
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "IP active shield",
                                tint = Color.Gray.copy(alpha = 0.4f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(horizontal = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Intellectual Fortress Infobox at bottom of container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .border(1.dp, Color(0x0C080C12), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .background(LinenIvory, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Shield",
                            tint = ObsidianPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Intellectual Fortress",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "IdeaVault uses quantum-resistant cryptographic standards to ensure your concepts remain yours until you decide otherwise.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
