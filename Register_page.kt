package com.example.projekt

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.text.InputType
import android.widget.EditText
import android.widget.ImageButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.activity.ComponentActivity
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.projekt.ui.theme.ProjektTheme
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate


class Register_page : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.register_page)

        val button_back = findViewById<ImageButton>(R.id.btn_back_reg)
        button_back.setOnClickListener{
            val intent_back = Intent (this, login_page::class.java)
            startActivity(intent_back)
        }

        val emailRej = findViewById<EditText>(R.id.rej_email)
        val hasloRej = findViewById<EditText>(R.id.rej_haslo)
        val powtorzRej = findViewById<EditText>(R.id.rej_haslopowtorz)
        val buttonReg = findViewById<Button>(R.id.button_zarejstruj)

        buttonReg.setOnClickListener {
            val email = emailRej.text.toString().trim()
            val haslo = hasloRej.text.toString().trim()
            val powtorz = powtorzRej.text.toString().trim()

            if (email.isNotEmpty() && email.contains("@") && haslo == powtorz && haslo.length >= 6) {
                val myDB = DatabaseHelper(this)
                myDB.rejestracja(email, haslo)
            } else {
                when {
                    email.isEmpty() -> Toast.makeText(this, getString(R.string.error_email_empty), Toast.LENGTH_SHORT).show()
                    !email.contains("@") -> Toast.makeText(this, getString(R.string.error_email_invalid), Toast.LENGTH_SHORT).show()
                    haslo != powtorz -> Toast.makeText(this, getString(R.string.error_password_mismatch), Toast.LENGTH_SHORT).show()
                    haslo.length < 6 -> Toast.makeText(this, getString(R.string.error_password_too_short), Toast.LENGTH_SHORT).show()
                    else -> Toast.makeText(this, getString(R.string.error_check_registration_data), Toast.LENGTH_SHORT).show()
                }
            }

        }

    }



}
