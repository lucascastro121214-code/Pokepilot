package com.pokepilot.ai

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent

class AiAccessibilityService : AccessibilityService() {

    companion object {
        var instance: AiAccessibilityService? = null
        var killSwitchRect: Rect? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Opcional: detectar qual app/emulador está aberto
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    /**
     * Executa um toque real na tela, DESCARTANDO qualquer coordenada
     * que caia dentro da área do Kill Switch.
     */
    fun tapAt(x: Float, y: Float, durationMs: Long = 80L): Boolean {
        val protected = killSwitchRect
        if (protected != null && protected.contains(x.toInt(), y.toInt())) {
            // Segurança absoluta: a IA nunca pode tocar no Kill Switch
            return false
        }

        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    /**
     * Mapeamento semântico para Pokémon FireRed (GBA).
     * As coordenadas são proporcionais à tela (0.0 a 1.0) e podem ser calibradas depois.
     */
    fun pressFireRedButton(action: String, screenW: Int, screenH: Int): Boolean {
        val (nx, ny) = when (action.uppercase()) {
            "CIMA" -> 0.18f to 0.68f
            "BAIXO" -> 0.18f to 0.86f
            "ESQUERDA" -> 0.08f to 0.77f
            "DIREITA" -> 0.28f to 0.77f
            "A" -> 0.86f to 0.76f
            "B" -> 0.72f to 0.84f
            "START" -> 0.56f to 0.90f
            "SELECT" -> 0.42f to 0.90f
            else -> return false
        }
        return tapAt(nx * screenW, ny * screenH, 100L)
    }
}
