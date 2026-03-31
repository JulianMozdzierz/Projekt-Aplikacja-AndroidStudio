package com.example.projekt

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import androidx.activity.ComponentActivity
import android.widget.Toast
import android.content.Context
import android.util.Log


class login_page : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_page)


        val button_back = findViewById<ImageButton>(R.id.btn_back)
        button_back.setOnClickListener{
            val intent_back = Intent (this, MainActivity::class.java)
            startActivity(intent_back)
        }

        val button_reg = findViewById<Button>(R.id.btn_reg)
        button_reg.setOnClickListener{
            val intent_reg = Intent (this, Register_page::class.java)
            startActivity(intent_reg)
        }

        val button_log = findViewById<Button>(R.id.button_dalej)
        val wprowadzoneEmail = findViewById<EditText>(R.id.wpr_email)
        val wprowadzoneHaslo = findViewById<EditText>(R.id.wpr_haslo)

        button_log.setOnClickListener{

            val email = wprowadzoneEmail.text.toString().trim()
            val haslo = wprowadzoneHaslo.text.toString().trim()
            val db = DatabaseHelper(this)
            val wynik = db.logowanie(email, haslo)

            // Pobieranie e-maila z SharedPreference
            val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
            prefs.edit().putString("email", email).apply()
            val savedEmail = prefs.getString("email", null)
            Log.d("Stronaglowna", "Saved email: $savedEmail")

            if(wynik) {
                val intent_log = Intent(this, Stronaglowna::class.java)
                startActivity(intent_log)
                val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
                val editor = prefs.edit()
                editor.putString("email", email)
                editor.apply()
                Toast.makeText(this, getString(R.string.lo_in), Toast.LENGTH_SHORT).show();
            }
            else{
                Toast.makeText(this, getString(R.string.zle), Toast.LENGTH_SHORT).show();
            }
        }


        val checkbox1 = findViewById<CheckBox>(R.id.checkBoxShowPassword)
        checkbox1.setOnClickListener{
            val haslo = findViewById<EditText>(R.id.wpr_haslo)
            if (checkbox1.isChecked) {
                haslo.inputType = InputType.TYPE_CLASS_TEXT
            } else {
                haslo.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            haslo.setSelection(haslo.text.length)
        }

    }
}


