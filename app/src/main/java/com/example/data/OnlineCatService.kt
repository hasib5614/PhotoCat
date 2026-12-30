package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.util.concurrent.TimeUnit

class OnlineCatService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val moodTitles = listOf(
        "Velvet Whiskers",
        "Quiet Afternoon",
        "Sunlit Paws",
        "Garden Stroll",
        "Window Watcher",
        "Soft Purr Study",
        "Golden Whisker",
        "Cozy Curl"
    )

    suspend fun fetchFreshCats(limit: Int = 8): Result<List<CatPhoto>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("https://api.thecatapi.com/v1/images/search?limit=$limit&size=med")
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                val jsonArray = JSONArray(body)
                buildList {
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.optJSONObject(i) ?: continue
                        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                        val url = obj.optString("url").takeIf { it.startsWith("http") } ?: continue
                        val w = obj.optDouble("width", 4.0).toFloat().coerceAtLeast(1f)
                        val h = obj.optDouble("height", 4.0).toFloat().coerceAtLeast(1f)
                        val ratio = (w / h).coerceIn(0.68f, 1.55f)
                        add(
                            CatPhoto(
                                id = "web_$id",
                                title = moodTitles[i % moodTitles.size],
                                subtitle = "Fresh catch from web gallery",
                                source = PhotoSource.RemoteUrlSource(url),
                                category = CatCategory.ONLINE,
                                aspectRatio = ratio,
                                tags = listOf("online", "cat", "fresh", "gallery")
                            )
                        )
                    }
                }
            }
        }
    }
}
