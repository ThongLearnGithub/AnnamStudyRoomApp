package com.example.annamstudyroomapp

import retrofit2.http.Body
import retrofit2.http.POST // Đổi từ PUT sang POST
import retrofit2.http.Url

interface NetworkService {
    // Thường Login/Generate Token dùng POST
    @POST
    suspend fun generateToken(
        @Url url: String = "https://egsbwqh7kildllpkijk6nt4soq0wlgpe.lambda-url.ap-southeast-1.on.aws/",
        @Body credential: UserCredential // Đổi tên biến cho rõ nghĩa (không ảnh hưởng logic)
    ): Response

    // Generate Audio cũng thường dùng POST vì gửi dữ liệu lên để xử lý
    @POST
    suspend fun generateAudio(
        @Url url: String = "https://ityqwv3rx5vifjpyufgnpkv5te0ibrcx.lambda-url.ap-southeast-1.on.aws/",
        @Body data: AudioCredential // Đổi tên biến thành data hoặc body
    ): Response
}