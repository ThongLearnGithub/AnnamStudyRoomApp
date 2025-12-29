package com.example.annamstudyroomapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCardScreen(
    navigateBack: () -> Unit,
    changeMessage: (String) -> Unit = {},
    englishOld: String,
    vietnameseOld: String,
    getFlashcardByPair: suspend (String, String) -> FlashCard?,
    updateFlashcardByPair: suspend (String, String, String, String) -> Unit
) {
    var card by remember { mutableStateOf<FlashCard?>(null) }
    val scope = rememberCoroutineScope()

    // Sử dụng rememberSaveable sẽ tốt hơn nếu xoay màn hình, nhưng remember tạm thời vẫn ổn
    var englishText by remember { mutableStateOf("") }
    var vietnameseText by remember { mutableStateOf("") }

    // Biến để kiểm tra xem đã load xong dữ liệu chưa (tránh hiện form rỗng trước khi data về)
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        changeMessage("Welcome to Edit Card Page")
    }

    LaunchedEffect(englishOld, vietnameseOld) {
        val loaded = getFlashcardByPair(englishOld, vietnameseOld)
        card = loaded
        if (loaded != null) {
            englishText = loaded.englishCard ?: ""
            vietnameseText = loaded.vietnameseCard ?: ""
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Card", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navigateBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Blue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        // SỬA LỖI 1: Đưa kiểm tra null vào trong Scaffold để luôn hiện TopBar
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading card data...")
            }
        } else if (card == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Card not found!")
            }
        } else {
            // Hiển thị Form khi đã có dữ liệu
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Update Flashcard",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                OutlinedTextField(
                    value = englishText,
                    onValueChange = { englishText = it },
                    enabled = true,
                    // SỬA LỖI 3: Dùng text cứng để tránh lỗi nếu chưa khai báo trong strings.xml
                    label = { Text("English Word") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter text") }
                )

                OutlinedTextField(
                    value = vietnameseText,
                    onValueChange = { vietnameseText = it },
                    enabled = true,
                    label = { Text("Vietnamese Word") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter text") }
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        // SỬA LỖI 2: Kiểm tra rỗng trước khi update
                        if (englishText.isNotBlank() && vietnameseText.isNotBlank()) {
                            scope.launch {
                                updateFlashcardByPair(
                                    englishOld,
                                    vietnameseOld,
                                    englishText.trim(),
                                    vietnameseText.trim()
                                )
                                changeMessage("Card updated successfully")
                                navigateBack()
                            }
                        } else {
                            changeMessage("Fields cannot be empty")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Blue
                    )
                ) {
                    Text("Update", fontSize = 16.sp)
                }
            }
        }
    }
}