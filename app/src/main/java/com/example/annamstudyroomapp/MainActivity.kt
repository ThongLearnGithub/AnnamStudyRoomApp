package com.example.annamstudyroomapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.navigation.compose.rememberNavController
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor // Dòng này sẽ hết lỗi sau khi Sync Gradle
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val Context.dataStore by preferencesDataStore(name = "user_credentials")
val TOKEN = stringPreferencesKey("token")
val EMAIL = stringPreferencesKey("email")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnNamStudyRoomTheme {
                val navController = rememberNavController()
                val appContext = applicationContext

                // Khởi tạo Database
                val db = AppDatabase.getDatabase(appContext)
                val flashCardDao = db.flashCardDao()

                // --- CẤU HÌNH LOGGING ---
                // 1. Tạo bộ logging
                val logging = HttpLoggingInterceptor()
                // Xem toàn bộ nội dung body (request gửi đi và response nhận về)
                logging.setLevel(HttpLoggingInterceptor.Level.BODY)

                // 2. Gắn Logging vào OkHttpClient
                val sharedOkHttpClient = OkHttpClient.Builder()
                    .addInterceptor(logging) // Gắn bộ lọc log vào đây
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()

                // --- CẤU HÌNH RETROFIT ---
                val retrofit: Retrofit = Retrofit.Builder()
                    .baseUrl("https://placeholder.com/")
                    .client(sharedOkHttpClient) // Sử dụng Client đã có logging
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

                val networkService = retrofit.create(NetworkService::class.java)

                // --- CHẠY APP ---
                AnNamStudyRoomApp(
                    navController = navController,
                    flashCardDao = flashCardDao,
                    networkService = networkService
                )
            }
        }
    }
}

@Composable
fun AnNamStudyRoomTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}