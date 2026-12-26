package com.onlinecinema.app

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.BitmapFactory
import android.view.Gravity
import android.widget.*
import java.net.URL
import java.net.HttpURLConnection
import org.json.JSONObject

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 13, 17)
    private val panel = Color.rgb(25, 27, 34)
    private val gold = Color.rgb(224, 180, 83)
    private val white = Color.WHITE
    private var language = "az"
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(8, 8, 8, 8)
        }
    }

    private fun button(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(white)
            setBackgroundColor(panel)
            setOnClickListener { action() }
        }
    }

    private fun showHome() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(bg)
        }

        page.addView(text("ONLINE CINEMA", 25f, gold, true))
        page.addView(text(
            if (language == "az") "Filmlər və seriallar bir məkanda"
            else "Фильмы и сериалы в одном месте", 15f, white
        ))

        page.addView(button("AZ  |  RU") {
            language = if (language == "az") "ru" else "az"
            showHome()
        })

        page.addView(text(if (language == "az") "Kəşf et" else "Открывайте", 21f, white, true))

        val items = if (language == "az")
            listOf("Filmlər", "Seriallar", "Axtarış", "Seçilmişlər")
        else listOf("Фильмы", "Сериалы", "Поиск", "Избранное")

        items.forEachIndexed { index, label ->
            page.addView(button(label) {
                if (index == 0) showCatalog("movie")
                else if (index == 1) showCatalog("tv")
                else showSection(index)
            })
        }

        val scroll = ScrollView(this)
        scroll.addView(page)
        setContentView(scroll)
    }

    private fun showCatalog(type: String) {
        val isMovie = type == "movie"

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 20, 16, 20)
            setBackgroundColor(bg)
        }

        page.addView(text("ONLINE CINEMA", 23f, gold, true))
        page.addView(text(
            if (language == "az") {
                if (isMovie) "Populyar filmlər" else "Populyar seriallar"
            } else {
                if (isMovie) "Популярные фильмы" else "Популярные сериалы"
            }, 22f, white, true
        ))

        page.addView(button(if (language == "az") "Ana səhifə" else "Главная") {
            showHome()
        })

        val status = text(
            if (language == "az") "Məlumatlar yüklənir..."
            else "Загрузка...",
            15f, Color.LTGRAY
        )
        page.addView(status)

        val scroll = ScrollView(this)
        scroll.addView(page)
        setContentView(scroll)

        Thread {
            try {
                val key = BuildConfig.TMDB_API_KEY
                if (key.isBlank()) throw Exception("TMDB API açarı tapılmadı")

                val category = if (isMovie) "movie" else "tv"
                val langCode = if (language == "az") "en-US" else "ru-RU"
                val address = "https://api.themoviedb.org/3/$category/popular?api_key=$key&language=$langCode"

                val connection = URL(address).openConnection() as HttpURLConnection
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val results = JSONObject(response).getJSONArray("results")

                handler.post { status.text = "" }

                for (i in 0 until results.length()) {
                    val item = results.getJSONObject(i)
                    val name = item.optString(if (isMovie) "title" else "name", "Adsız")
                    val overview = item.optString("overview", "")
                    val rating = item.optDouble("vote_average", 0.0)
                    val poster = item.optString("poster_path", "")

                    val bitmap = if (poster.isNotBlank() && poster != "null") {
                        try {
                            val imageConnection = URL("https://image.tmdb.org/t/p/w342$poster")
                                .openConnection() as HttpURLConnection
                            imageConnection.connectTimeout = 10000
                            imageConnection.readTimeout = 10000
                            val image = BitmapFactory.decodeStream(imageConnection.inputStream)
                            imageConnection.disconnect()
                            image
                        } catch (e: Exception) {
                            null
                        }
                    } else null

                    handler.post {
                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            setPadding(8, 12, 8, 12)
                            setBackgroundColor(panel)
                        }

                        val posterView = ImageView(this).apply {
                            layoutParams = LinearLayout.LayoutParams(110, 155)
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            if (bitmap != null) setImageBitmap(bitmap)
                        }
                        row.addView(posterView)

                        val details = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(12, 4, 4, 4)
                        }

                        details.addView(text(name, 17f, gold, true))
                        details.addView(text("★ %.1f".format(rating), 14f, gold))
                        details.addView(text(overview, 13f, white))

                        row.addView(details, LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                        ))

                        page.addView(row)
                    }
                }
            } catch (e: Exception) {
                handler.post {
                    status.text = if (language == "az")
                        "Məlumat yüklənmədi: ${e.message}"
                    else "Ошибка загрузки: ${e.message}"
                }
            }
        }.start()
    }

    private fun showSection(index: Int) {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(20, 28, 20, 20)
            setBackgroundColor(bg)
        }

        val label = if (language == "az")
            if (index == 2) "Axtarış" else "Seçilmişlər"
        else if (index == 2) "Поиск" else "Избранное"

        page.addView(text("ONLINE CINEMA", 22f, gold, true))
        page.addView(text(label, 24f, white, true))
        page.addView(text(
            if (language == "az") "Bu bölmə növbəti mərhələdə hazırlanacaq."
            else "Этот раздел будет добавлен на следующем этапе.",
            16f, Color.LTGRAY
        ))
        page.addView(button(if (language == "az") "Ana səhifəyə qayıt" else "На главную") {
            showHome()
        })
        setContentView(page)
    }
}
