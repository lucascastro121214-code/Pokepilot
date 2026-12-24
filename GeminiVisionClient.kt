package com.pokepilot.ai

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL

class GeminiVisionClient(private val apiKey: String) {

    /**
     * Aplica blackout preto na área do Kill Switch antes de enviar a imagem pra IA.
     */
    fun maskKillSwitch(source: Bitmap, killRect: Rect?): Bitmap {
        val copy = source.copy(Bitmap.Config.ARGB_8888, true)
        if (killRect != null) {
            val canvas = Canvas(copy)
            val paint = Paint().apply { color = Color.BLACK; style = Paint.Style.FILL }
            canvas.drawRect(killRect, paint)
        }
        return copy
    }

    /**
     * Envia a tela atual pro Gemini e recebe uma ação com sentido pro FireRed:
     * {"acao": "DIREITA", "motivo": "Caminho livre na Rota 1"}
     */
    fun decideNextMove(bitmap: Bitmap, model: String = "gemini-2.5-flash"): JSONObject? {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, stream)
        val base64Image = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)

        val prompt = """
            Você está jogando Pokémon FireRed (GBA). Analise a tela e escolha a MELHOR próxima ação lógica.
            Responda APENAS um JSON válido neste formato:
            {"acao": "CIMA|BAIXO|ESQUERDA|DIREITA|A|B|START|SELECT", "motivo": "explicação curta"}
            Regras:
            - Em diálogos ou batalhas, prefira A (ou navegue até Fight/ataque).
            - Em exploração, desvie de paredes/árvores e siga caminhos livres ou saídas.
        """.trimIndent()

        val parts = JSONArray().apply {
            put(JSONObject().put("text", prompt))
            put(
                JSONObject().put(
                    "inline_data",
                    JSONObject()
                        .put("mime_type", "image/jpeg")
                        .put("data", base64Image)
                )
            )
        }

        val body = JSONObject().put(
            "contents",
            JSONArray().put(JSONObject().put("parts", parts))
        )

        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
            connectTimeout = 8000
            readTimeout = 12000
        }

        conn.outputStream.use { it.write(body.toString().toByteArray()) }
        val responseText = conn.inputStream.bufferedReader().readText()
        val json = JSONObject(responseText)
        val text = json.getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
            .replace("```json", "")
            .replace("```", "")
            .trim()

        return JSONObject(text)
    }
}
