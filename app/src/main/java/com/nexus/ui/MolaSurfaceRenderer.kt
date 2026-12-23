package com.nexus.drive.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.graphics.Typeface
import android.view.Surface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Render UI ala Andro Mola terus ke Surface (Android Auto Car App SurfaceCallback).
 * Ini yang bagi pengalaman skrin penuh dalam kereta/DHU.
 */
class MolaSurfaceRenderer(private val context: Context) {

    private val bg = Color.parseColor("#0A0A0F")
    private val surface = Color.parseColor("#1A1518")
    private val card = Color.parseColor("#231A1C")
    private val accent = Color.parseColor("#FF4D5A")
    private val accent2 = Color.parseColor("#FF7A45")
    private val text = Color.parseColor("#F2F2F2")
    private val muted = Color.parseColor("#9A8F91")

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT
    }
    private val rect = RectF()

    var speed = 29
    var distanceKm = 2.0f
    var durationMin = 4
    var avgSpeed = 29
    var maxSpeed = 52
    var screen = "home"

    fun draw(canvas: Canvas, width: Int, height: Int) {
        canvas.drawColor(bg)

        // Corak geometri halus
        paint.color = Color.parseColor("#181418")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        var y = 0f
        while (y < height) {
            canvas.drawLine(0f, y, width.toFloat(), y + 40f, paint)
            y += 60f
        }

        // Sidebar kiri
        drawSidebar(canvas, height)

        // Header atas
        drawHeader(canvas, width)

        // Kandungan ikut skrin
        when (screen) {
            "home" -> drawHomeGrid(canvas, width, height)
            "hud" -> drawHud(canvas, width, height)
            "tv" -> drawSimple(canvas, width, height, "TV", "IPTV: tv Malaysia • iptv-org id • movies")
            "youtube" -> drawSimple(canvas, width, height, "YouTube", "Video search and playback")
            "radio" -> drawSimple(canvas, width, height, "Radio", "Turkish • Popular • Top Voted • Countries")
            "web" -> drawSimple(canvas, width, height, "Web", "https://www.google.com")
            "settings" -> drawSimple(canvas, width, height, "Settings", "Driving warnings • Prayer times • Navigation")
        }

        // Bottom bar
        drawBottomBar(canvas, width, height)
    }

    private fun drawSidebar(canvas: Canvas, height: Int) {
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#171418")
        canvas.drawRect(0f, 0f, 140f, height.toFloat(), paint)

        val icons = listOf("🏠", "🎤", "📺", "▶️", "🎵", "📻", "🌐")
        paint.textSize = 34f
        paint.textAlign = Paint.Align.CENTER
        var y = 100f
        icons.forEachIndexed { idx, icon ->
            paint.color = if (idx == 0) accent else muted
            canvas.drawText(icon, 70f, y, paint)
            y += 120f
        }
    }

    private fun drawHeader(canvas: Canvas, width: Int) {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greet = when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
        paint.textAlign = Paint.Align.LEFT
        paint.color = text
        paint.textSize = 40f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(greet, 180f, 110f, paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 22f
        paint.color = muted
        val dateStr = SimpleDateFormat("dd MMMM EEEE", Locale.getDefault()).format(Date())
        canvas.drawText("$dateStr • Have a safe trip", 180f, 150f, paint)

        // Jam
        paint.textSize = 52f
        paint.color = text
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textAlign = Paint.Align.RIGHT
        val clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        canvas.drawText(clock, width - 60f, 110f, paint)

        // Imsak
        paint.textSize = 20f
        paint.color = accent
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Imsak 05:48", width - 60f, 150f, paint)
    }

    private fun drawHomeGrid(canvas: Canvas, width: Int, height: Int) {
        val cards = listOf(
            Triple("TV", "📺", "tv"),
            Triple("YouTube", "▶️", "youtube"),
            Triple("YT Music", "🎵", "youtube"),
            Triple("Use phone", "📱", "web"),
            Triple("Screen mirroring", "🖥️", "web"),
            Triple("Radio", "📻", "radio"),
            Triple("Media", "🎬", "hud"),
            Triple("Web", "🌐", "web")
        )
        val startX = 180f
        val startY = 220f
        val cardW = (width - startX - 60f) / 4f
        val cardH = (height - startY - 180f) / 2f

        cards.forEachIndexed { idx, (title, icon, target) ->
            val col = idx % 4
            val row = idx / 4
            val left = startX + col * cardW
            val top = startY + row * cardH
            drawCard(canvas, left + 16f, top + 16f, left + cardW - 16f, top + cardH - 16f, title, icon, target)
        }
    }

    private fun drawCard(canvas: Canvas, l: Float, t: Float, r: Float, b: Float, title: String, icon: String, target: String) {
        paint.style = Paint.Style.FILL
        paint.color = card
        rect.set(l, t, r, b)
        canvas.drawRoundRect(rect, 24f, 24f, paint)

        paint.color = accent
        paint.textSize = 54f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(icon, l + 30f, t + 110f, paint)

        paint.color = text
        paint.textSize = 28f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(title, l + 30f, b - 40f, paint)
        paint.typeface = Typeface.DEFAULT
    }

    private fun drawHud(canvas: Canvas, width: Int, height: Int) {
        val cx = width / 2f
        val cy = height / 2f + 20f
        val radius = 260f

        // Bulatan latar
        paint.style = Paint.Style.FILL
        paint.color = surface
        canvas.drawCircle(cx, cy, radius, paint)

        // Arka kelajuan
        rect.set(cx - radius, cy - radius, cx + radius, cy + radius)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 24f
        paint.color = accent2
        canvas.drawArc(rect, 150f, 240f, false, paint)

        // Jarum
        val ratio = (speed.toFloat() / 260f).coerceIn(0f, 1f)
        val angle = 150f + 240f * ratio
        val rad = Math.toRadians(angle.toDouble())
        paint.color = accent
        paint.strokeWidth = 12f
        canvas.drawLine(
            cx, cy,
            cx + (radius - 60f) * Math.cos(rad).toFloat(),
            cy + (radius - 60f) * Math.sin(rad).toFloat(),
            paint
        )

        // Titik tengah
        paint.style = Paint.Style.FILL
        paint.color = accent
        canvas.drawCircle(cx, cy, 24f, paint)

        // Nombor kelajuan
        paint.color = text
        paint.textSize = 160f
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("$speed", cx, cy + 30f, paint)

        paint.textSize = 42f
        paint.color = muted
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("km/h", cx, cy + 100f, paint)

        // Kad kiri: MESAFE, SÜRE
        drawMiniCard(canvas, 200f, cy - 180f, "MESAFE", "$distanceKm km")
        drawMiniCard(canvas, 200f, cy + 20f, "SÜRE", "$durationMin dk")

        // Kad kanan: ORTALAMA, EN YÜKSEK
        drawMiniCard(canvas, width - 480f, cy - 180f, "ORTALAMA", "$avgSpeed km/s")
        drawMiniCard(canvas, width - 480f, cy + 20f, "EN YÜKSEK", "$maxSpeed km/s")
    }

    private fun drawMiniCard(canvas: Canvas, x: Float, y: Float, title: String, value: String) {
        rect.set(x, y, x + 280f, y + 140f)
        paint.style = Paint.Style.FILL
        paint.color = surface
        canvas.drawRoundRect(rect, 20f, 20f, paint)

        paint.textAlign = Paint.Align.LEFT
        paint.color = muted
        paint.textSize = 22f
        canvas.drawText(title, x + 20f, y + 50f, paint)

        paint.color = text
        paint.textSize = 46f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(value, x + 20f, y + 110f, paint)
        paint.typeface = Typeface.DEFAULT
    }

    private fun drawSimple(canvas: Canvas, width: Int, height: Int, title: String, desc: String) {
        paint.textAlign = Paint.Align.LEFT
        paint.color = accent
        paint.textSize = 56f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(title, 200f, 300f, paint)

        paint.color = text
        paint.textSize = 32f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText(desc, 200f, 370f, paint)
    }

    private fun drawBottomBar(canvas: Canvas, width: Int, height: Int) {
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#171418")
        canvas.drawRect(140f, height - 130f, width.toFloat(), height.toFloat(), paint)

        val icons = listOf("🏠", "⛽", "🅿️", "⚡", "☕")
        val step = (width - 140f) / 5f
        paint.textSize = 40f
        paint.textAlign = Paint.Align.CENTER
        icons.forEachIndexed { idx, icon ->
            paint.color = accent
            canvas.drawText(icon, 140f + step * (idx + 0.5f), height - 50f, paint)
        }
    }
}
