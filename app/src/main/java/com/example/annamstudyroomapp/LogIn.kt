package com.example.annamstudyroomapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogIn(
    navigateBack: () -> Unit,
    networkService: NetworkService,
    changeMessage: (String) -> Unit = {},
    onClickEmail: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }

    // Thêm biến trạng thái Loading
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        changeMessage("Please enter your email to get your Token")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log In", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    // Chỉ cho phép Back khi không đang loading
                    IconButton(onClick = { if (!isLoading) navigateBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Authentication",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Your email") },
                modifier = Modifier.fillMaxWidth(),
                // Cải tiến UX cho nhập Email
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email, // Bàn phím hiện @
                    imeAction = ImeAction.Done
                ),
                enabled = !isLoading // Khóa nhập liệu khi đang gửi request
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    // Kiểm tra rỗng trước khi gửi
                    if (email.isNotBlank()) {
                        scope.launch {
                            isLoading = true // Bắt đầu loading
                            try {
                                val result = withContext(Dispatchers.IO) {
                                    // --- SỬA LỖI Ở ĐÂY ---
                                    // Đổi 'email =' thành 'credential =' để khớp với NetworkService
                                    networkService.generateToken(credential = UserCredential(email.trim()))
                                }
                                if (result.code == 200) {
                                    changeMessage("Token sent to your email!")
                                    onClickEmail(email)
                                } else {
                                    changeMessage("Failed: ${result.message}")
                                }
                            } catch (e: Exception) {
                                changeMessage("Connection Error: ${e.message}")
                            } finally {
                                isLoading = false // Kết thúc loading dù thành công hay thất bại
                            }
                        }
                    } else {
                        changeMessage("Email cannot be empty!")
                    }
                },
                // Vô hiệu hóa nút khi đang loading
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            ) {
                if (isLoading) {
                    // Hiển thị vòng tròn xoay xoay khi đang tải
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Get Token", fontSize = 16.sp)
                }
            }
        }
    }
}