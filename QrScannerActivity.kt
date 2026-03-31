package com.example.projekt

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.core.view.GravityCompat
import android.view.animation.AnimationUtils
import androidx.core.content.edit
import com.google.zxing.ResultPoint

class QrScannerActivity : ComponentActivity() {

    private lateinit var barcodeView: DecoratedBarcodeView
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_scanner)

        // Inicjalizacja barcodeView
        barcodeView = findViewById(R.id.barcode_scanner)

        // Obsługa skanowania QR
        barcodeView.decodeContinuous(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult?) {
                result?.text?.let { qrText ->
                    // Wyświetlanie zeskanowanego kodu QR
                    Toast.makeText(this@QrScannerActivity, "Zeskanowano: $qrText", Toast.LENGTH_LONG).show()

                    // Jeśli zeskanowany tekst to URL, otwieramy go w przeglądarce
                    if (qrText.startsWith("http://") || qrText.startsWith("https://")) {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(qrText))
                        startActivity(intent)
                    }
                }
            }

            override fun possibleResultPoints(resultPoints: MutableList<ResultPoint>?) {
                // Możesz dodać logikę, jeśli potrzebujesz
            }
        })

        // Obsługa przycisku wylogowania
        val prefs = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
        val buttonLogout = findViewById<ImageButton>(R.id.logout)
        buttonLogout.setOnClickListener {
            prefs.edit { clear() }
            startActivity(Intent(this, login_page::class.java))  // Popraw nazwę aktywności logowania
            finish()
            Toast.makeText(this, getString(R.string.lo_out), Toast.LENGTH_SHORT).show()
        }

        // Inicjalizacja DrawerLayout i przycisku menu
        drawerLayout = findViewById(R.id.drawer_layout)  // Upewnij się, że masz "drawer_layout" w XML
        val menuButton = findViewById<ImageButton>(R.id.menuboczne)  // Przycisk otwierania menu
        val drawerRecyclerView = findViewById<RecyclerView>(R.id.drawer_recycler_view)

        // Obsługa otwierania/zamykania bocznego menu
        menuButton.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        // Przygotowanie danych do RecyclerView (elementy bocznego menu)
        val drawerItems = listOf(
            DrawerItem("Lista Zakupów"),
            DrawerItem("Skaner QR")
        )

        // Adapter dla bocznego menu
        val adapter = DrawerAdapter(drawerItems) { item ->
            when (item.name) {
                "Lista Zakupów" -> {
                    startActivity(Intent(this, Stronaglowna::class.java))  // Zaktualizuj nazwę aktywności
                }
                "Skaner QR" -> {
                    Toast.makeText(this, getString(R.string.powiadomienie_jesteś), Toast.LENGTH_SHORT).show()
                }
            }
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        // Ustawienie adaptera w RecyclerView
        drawerRecyclerView.layoutManager = LinearLayoutManager(this)
        drawerRecyclerView.adapter = adapter
    }

    // Metody cyklu życia aktywności do zarządzania skanerem QR
    override fun onResume() {
        super.onResume()
        barcodeView.resume()  // Wznawiamy skanowanie QR
    }

    override fun onPause() {
        super.onPause()
        barcodeView.pause()  // Wstrzymujemy skanowanie QR
    }
}
