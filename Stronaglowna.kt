package com.example.projekt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.core.content.edit
import androidx.drawerlayout.widget.DrawerLayout

class Stronaglowna : ComponentActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ProduktyAdapter
    private var userId: Int = -1
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.strona_glowna)

        dbHelper = DatabaseHelper(this)

        // Pobieranie danych użytkownika z SharedPreferences
        val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val savedEmail = prefs.getString("email", null)

        if (savedEmail == null) {
            Toast.makeText(this, getString(R.string.nie_zalog), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        userId = dbHelper.getUserIdByEmail(savedEmail)
        if (userId == -1) {
            Toast.makeText(this, getString(R.string.nie_ma_uz), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recycler)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ProduktyAdapter(
            dbHelper.getProduktyByUserId(userId).toMutableList(),
            dbHelper,
            userId
        ) {
            adapter.updateData(dbHelper.getProduktyByUserId(userId))
        }

        recyclerView.adapter = adapter

        // Przyciski
        val button = findViewById<ImageButton>(R.id.btn_add)
        button.setOnClickListener {
            val scaleDownUp = AnimationUtils.loadAnimation(this, R.anim.scale)
            button.startAnimation(scaleDownUp)

            val dialogView = layoutInflater.inflate(R.layout.popup_add_product, null)
            val alertDialog = MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create()

            val editNazwa = dialogView.findViewById<EditText>(R.id.edit_nazwa)
            val editIlosc = dialogView.findViewById<EditText>(R.id.edit_ilosc)

            dialogView.findViewById<Button>(R.id.btn_zapisz).setOnClickListener {
                val nazwa = editNazwa.text.toString().trim()
                val iloscText = editIlosc.text.toString().trim()

                if (nazwa.isEmpty() || iloscText.isEmpty()) {
                    Toast.makeText(this, getString(R.string.uzupelnij), Toast.LENGTH_SHORT).show()
                } else {
                    val ilosc = iloscText.toInt()
                    dbHelper.dodajProdukt(userId, nazwa, ilosc)
                    alertDialog.dismiss()
                    adapter.updateData(dbHelper.getProduktyByUserId(userId))
                }
            }

            alertDialog.show()
        }

        // Obsługa przycisku wylogowania
        val buttonLogout = findViewById<ImageButton>(R.id.logout)
        buttonLogout.setOnClickListener {
            prefs.edit { clear() }
            startActivity(Intent(this, login_page::class.java))
            finish()
            Toast.makeText(this, getString(R.string.lo_out), Toast.LENGTH_SHORT).show()
        }

        // Inicjalizacja DrawerLayout i przycisku menu
        drawerLayout = findViewById(R.id.drawer_layout)
        val menuButton = findViewById<ImageButton>(R.id.menuboczne)
        val drawerRecyclerView = findViewById<RecyclerView>(R.id.drawer_recycler_view)

        menuButton.setOnClickListener {
            // Otwarcie lub zamknięcie menu
            if (drawerLayout.isDrawerOpen(androidx.core.view.GravityCompat.START)) {
                drawerLayout.closeDrawer(androidx.core.view.GravityCompat.START)
            } else {
                drawerLayout.openDrawer(androidx.core.view.GravityCompat.START)
            }
        }

        val drawerItems = listOf(
            DrawerItem("Lista Zakupów"),
            DrawerItem("Skaner QR")
        )

        val adapter = DrawerAdapter(drawerItems) { item ->
            when (item.name) {
                "Lista Zakupów" -> {Toast.makeText(this, getString(R.string.powiadomienie_jesteś), Toast.LENGTH_SHORT).show()}

                "Skaner QR" -> {
                    startActivity(Intent(this, QrScannerActivity::class.java))
                }
            }
            drawerLayout.closeDrawer(androidx.core.view.GravityCompat.START)
        }

        drawerRecyclerView.layoutManager = LinearLayoutManager(this)
        drawerRecyclerView.adapter = adapter
    }
}
