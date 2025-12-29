package com.example.annamstudyroomapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenScreen(
    email: String,
    changeMessage: (String) -> Unit,
    navigateToHome: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val appContext = context.applicationContext

    // Dùng remember để giữ trạng thái khi gõ
    var token by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        changeMessage("Please check your email and enter the token.")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Token Verification", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Blue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Enter Token for: $email",
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )

            OutlinedTextField(
                value = token,
                onValueChange = { token = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "tokenTextField" },
                label = { Text("Paste your token here") },
                // Token thường dài, để maxLines giúp nó tự xuống dòng nếu cần nhưng không chiếm quá nhiều chỗ
                maxLines = 5
            )

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .semantics { contentDescription = "Enter" },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                onClick = {
                    // 1. Kiểm tra rỗng trước
                    if (token.isBlank()) {
                        changeMessage("Token cannot be empty!")
                    } else {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                appContext.dataStore.edit { preferences ->
                                    // 2. CỰC KỲ QUAN TRỌNG: .trim() để xóa khoảng trắng thừa
                                    // Nếu không có trim(), copy-paste rất dễ bị lỗi 500
                                    preferences[EMAIL] = email.trim()
                                    preferences[TOKEN] = token.trim()
                                }
                            }
                            // Thông báo và chuyển trang
                            changeMessage("Token saved successfully!")
                            navigateToHome()
                        }
                    }
                })
            {
                Text("Verify & Enter", fontWeight = FontWeight.Bold)
            }
        }
    }
}