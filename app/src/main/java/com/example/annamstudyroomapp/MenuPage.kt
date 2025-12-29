package com.example.annamstudyroomapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPage(
    studyCardRoute: () -> Unit,
    addCardRoute: () -> Unit,
    searchCardRoute: () -> Unit,
    loginRoute: () -> Unit,
    changeMessage: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val appContext = LocalContext.current

    // SỬA LỖI 1: Đưa thông báo vào trong LaunchedEffect để chỉ chạy 1 lần
    LaunchedEffect(Unit) {
        changeMessage("Welcome to An Nam Study Room App")

        withContext(Dispatchers.IO) {
            // Kiểm tra xem đã đăng nhập chưa để hiển thị email chào mừng
            val preferencesFlow: Flow<Preferences> = appContext.dataStore.data
            val preferences = preferencesFlow.first()
            val emailValue = preferences[EMAIL] ?: ""

            if (emailValue.isNotBlank()) {
                withContext(Dispatchers.Main) {
                    changeMessage("Hello, $emailValue")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("An Nam Study Room", fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Blue,
                    titleContentColor = Color.White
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
                text = "Welcome to Your Study Room",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 32.dp)
            )

            MenuCard(
                title = "Study Cards",
                description = "Review your flashcards",
                icon = Icons.Default.Menu,
                onClick = { studyCardRoute() }
            )

            MenuCard(
                title = "Add New Card",
                description = "Create a new flashcard",
                icon = Icons.Default.Add,
                onClick = { addCardRoute() }
            )

            MenuCard(
                title = "Search Card",
                description = "Search your flashcards",
                icon = Icons.Default.Search,
                onClick = { searchCardRoute() }
            )

            MenuCard(
                title = "Log In",
                description = "Get your token here",
                // SỬA LỖI 2: Đổi Icon cho đúng ngữ cảnh
                icon = Icons.Default.AccountCircle,
                onClick = { loginRoute() }
            )

            MenuCard(
                title = "Log Out",
                description = "Clear current session",
                // SỬA LỖI 2: Đổi Icon thoát
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                onClick = {
                    scope.launch {
                        appContext.dataStore.edit { preferences ->
                            preferences.remove(EMAIL)
                            preferences.remove(TOKEN)
                        }
                        // SỬA LỖI 3: Thông báo rõ ràng sau khi logout
                        changeMessage("Logged out successfully!")
                    }
                }
            )
        }
    }
}

@Composable
fun MenuCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(300.dp)
            .height(80.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Blue
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = Color.White
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (description.isNotEmpty()) {
                    Text(
                        text = description,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f) // Làm mờ text phụ chút cho đẹp
                    )
                }
            }
        }
    }
}