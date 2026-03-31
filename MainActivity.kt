package com.example.projekt

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.widget.SwitchCompat
import androidx.activity.ComponentActivity
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedLanguage()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.strona_poczatkowa)

        val button1 = findViewById<Button>(R.id.button_login)
        button1.setOnClickListener {
            val intent1 = Intent(this, login_page::class.java)
            startActivity(intent1)
        }

        val button2 = findViewById<Button>(R.id.button_as_guest)
        button2.setOnClickListener {
            val intent_skrot = Intent(this, Stronaglowna::class.java)
            startActivity(intent_skrot)
        }

        val switch = findViewById<SwitchCompat>(R.id.switch_language)

        // ustaw stan przełącznika na podstawie zapisanego języka
        val currentLang = getSharedPreferences("settings", MODE_PRIVATE)
            .getString("language", "en")
        switch.isChecked = currentLang == "pl"

        switch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                updateLocale("pl")
            } else {
                updateLocale("en")
            }
        }
    }

    private fun updateLocale(languageCode: String) {
        // Zapisz nowy język
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        prefs.edit().putString("language", languageCode).apply()

        // Restart aktywności, język zostanie zastosowany przy starcie
        recreate()
    }

    private fun applySavedLanguage() {
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val languageCode = prefs.getString("language", "en") ?: "en"
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        baseContext.resources.updateConfiguration(config, baseContext.resources.displayMetrics)
    }
}
