package com.example.annamstudyroomapp

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun FlashCardList(
    flashCards: List<FlashCard>,
    editItem: (FlashCard) -> Unit,
    selectedItem: (FlashCard) -> Unit,
    onDelete: (FlashCard) -> Unit
) {
    LazyColumn(
        modifier = Modifier.padding(top = 8.dp)
    ) {
        items(
            items = flashCards,
            key = { flashCard -> flashCard.uid } // Sử dụng UID làm key để tối ưu hiệu năng
        ) { flashCard ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(width = 1.dp, color = Color.LightGray, shape = MaterialTheme.shapes.small)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Phần hiển thị nội dung thẻ (Click để xem chi tiết)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedItem(flashCard) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        // Nếu bạn đã sửa FlashCard không null thì bỏ .orEmpty(), nếu chưa thì giữ nguyên
                        text = flashCard.englishCard,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " = ",
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Text(
                        text = flashCard.vietnameseCard,
                        color = Color.Gray
                    )
                }

                // Phần nút Edit và Delete
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { editItem(flashCard) }
                            .padding(4.dp),
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    )

                    Text(
                        text = "Delete",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onDelete(flashCard) }
                            .padding(4.dp),
                        color = MaterialTheme.colorScheme.error,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCardPage(
    navigateBack: () -> Unit,
    changeMessage: (String) -> Unit = {},
    getAllFlashCards: suspend () -> List<FlashCard>,
    searchFlashcardByPair: suspend (String, String) -> List<FlashCard>,
    deleteFlashcardByPair: suspend (FlashCard) -> Unit,
    onEditCard: (FlashCard) -> Unit,
    onSelectedCard: (FlashCard) -> Unit
) {
    var flashCards: List<FlashCard> by remember { mutableStateOf(emptyList()) }
    var enText by rememberSaveable { mutableStateOf("") }
    var vnText by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // Hàm update list dựa trên text nhập vào
    val updateCardList = {
        scope.launch {
            // Nếu cả 2 ô trống thì load tất cả, ngược lại thì tìm kiếm
            if (enText.isBlank() && vnText.isBlank()) {
                flashCards = getAllFlashCards()
            } else {
                flashCards = searchFlashcardByPair(enText.trim(), vnText.trim())
            }
        }
    }

    LaunchedEffect(Unit) {
        flashCards = getAllFlashCards()
        changeMessage("Enter text to search cards")
    }

    // Mỗi khi text thay đổi thì tự động tìm kiếm
    LaunchedEffect(enText, vnText) {
        updateCardList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Cards", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- THÊM PHẦN NHẬP TÌM KIẾM ---
            OutlinedTextField(
                value = enText,
                onValueChange = { enText = it },
                label = { Text("Search English") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = vnText,
                onValueChange = { vnText = it },
                label = { Text("Search Vietnamese") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            // -------------------------------

            // Danh sách hiển thị kết quả
            FlashCardList(
                flashCards = flashCards,
                selectedItem = onSelectedCard,
                editItem = onEditCard,
                onDelete = { card ->
                    scope.launch {
                        deleteFlashcardByPair(card)
                        // Load lại danh sách sau khi xóa
                        updateCardList()
                        changeMessage("Card deleted")
                    }
                }
            )
        }
    }
}