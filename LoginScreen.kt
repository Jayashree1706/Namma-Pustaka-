package com.nammapustaka.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammapustaka.ui.theme.*

@Composable
fun LoginScreen(
    onLogin: (role: String, credential: String, name: String, className: String) -> Unit
) {
    var role      by remember { mutableStateOf("student") }
    var credential by remember { mutableStateOf("") }
    var name      by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var expanded  by remember { mutableStateOf(false) }
    var error     by remember { mutableStateOf("") }

    val classes = listOf("6A","6B","7A","7B","8A","8B","9A","9B","10A","10B")

    Box(
        modifier = Modifier.fillMaxSize().background(BgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            Text("📚", fontSize = 72.sp)
            Spacer(Modifier.height(8.dp))
            Text("ನಮ್ಮ ಪುಸ್ತಕ",
                color = AccentOrange, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text("Namma Pustaka — Smart Library",
                color = MutedColor, fontSize = 13.sp)
            Spacer(Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardColor)
                    .border(1.dp, BorderColor, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("LOGIN / ಲಾಗಿನ್",
                    color = MutedColor, fontSize = 12.sp, letterSpacing = 1.sp,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)

                // Role toggle
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("student" to "👨‍🎓 Student", "teacher" to "👩‍🏫 Teacher").forEach { (r, label) ->
                        val selected = role == r
                        Box(
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) AccentOrange.copy(.15f) else Color.Transparent)
                                .border(2.dp, if (selected) AccentOrange else BorderColor, RoundedCornerShape(12.dp))
                                .clickable { role = r; error = "" }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label,
                                color = if (selected) AccentOrange else MutedColor,
                                fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                if (role == "student") {
                    // Full Name
                    Column {
                        Text("Full Name / ಹೆಸರು", color = MutedColor, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            placeholder = { Text("e.g. Pankaj Kumar", color = MutedColor) },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentOrange,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextColor,
                                unfocusedTextColor = TextColor,
                                cursorColor = AccentOrange),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // Roll Number
                    Column {
                        Text("Roll Number / ರೋಲ್ ನಂಬರ್", color = MutedColor, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = credential, onValueChange = { credential = it },
                            placeholder = { Text("e.g. 1OX23CS409", color = MutedColor) },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentOrange,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextColor,
                                unfocusedTextColor = TextColor,
                                cursorColor = AccentOrange),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // Class Dropdown
                    Column {
                        Text("Class / ತರಗತಿ", color = MutedColor, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Box {
                            Box(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BgColor)
                                    .border(1.dp,
                                        if (expanded) AccentOrange else BorderColor,
                                        RoundedCornerShape(10.dp))
                                    .clickable { expanded = true }
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        if (className.isEmpty()) "Select your class" else "Class $className",
                                        color = if (className.isEmpty()) MutedColor else TextColor,
                                        fontSize = 15.sp
                                    )
                                    Text("▼", color = MutedColor, fontSize = 14.sp)
                                }
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(CardColor)
                            ) {
                                classes.forEach { cls ->
                                    DropdownMenuItem(
                                        text = { Text("Class $cls", color = TextColor, fontSize = 15.sp) },
                                        onClick = { className = cls; expanded = false }
                                    )
                                }
                            }
                        }
                    }

                } else {
                    // Teacher Name
                    Column {
                        Text("Your Name / ನಿಮ್ಮ ಹೆಸರು", color = MutedColor, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            placeholder = { Text("e.g. Mrs. Lakshmi Devi", color = MutedColor) },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentOrange,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextColor,
                                unfocusedTextColor = TextColor,
                                cursorColor = AccentOrange),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // School PIN
                    Column {
                        Text("School PIN / ಶಾಲೆ ಪಿನ್", color = MutedColor, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = credential, onValueChange = { credential = it },
                            placeholder = { Text("e.g. ADMIN123", color = MutedColor) },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentOrange,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = TextColor,
                                unfocusedTextColor = TextColor,
                                cursorColor = AccentOrange),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
                // Error message
                if (error.isNotEmpty()) {
                    Text(error, color = AccentRed, fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }

                // Login Button
                Button(
                    onClick = {
                        error = ""
                        if (role == "student") {
                            when {
                                name.isBlank()       -> error = "Please enter your name"
                                credential.isBlank() -> error = "Please enter roll number"
                                className.isEmpty()  -> error = "Please select your class"
                                else -> onLogin(role, credential.trim(), name.trim(), className)
                            }
                        } else {
                            when {
                                name.isBlank()       -> error = "Please enter your name"
                                credential.isBlank() -> error = "Please enter school PIN"
                                else -> onLogin(role, credential.trim(), name.trim(), "Teacher")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                ) {
                    Text("Login / ಲಾಗಿನ್ →",
                        fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }

                Text(
                    if (role == "student") "Fill all fields to continue"
                    else "Teacher PIN: any value for demo",
                    color = MutedColor, fontSize = 11.sp,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}