package com.pokepilot.ai

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val title = TextView(this).apply {
            text = "PokePilot AI — Android Nativo"
            textSize = 20f
        }

        val apiInput = EditText(this).apply {
            hint = "Cole sua Gemini API Key aqui"
        }

        val btnOverlay = Button(this).apply {
            text = "1. Permitir Bolha Flutuante"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, "Permissão já concedida!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnAccessibility = Button(this).apply {
            text = "2. Ativar Acessibilidade (Dedos da IA)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnStartBubble = Button(this).apply {
            text = "3. Lançar Bolha Flutuante"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity, "Ative a permissão da bolha primeiro!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                startService(Intent(this@MainActivity, FloatingOverlayService::class.java))
                Toast.makeText(this@MainActivity, "Bolha ativada! Pode abrir o emulador do FireRed.", Toast.LENGTH_LONG).show()
                moveTaskToBack(true)
            }
        }

        root.addView(title)
        root.addView(apiInput)
        root.addView(btnOverlay)
        root.addView(btnAccessibility)
        root.addView(btnStartBubble)
        setContentView(root)
    }
}
