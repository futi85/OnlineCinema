package com.onlinecinema.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.widget.ScrollView

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 13, 17)
    private val panel = Color.rgb(25, 27, 34)
    private val gold = Color.rgb(224, 180, 83)
    private val white = Color.WHITE
    private var language = "az"
    private lateinit var content: LinearLayout
    private lateinit var title: TextView
    private lateinit var subtitle: TextView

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
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(bg)
        }
        title = text("ONLINE CINEMA", 25f, gold, true)
        subtitle = text(if (language == "az") "Filmlər və seriallar bir məkanda" else "Фильмы и сериалы в одном месте", 15f, white)
        page.addView(title)
        page.addView(subtitle)

        val lang = button(if (language == "az") "AZ  |  RU" else "RU  |  AZ") {
            language = if (language == "az") "ru" else "az"
            showHome()
        }
        page.addView(lang)

        page.addView(text(if (language == "az") "Kəşf et" else "Открывайте", 21f, white, true))
        val items = if (language == "az")
            listOf("Filmlər", "Seriallar", "Axtarış", "Seçilmişlər")
        else listOf("Фильмы", "Сериалы", "Поиск", "Избранное")

        items.forEachIndexed { index, label ->
            page.addView(button(label) { showSection(index) })
        }

        page.addView(text(
            if (language == "az") "Tezliklə: film posterləri, reytinqlər və kataloq." 
            else "Скоро: постеры, рейтинги и каталог фильмов.",
            14f, Color.LTGRAY
        ))
        scroll.addView(page)
        setContentView(scroll)
    }

    private fun showSection(index: Int) {
        val az = language == "az"
        val labels = if (az) listOf("Filmlər", "Seriallar", "Axtarış", "Seçilmişlər")
                     else listOf("Фильмы", "Сериалы", "Поиск", "Избранное")
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(20, 28, 20, 20)
            setBackgroundColor(bg)
        }
        page.addView(text("ONLINE CINEMA", 22f, gold, true))
        page.addView(text(labels[index], 24f, white, true))
        page.addView(text(
            if (az) "Bu bölmə növbəti mərhələdə öz kataloqumuzla birləşdiriləcək."
            else "Этот раздел будет подключён к нашему каталогу на следующем этапе.",
            16f, Color.LTGRAY
        ))
        page.addView(button(if (az) "Ana səhifəyə qayıt" else "На главную") { showHome() })
        setContentView(page)
    }
}
