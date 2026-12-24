package com.pokepilot.ai

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView

class FloatingOverlayService : Service() {

    private lateinit var wm: WindowManager
    private var bubbleView: TextView? = null
    private var shieldView: View? = null
    private var killBtn: Button? = null
    private var isAiRunning = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showFloatingBubble()
    }

    private fun showFloatingBubble() {
        val bubble = TextView(this).apply {
            text = "AI"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0EA5E9"))
            setPadding(28, 28, 28, 28)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24
            y = 320
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        bubble.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (touchX - event.rawX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (kotlin.math.abs(dx) > 10 || kotlin.math.abs(dy) > 10) moved = true
                    params.x = initialX + dx
                    params.y = initialY + dy
                    wm.updateViewLayout(bubble, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        // Ao clicar na bolha: ELA SOME e entra o Kill Switch + trava transparente
                        activateAiMode()
                    }
                    true
                }
                else -> false
            }
        }

        bubbleView = bubble
        wm.addView(bubble, params)
    }

    private fun activateAiMode() {
        if (isAiRunning) return
        isAiRunning = true

        // 1. Remove a bolha flutuante após ativar
        bubbleView?.let { wm.removeView(it) }
        bubbleView = null

        // 2. Camada 100% transparente (sem embaçar!) que bloqueia toques físicos
        val shield = View(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
        }
        val shieldParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        shieldView = shield
        wm.addView(shield, shieldParams)

        // 3. Kill Switch vermelho fixo na base (único botão clicável)
        val kill = Button(this).apply {
            text = "■ KILL SWITCH — DESLIGAR IA"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#DC2626"))
            setOnClickListener { deactivateAiMode() }
        }
        val killParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM
            y = 40
        }
        killBtn = kill
        wm.addView(kill, killParams)

        kill.post {
            val loc = IntArray(2)
            kill.getLocationOnScreen(loc)
            AiAccessibilityService.killSwitchRect = Rect(
                loc[0], loc[1], loc[0] + kill.width, loc[1] + kill.height
            )
        }
    }

    private fun deactivateAiMode() {
        isAiRunning = false
        handler.removeCallbacksAndMessages(null)
        AiAccessibilityService.killSwitchRect = null

        killBtn?.let { wm.removeView(it) }
        killBtn = null
        shieldView?.let { wm.removeView(it) }
        shieldView = null

        // Volta a bolha pra próxima sessão
        showFloatingBubble()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        bubbleView?.let { wm.removeView(it) }
        shieldView?.let { wm.removeView(it) }
        killBtn?.let { wm.removeView(it) }
    }
}
