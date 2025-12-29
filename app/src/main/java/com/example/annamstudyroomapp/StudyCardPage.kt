package com.example.annamstudyroomapp

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.datastore.preferences.core.Preferences
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import android.util.Base64

fun saveAudioToInternalStorage(context: Context, audioData: ByteArray, filename: String) {
    val file = File(context.filesDir, filename)
    FileOutputStream(file).use { fos ->
        fos.write(audioData)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyCardPage(
    navigateBack: () -> Unit,
    getRandomLesson: suspend (Int) -> List<FlashCard>,
    changeMessage: (String) -> Unit = {},
    networkService: NetworkService
) {
    // List flashcards
    var lessonCards by remember { mutableStateOf<List<FlashCard>>(emptyList()) }

    // Index of the current flashcard (SỬA LỖI: Mặc định là 0, không phải 1)
    var currentIndex by remember { mutableIntStateOf(0) }

    var showEnglish by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val appContext = context.applicationContext

    // Trạng thái file âm thanh hiện tại
    var audioFileName by remember { mutableStateOf("") }
    var isAudioReady by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // --- SỬA LỖI EXO PLAYER: Khởi tạo 1 lần duy nhất ---
    val exoPlayer = remember { ExoPlayer.Builder(context).build() }

    // Tự động giải phóng Player khi thoát màn hình để tránh Memory Leak
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    // 1. Load danh sách bài học
    LaunchedEffect(Unit) {
        changeMessage("Welcome to Study Card Page")
        try {
            val cards = getRandomLesson(5) // Lấy 5 thẻ ngẫu nhiên
            lessonCards = cards
            if (cards.isEmpty()) {
                changeMessage("There are no flash cards in your database.")
            } else {
                currentIndex = 0 // Reset về 0
                showEnglish = true
                changeMessage("New lesson generated with ${cards.size} cards.")
            }
        } catch (e: Exception) {
            changeMessage("Unexpected error while generating lesson: ${e.message}.")
        }
    }

    // 2. Logic tải Audio khi chuyển thẻ (currentIndex thay đổi)
    LaunchedEffect(currentIndex, lessonCards) {
        if (lessonCards.isNotEmpty() && currentIndex < lessonCards.size) {
            val word = lessonCards[currentIndex].vietnameseCard.trim()
            // Tạo tên file an toàn (bỏ dấu cách để tránh lỗi file hệ thống)
            val safeFileName = "audio_${word.replace(" ", "_")}.mp3"
            audioFileName = safeFileName

            // Kiểm tra file đã có trong máy chưa
            val file = File(context.filesDir, safeFileName)
            if (file.exists()) {
                isAudioReady = true
                changeMessage("Audio loaded from cache.")
            } else {
                isAudioReady = false // Disable nút Play trong khi tải
                val preferencesFlow: Flow<Preferences> = appContext.dataStore.data
                val preferences = preferencesFlow.first()
                val email = preferences[EMAIL] ?: ""
                val token = preferences[TOKEN] ?: ""

                if (email.isNotBlank() && token.isNotBlank()) {
                    scope.launch {
                        try {
                            changeMessage("Downloading audio...")
                            val result = withContext(Dispatchers.IO) {
                                // Gọi API (Lưu ý: bỏ tên biến 'email=' để tránh lỗi nếu interface đã đổi tên)
                                networkService.generateAudio(
                                    data = AudioCredential(word, email, token)
                                )
                            }
                            if (result.code == 200) {
                                val audioData: ByteArray = Base64.decode(result.message, Base64.DEFAULT)
                                saveAudioToInternalStorage(context, audioData, safeFileName)
                                isAudioReady = true
                                changeMessage("Audio downloaded successfully.")
                            } else {
                                changeMessage("Server Error: ${result.message}")
                            }
                        } catch (e: Exception) {
                            changeMessage("Network Error: ${e.message}")
                        }
                    }
                } else {
                    changeMessage("Please Log In first to hear audio.")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Card", fontWeight = FontWeight.Bold) },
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
            Spacer(modifier = Modifier.weight(1f))

            if (lessonCards.isNotEmpty() && currentIndex < lessonCards.size) {
                val currentCard = lessonCards[currentIndex]

                val textToShow = if (showEnglish) currentCard.englishCard else currentCard.vietnameseCard

                // Hiển thị nội dung thẻ
                OutlinedButton(
                    onClick = { showEnglish = !showEnglish },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = textToShow,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                // Chỉ hiện nút Play và Next khi ở mặt Tiếng Việt (hoặc tùy logic bạn muốn)
                if (!showEnglish) {

                    // Nút Play
                    Button(
                        onClick = {
                            val file = File(context.filesDir, audioFileName)
                            if (file.exists()) {
                                // Setup Player và chạy
                                val mediaItem = MediaItem.fromUri(file.toUri())
                                exoPlayer.setMediaItem(mediaItem)
                                exoPlayer.prepare()
                                exoPlayer.play()
                            } else {
                                changeMessage("Audio file not found yet.")
                            }
                        },
                        // Disable nút Play nếu file chưa tải xong
                        enabled = isAudioReady,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Blue)
                    ) {
                        Text(if (isAudioReady) "Play Audio" else "Loading Audio...", fontSize = 16.sp)
                    }

                    // Nút Next
                    Button(
                        onClick = {
                            // Logic Next bài
                            if (currentIndex < lessonCards.size - 1) {
                                currentIndex++
                            } else {
                                // Nếu hết bài thì quay lại từ đầu và xáo trộn lại
                                lessonCards = lessonCards.shuffled()
                                currentIndex = 0
                                changeMessage("Lesson restarted and shuffled.")
                            }
                            showEnglish = true // Reset về mặt tiếng Anh
                            // Dừng player nếu đang phát bài cũ
                            exoPlayer.stop()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Blue)
                    ) {
                        Text("Next Card", fontSize = 16.sp)
                    }
                }
            } else {
                Text("Loading cards or Empty list...")
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}