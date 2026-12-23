package com.nexus.drive.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * MolaDashboardView — UI utama ala Andro Mola.
 * Guna Canvas untuk lukis latar belakang corak + kad, dan TextView untuk teks.
 */
class MolaDashboardView(context: Context) : LinearLayout(context) {

    private val handler = Handler(Looper.getMainLooper())
    private var clockRunnable: Runnable? = null

    // Warna tema gelap + aksen merah/oren (ala Andro Mola)
    private val colorBg = Color.parseColor("#0A0A0F")
    private val colorSurface = Color.parseColor("#1A1518")
    private val colorCard = Color.parseColor("#231A1C")
    private val colorAccent = Color.parseColor("#FF4D5A")
    private val colorAccent2 = Color.parseColor("#FF7A45")
    private val colorText = Color.parseColor("#F2F2F2")
    private val colorMuted = Color.parseColor("#9A8F91")

    // Skrin aktif: "home" | "hud" | "tv" | "youtube" | "radio" | "web" | "settings"
    var currentScreen: String = "home"
        set(value) {
            field = value
            buildUi()
        }

    // Data simulasi HUD
    var speed = 29
    var distanceKm = 2.0f
    var durationMin = 4
    var avgSpeed = 29
    var maxSpeed = 52
    var bearingDeg = 100f
    var currentSong = "Versi - Bila Kekasih Merajuk"
    var currentSongProgress = 5.2f
    var currentSongDuration = 5.95f

    init {
        orientation = VERTICAL
        setBackgroundColor(colorBg)
        buildUi()
        startClock()
    }

    private fun startClock() {
        clockRunnable = object : Runnable {
            override fun run() {
                if (currentScreen == "home") buildUi()
                handler.postDelayed(this, 1000)
            }
        }
        handler.postDelayed(clockRunnable!!, 1000)
    }

    override fun onDetachedFromWindow() {
        clockRunnable?.let { handler.removeCallbacks(it) }
        super.onDetachedFromWindow()
    }

    private fun buildUi() {
        removeAllViews()
        when (currentScreen) {
            "home" -> addView(buildHome())
            "hud" -> addView(buildHud())
            "tv" -> addView(buildSimpleScreen("TV", "IPTV: tv Malaysia • iptv-org id • movies"))
            "youtube" -> addView(buildSimpleScreen("YouTube", "WebView YouTube (placeholder)"))
            "radio" -> addView(buildSimpleScreen("Radio", "Turkish Radio • Popular • Top Voted • Countries"))
            "web" -> addView(buildSimpleScreen("Web", "https://www.google.com"))
            "settings" -> addView(buildSettings())
        }
    }

    // ============================================================
    // HOME: sidebar + header + grid 8 kad + bottom bar
    // ============================================================
    private fun buildHome(): View {
        val root = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }

        // ── Sidebar kiri (7 ikon) ──
        val sidebar = LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(Color.parseColor("#171418"))
            setPadding(0, 24, 0, 24)
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LayoutParams(140, LayoutParams.MATCH_PARENT)
        }
        val sideIcons = listOf(
            "🏠" to "home",
            "🎤" to "mic",
            "📺" to "tv",
            "▶️" to "youtube",
            "🎵" to "media",
            "📻" to "radio",
            "🌐" to "web"
        )
        sideIcons.forEach { (icon, target) ->
            val isActive = target == currentScreen || (currentScreen == "home" && target == "home")
            sidebar.addView(TextView(context).apply {
                text = icon
                textSize = 26f
                gravity = Gravity.CENTER
                setTextColor(if (isActive) colorAccent else colorMuted)
                setPadding(0, 40, 0, 40)
                setOnClickListener {
                    if (target == "mic") {
                        // voice placeholder
                    } else if (target == "media") {
                        // placeholder
                    } else {
                        currentScreen = target
                    }
                }
            })
        }

        root.addView(sidebar)

        // ── Kandungan utama ──
        val main = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
            setPadding(40, 32, 40, 24)
        }

        // Header atas (greeting + jam + gear + mic)
        val header = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 120)
            gravity = Gravity.CENTER_VERTICAL
        }
        val greeting = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greetText = when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
        greeting.addView(TextView(context).apply {
            text = greetText
            textSize = 22f
            setTextColor(colorText)
            setTypeface(null, Typeface.BOLD)
        })
        val dateStr = SimpleDateFormat("dd MMMM EEEE", Locale.getDefault()).format(Date())
        greeting.addView(TextView(context).apply {
            text = "$dateStr • Have a safe trip"
            textSize = 12f
            setTextColor(colorMuted)
        })
        header.addView(greeting)

        val clockText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        header.addView(TextView(context).apply {
            text = clockText
            textSize = 28f
            setTextColor(colorText)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 24, 0)
        })
        header.addView(TextView(context).apply {
            text = "⚙️"
            textSize = 26f
            setTextColor(colorText)
            setPadding(8, 0, 8, 0)
            setOnClickListener { currentScreen = "settings" }
        })
        header.addView(TextView(context).apply {
            text = "🎤"
            textSize = 26f
            setTextColor(colorAccent)
            setPadding(8, 0, 0, 0)
        })

        main.addView(header)

        // Grid 8 kad
        val cards = listOf(
            Triple("TV", "📺", "tv"),
            Triple("YouTube", "▶️", "youtube"),
            Triple("YT Music", "🎵", "media"),
            Triple("Use phone", "📱", "web"),
            Triple("Screen mirroring", "🖥️", "web"),
            Triple("Radio", "📻", "radio"),
            Triple("Media", "🎬", "media"),
            Triple("Web", "🌐", "web")
        )

        val grid = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
        }
        cards.chunked(4).forEach { rowCards ->
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
            }
            rowCards.forEach { (title, icon, target) ->
                row.addView(buildCard(title, icon) {
                    if (target == "media") {
                        // placeholder
                    } else {
                        currentScreen = target
                    }
                })
            }
            grid.addView(row)
        }
        main.addView(grid)

        // Bottom bar 5 ikon
        val bottom = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 110)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#171418"))
            setPadding(20, 10, 20, 10)
        }
        listOf("🏠" to "home", "⛽" to "fuel", "🅿️" to "park", "⚡" to "flash", "☕" to "cup")
            .forEach { (icon, _) ->
                bottom.addView(TextView(context).apply {
                    text = icon
                    textSize = 22f
                    gravity = Gravity.CENTER
                    setTextColor(colorAccent)
                    layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(6, 0, 6, 0)
                    }
                    setOnClickListener { currentScreen = "home" }
                })
            }
        main.addView(bottom)

        root.addView(main)
        return root
    }

    private fun buildCard(title: String, icon: String, onClick: () -> Unit): View {
        val card = LinearLayout(context).apply {
            orientation = VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(colorCard)
            setPadding(24, 20, 24, 20)
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                setMargins(8, 8, 8, 8)
            }
            setOnClickListener { onClick() }
        }
        card.addView(TextView(context).apply {
            text = icon
            textSize = 34f
            setTextColor(colorAccent)
        })
        card.addView(TextView(context).apply {
            text = title
            textSize = 16f
            setTextColor(colorText)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 10, 0, 0)
        })
        return card
    }

    // ============================================================
    // HUD (Speedometer bulat + kad kiri/kanan + bar lagu)
    // ============================================================
    private fun buildHud(): View {
        val root = LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(colorBg)
            setPadding(30, 30, 30, 20)
        }

        // top bar: back + time + bearing + gear
        val top = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 80)
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(TextView(context).apply {
            text = "‹"
            textSize = 30f
            setTextColor(colorText)
            setPadding(0, 0, 20, 0)
            setOnClickListener { currentScreen = "home" }
        })
        top.addView(TextView(context).apply {
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            textSize = 24f
            setTextColor(colorText)
            setTypeface(null, Typeface.BOLD)
        })
        top.addView(TextView(context).apply {
            text = "  YÖN GÜNEYDOĞU"
            textSize = 14f
            setTextColor(colorMuted)
        })
        root.addView(top)

        // Main row: left cards | speedometer | right cards
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
        }

        // left cards
        val left = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
            gravity = Gravity.CENTER_VERTICAL
        }
        left.addView(miniCard("MESAFE", "${distanceKm} km"))
        left.addView(miniCard("SÜRE", "$durationMin dk"))
        row.addView(left)

        // speedometer
        val speedo = SpeedoView(context)
        speedo.layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 2f)
        row.addView(speedo)

        // right cards
        val right = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
            gravity = Gravity.CENTER_VERTICAL
        }
        right.addView(miniCard("ORTALAMA", "$avgSpeed km/s"))
        right.addView(miniCard("EN YÜKSEK", "$maxSpeed km/s"))
        row.addView(right)

        root.addView(row)

        // bottom bar lagu
        val songBar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 90)
            gravity = Gravity.CENTER_VERTICAL
        }
        songBar.addView(TextView(context).apply {
            text = "● $currentSong"
            textSize = 14f
            setTextColor(colorText)
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        })
        songBar.addView(TextView(context).apply {
            text = "${currentSongProgress.toInt()}:${((currentSongProgress % 1 * 60).toInt())}"
            textSize = 12f
            setTextColor(colorMuted)
        })
        root.addView(songBar)

        return root
    }

    private fun miniCard(title: String, value: String): View {
        val card = LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(colorSurface)
            setPadding(24, 20, 24, 20)
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 120).apply {
                setMargins(0, 8, 0, 8)
            }
        }
        card.addView(TextView(context).apply {
            text = title
            textSize = 12f
            setTextColor(colorMuted)
        })
        card.addView(TextView(context).apply {
            text = value
            textSize = 26f
            setTextColor(colorText)
            setTypeface(null, Typeface.BOLD)
        })
        return card
    }

    // ============================================================
    // Simple screens (TV, YouTube, Radio, Web)
    // ============================================================
    private fun buildSimpleScreen(title: String, desc: String): View {
        val root = LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(colorBg)
            setPadding(40, 32, 40, 32)
        }
        root.addView(TextView(context).apply {
            text = "‹ $title"
            textSize = 26f
            setTextColor(colorAccent)
            setTypeface(null, Typeface.BOLD)
            setOnClickListener { currentScreen = "home" }
        })
        root.addView(TextView(context).apply {
            text = desc
            textSize = 16f
            setTextColor(colorText)
            setPadding(0, 24, 0, 0)
        })
        return root
    }

    // ============================================================
    // Settings
    // ============================================================
    private fun buildSettings(): View {
        val root = LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(colorBg)
            setPadding(40, 32, 40, 32)
        }
        root.addView(TextView(context).apply {
            text = "‹ Settings"
            textSize = 26f
            setTextColor(colorAccent)
            setTypeface(null, Typeface.BOLD)
            setOnClickListener { currentScreen = "home" }
        })

        val items = listOf(
            "Turn the picture off at speed" to "Above 20 km/h TV plays sound only",
            "Driving reminder" to "Short reminder when video/page opens",
            "Navigation and parking" to "Trip summary when disconnecting",
            "Prayer times" to "Imsak, Subuh, Zohor, Asar, Maghrib, Isyak",
            "Speed Camera & EDS Warnings" to "On-screen warning near speed cameras",
            "Traffic & Roadwork Warnings" to "On-screen alerts for roadworks",
            "Driving-style comments (spoken)" to "Voice comments on speeding/braking",
            "Farewell notification" to "Trip summary when disconnecting"
        )
        items.forEach { (title, desc) ->
            val row = LinearLayout(context).apply {
                orientation = VERTICAL
                setBackgroundColor(colorSurface)
                setPadding(24, 20, 24, 20)
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 8, 0, 8)
                }
            }
            row.addView(TextView(context).apply {
                text = title
                textSize = 16f
                setTextColor(colorText)
                setTypeface(null, Typeface.BOLD)
            })
            row.addView(TextView(context).apply {
                text = desc
                textSize = 12f
                setTextColor(colorMuted)
            })
            root.addView(row)
        }
        return root
    }

    // ============================================================
    // Custom View: Speedometer bulat dengan jarum
    // ============================================================
    private inner class SpeedoView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rect = RectF()

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val radius = minOf(width, height) * 0.42f

            // Background circle
            paint.color = colorSurface
            paint.style = Paint.Style.FILL
            canvas.drawCircle(cx, cy, radius, paint)

            // Outer arc
            rect.set(cx - radius, cy - radius, cx + radius, cy + radius)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 18f
            paint.color = colorAccent2
            canvas.drawArc(rect, 150f, 240f, false, paint)

            // Tick marks
            paint.strokeWidth = 4f
            paint.color = colorText
            for (i in 0..13) {
                val angle = 150f + (240f / 13) * i
                val rad = Math.toRadians(angle.toDouble())
                val r1 = radius - 24f
                val r2 = radius - 40f
                val x1 = cx + r1 * Math.cos(rad).toFloat()
                val y1 = cy + r1 * Math.sin(rad).toFloat()
                val x2 = cx + r2 * Math.cos(rad).toFloat()
                val y2 = cy + r2 * Math.sin(rad).toFloat()
                canvas.drawLine(x1, y1, x2, y2, paint)
            }

            // Needle based on speed (0..260)
            val speedRatio = (speed.toFloat() / 260f).coerceIn(0f, 1f)
            val needleAngle = 150f + 240f * speedRatio
            val needleRad = Math.toRadians(needleAngle.toDouble())
            paint.color = colorAccent
            paint.strokeWidth = 8f
            val nx = cx + (radius - 50f) * Math.cos(needleRad).toFloat()
            val ny = cy + (radius - 50f) * Math.sin(needleRad).toFloat()
            canvas.drawLine(cx, cy, nx, ny, paint)

            // Center dot
            paint.style = Paint.Style.FILL
            paint.color = colorAccent
            canvas.drawCircle(cx, cy, 20f, paint)

            // Speed text
            paint.color = colorText
            paint.textSize = 90f
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("$speed", cx, cy - 30f, paint)

            paint.textSize = 28f
            paint.color = colorMuted
            canvas.drawText("km/h", cx, cy + 60f, paint)
        }
    }
}
