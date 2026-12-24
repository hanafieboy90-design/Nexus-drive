#!/bin/bash
set -e

mkdir -p app/src/main/java/com/nexus/drive/ui
mkdir -p app/src/main/java/com/nexus/drive/service
mkdir -p app/src/main/java/com/nexus/drive/session
mkdir -p app/src/main/res/values
mkdir -p app/src/main/res/xml
mkdir -p app/src/main/res/drawable

cat > settings.gradle.kts << 'EOF'
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "NexusDrive"
include(":app")
EOF

cat > build.gradle.kts << 'EOF'
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}
EOF

cat > gradle.properties << 'EOF'
org.gradle.jvmargs=-Xmx4096m
android.useAndroidX=true
android.nonTransitiveRClass=true
EOF

cat > app/build.gradle.kts << 'EOF'
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.nexus.drive"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.nexus.drive"
        minSdk = 29
        targetSdk = 34
        versionCode = 7
        versionName = "7.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.car.app:app:1.4.0")
    implementation("androidx.car.app:app-automotive:1.4.0")
    implementation("androidx.media3:media3-exoplayer:1.2.1")
    implementation("androidx.media3:media3-common:1.2.1")
}
EOF

cat > app/src/main/AndroidManifest.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <application
        android:label="NEXUS DRIVE"
        android:icon="@drawable/ic_nexus_logo"
        android:theme="@style/Theme.Nexus"
        android:appCategory="audio"
        android:usesCleartextTraffic="true">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        <service
            android:name=".service.FuturisticCarAppService"
            android:exported="true">
            <intent-filter>
                <action android:name="androidx.car.app.CarAppService" />
                <category android:name="androidx.car.app.category.AUDIO" />
            </intent-filter>
        </service>
        <meta-data android:name="androidx.car.app.minCarApiLevel" android:value="1" />
        <meta-data android:name="com.google.android.gms.car.application" android:resource="@xml/automotive_app_desc" />
    </application>
</manifest>
EOF

cat > app/src/main/res/xml/automotive_app_desc.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<automotiveApp><uses name="template" /></automotiveApp>
EOF

cat > app/src/main/res/values/strings.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<resources><string name="app_name">NEXUS DRIVE</string></resources>
EOF

cat > app/src/main/res/values/themes.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.Nexus" parent="Theme.AppCompat.DayNight.NoActionBar">
        <item name="android:windowBackground">#0A0A0F</item>
        <item name="colorPrimary">#FF4D5A</item>
        <item name="colorAccent">#FF7A45</item>
    </style>
</resources>
EOF

cat > app/src/main/res/drawable/ic_nexus_logo.xml << 'EOF'
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#0A0A0F" android:pathData="M0,0h108v108h-108z"/>
    <path android:fillColor="#FF4D5A" android:pathData="M54,14 L88,34 L88,74 L54,94 L20,74 L20,34 Z"/>
    <path android:fillColor="#0A0A0F" android:pathData="M54,24 L80,40 L80,68 L54,84 L28,68 L28,40 Z"/>
    <path android:fillColor="#FF7A45" android:pathData="M42,42 L42,72 L48,72 L48,52 L60,72 L66,72 L66,42 L60,42 L60,62 L48,42 Z"/>
</vector>
EOF

cat > app/src/main/java/com/nexus/drive/MainActivity.kt << 'EOF'
package com.nexus.drive
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nexus.drive.ui.MolaView
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(MolaView(this))
    }
}
EOF

cat > app/src/main/java/com/nexus/drive/service/FuturisticCarAppService.kt << 'EOF'
package com.nexus.drive.service
import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator
import com.nexus.drive.session.FuturisticSession
class FuturisticCarAppService : CarAppService() {
    override fun createHostValidator() = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    override fun onCreateSession(): Session = FuturisticSession()
}
EOF

cat > app/src/main/java/com/nexus/drive/session/FuturisticSession.kt << 'EOF'
package com.nexus.drive.session
import android.content.Intent
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template
class FuturisticSession : Session() {
    override fun onCreateScreen(intent: Intent): Screen {
        return object : Screen(carContext) {
            override fun onGetTemplate(): Template =
                MessageTemplate.Builder("NEXUS DRIVE aktif dalam Android Auto.")
                    .setTitle("NEXUS DRIVE")
                    .setHeaderAction(Action.APP_ICON)
                    .build()
        }
    }
}
EOF

cat > app/src/main/java/com/nexus/drive/ui/MolaView.kt << 'EOF'
package com.nexus.drive.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

@SuppressLint("SetJavaScriptEnabled")
class MolaView(context: Context) : LinearLayout(context) {

    private val handler = Handler(Looper.getMainLooper())

    // Tema
    private var themeMode = 0 // 0=NEON, 1=SUNSET, 2=DARK
    private val themes = listOf(
        Triple(0xFF0A0A0F.toInt(), 0xFFFF4D5A.toInt(), 0xFFFF7A45.toInt()),
        Triple(0xFF1A0E1A.toInt(), 0xFFFF7043.toInt(), 0xFFFFA726.toInt()),
        Triple(0xFF121212.toInt(), 0xFF64B5F6.toInt(), 0xFF9575CD.toInt())
    )

    private var colorBg = themes[0].first
    private var colorAccent = themes[0].second
    private var colorAccent2 = themes[0].third
    private val colorCard = 0xFF231A1C.toInt()
    private val colorText = 0xFFF2F2F2.toInt()
    private val colorMuted = 0xFF9A8F91.toInt()

    // HUD simulasi
    private var speed = 29
    private var distance = 2.0f
    private var duration = 4
    private var avgSpeed = 29
    private var maxSpeed = 52
    private var bearing = 100f

    // Cuaca
    private var weather = "Memuatkan cuaca..."
    private var weatherFetched = false

    // Radio / Video
    private var player: ExoPlayer? = null
    private var isPlaying = false

    // Eq bass
    private var eqBass = 50

    private var screen = "home"

    init {
        orientation = VERTICAL
        setBackgroundColor(colorBg)
        build()
        startClock()
        fetchWeather()
    }

    private fun fetchWeather() {
        thread {
            try {
                val url = URL("https://api.open-meteo.com/v1/forecast?latitude=3.139&longitude=101.6869&current_weather=true")
                val text = url.readText()
                val temp = Regex("\"temperature\":([0-9.]+)").find(text)?.groupValues?.get(1) ?: "?"
                val wind = Regex("\"windspeed\":([0-9.]+)").find(text)?.groupValues?.get(1) ?: "?"
                weather = "KL: ${temp}°C • Angin ${wind} km/j"
            } catch (e: Exception) {
                weather = "Cuaca tidak tersedia"
            }
            handler.post {
                weatherFetched = true
                if (screen == "home") build()
            }
        }
    }

    private fun startClock() {
        handler.post(object : Runnable {
            override fun run() {
                if (screen == "home") {
                    speed = (20..80).random()
                    if (speed > maxSpeed) maxSpeed = speed
                    avgSpeed = (avgSpeed + speed) / 2
                    distance += 0.1f
                    duration += 1
                    bearing = (bearing + 3) % 360
                    build()
                }
                handler.postDelayed(this, 2000)
            }
        })
    }

    private fun build() {
        val t = themes[themeMode]
        colorBg = t.first; colorAccent = t.second; colorAccent2 = t.third
        setBackgroundColor(colorBg)
        removeAllViews()

        val root = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }

        // SIDEBAR
        val side = LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(0xFF171418.toInt())
            setPadding(0, 20, 0, 20)
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LayoutParams(120, LayoutParams.MATCH_PARENT)
        }
        listOf("🏠" to "home", "📺" to "tv", "▶️" to "youtube", "🎵" to "media", "📻" to "radio", "🌐" to "web", "🎨" to "tema")
            .forEach { (icon, target) ->
                side.addView(TextView(context).apply {
                    text = icon; textSize = 26f; gravity = Gravity.CENTER
                    setTextColor(if (target == screen) colorAccent else colorMuted)
                    setPadding(0, 32, 0, 32)
                    setOnClickListener { screen = target; build() }
                })
            }
        root.addView(side)

        val main = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
            setPadding(30, 24, 30, 16)
        }

        // HEADER
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greet = when { hour < 12 -> "Good morning"; hour < 18 -> "Good afternoon"; else -> "Good evening" }
        val dateStr = SimpleDateFormat("dd MMMM EEEE", Locale.getDefault()).format(Date())
        val clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        val header = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 100)
            gravity = Gravity.CENTER_VERTICAL
        }
        val gcol = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }
        gcol.addView(TextView(context).apply {
            text = greet; textSize = 20f; setTextColor(colorText); setTypeface(null, Typeface.BOLD)
        })
        gcol.addView(TextView(context).apply {
            text = "$dateStr • $weather"; textSize = 11f; setTextColor(colorMuted)
        })
        header.addView(gcol)
        header.addView(TextView(context).apply {
            text = clock; textSize = 28f; setTextColor(colorText); setTypeface(null, Typeface.BOLD); setPadding(0, 0, 16, 0)
        })
        header.addView(TextView(context).apply {
            text = "🎤"; textSize = 24f; setTextColor(colorAccent)
        })
        main.addView(header)

        when (screen) {
            "home" -> renderHome(main)
            "hud" -> renderHud(main)
            "tv" -> renderList(main, "TV IPTV", listOf(
                "tv Malaysia" to "Groups: 3",
                "iptv-org id" to "Groups: 21",
                "iptv-org msa" to "Groups: 6",
                "iptv-org movies" to "Groups: 21"
            )) { }
            "youtube" -> renderWeb(main, "https://m.youtube.com")
            "web" -> renderWeb(main, "https://www.google.com")
            "radio" -> renderRadio(main)
            "media" -> renderMedia(main)
            "tema" -> renderTheme(main)
            else -> renderSimple(main, screen)
        }

        // BOTTOM BAR
        val bottom = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 80)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(0xFF171418.toInt())
        }
        listOf("🏠" to "home", "⛽" to "hud", "🅿️" to "hud", "⚡" to "hud", "☕" to "hud")
            .forEach { (icon, target) ->
                bottom.addView(TextView(context).apply {
                    text = icon; textSize = 22f; gravity = Gravity.CENTER
                    setTextColor(colorAccent)
                    layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
                    setOnClickListener { screen = target; build() }
                })
            }
        main.addView(bottom)

        root.addView(main)
        addView(root)
    }

    // ============ HOME ============
    private fun renderHome(main: LinearLayout) {
        val cards = listOf(
            Triple("TV", "📺", "tv"),
            Triple("YouTube", "▶️", "youtube"),
            Triple("Radio", "📻", "radio"),
            Triple("Media", "🎬", "media"),
            Triple("HUD", "🚗", "hud"),
            Triple("Web", "🌐", "web"),
            Triple("Tema", "🎨", "tema"),
            Triple("Eq", "🎚️", "media")
        )
        cards.chunked(4).forEach { rowCards ->
            val row = LinearLayout(context).apply {
                orientation = HORIZONTAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
            }
            rowCards.forEach { (title, icon, target) ->
                row.addView(LinearLayout(context).apply {
                    orientation = VERTICAL
                    gravity = Gravity.CENTER_VERTICAL
                    setBackgroundColor(colorCard)
                    setPadding(20, 16, 20, 16)
                    layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply {
                        setMargins(6, 6, 6, 6)
                    }
                    setOnClickListener { screen = target; build() }
                    addView(TextView(context).apply {
                        text = icon; textSize = 32f; setTextColor(colorAccent)
                    })
                    addView(TextView(context).apply {
                        text = title; textSize = 14f; setTextColor(colorText); setTypeface(null, Typeface.BOLD)
                    })
                })
            }
            main.addView(row)
        }
    }

    // ============ HUD ============
    private fun renderHud(main: LinearLayout) {
        val row = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val left = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
        }
        left.addView(hudMini("MESAFE", "${"%.1f".format(distance)} km"))
        left.addView(hudMini("SÜRE", "$duration dk"))
        row.addView(left)

        val center = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 2f)
            gravity = Gravity.CENTER
        }
        center.addView(TextView(context).apply {
            text = "$speed"; textSize = 110f; setTextColor(colorText); setTypeface(null, Typeface.BOLD); gravity = Gravity.CENTER
        })
        center.addView(TextView(context).apply {
            text = "km/h"; textSize = 22f; setTextColor(colorMuted); gravity = Gravity.CENTER
        })
        center.addView(TextView(context).apply {
            text = "◉ ${bearing.toInt()}°"; textSize = 26f; setTextColor(colorAccent); gravity = Gravity.CENTER
        })
        row.addView(center)

        val right = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)
        }
        right.addView(hudMini("ORTALAMA", "$avgSpeed km/h"))
        right.addView(hudMini("EN YÜKSEK", "$maxSpeed km/h"))
        row.addView(right)

        main.addView(row)
    }

    private fun hudMini(title: String, value: String): LinearLayout {
        return LinearLayout(context).apply {
            orientation = VERTICAL
            setBackgroundColor(0xFF1A1518.toInt())
            setPadding(20, 14, 20, 14)
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 100).apply {
                setMargins(0, 6, 0, 6)
            }
            addView(TextView(context).apply {
                text = title; textSize = 11f; setTextColor(colorMuted)
            })
            addView(TextView(context).apply {
                text = value; textSize = 22f; setTextColor(colorText); setTypeface(null, Typeface.BOLD)
            })
        }
    }

    // ============ TV (List) ============
    private fun renderList(main: LinearLayout, title: String, items: List<Pair<String, String>>, onClick: () -> Unit) {
        main.addView(TextView(context).apply {
            text = title; textSize = 24f; setTextColor(colorAccent); setTypeface(null, Typeface.BOLD)
        })
        items.forEach { (t, s) ->
            main.addView(LinearLayout(context).apply {
                orientation = VERTICAL
                setBackgroundColor(colorCard)
                setPadding(20, 16, 20, 16)
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 90).apply {
                    setMargins(0, 6, 0, 6)
                }
                setOnClickListener { onClick() }
                addView(TextView(context).apply {
                    text = "📺 $t"; textSize = 16f; setTextColor(colorText); setTypeface(null, Typeface.BOLD)
                })
                addView(TextView(context).apply {
                    text = s; textSize = 12f; setTextColor(colorMuted)
                })
            })
        }
    }

    // ============ RADIO (streaming ExoPlayer) ============
    private fun renderRadio(main: LinearLayout) {
        main.addView(TextView(context).apply {
            text = "📻 Radio Internet"; textSize = 24f; setTextColor(colorAccent); setTypeface(null, Typeface.BOLD)
        })
        main.addView(TextView(context).apply {
            text = "Pilih stesen di bawah:"
            textSize = 13f; setTextColor(colorMuted); setPadding(0, 8, 0, 12)
        })

        val stations = listOf(
            "Radio Malaysia" to "https://stream.rcs.repubblica.it/repubblica",
            "Hitz FM" to "https://n0a.radiojar.com/7csmg90fuqruv",
            "Era FM" to "https://n0b.radiojar.com/7csmg90fuqruv"
        )
        stations.forEach { (name, url) ->
            main.addView(LinearLayout(context).apply {
                orientation = HORIZONTAL
                UI futuristik Android Auto
                setBackgroundColor(colorCard)
                setPadding(20, 16, 20, 16)
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 90).apply {
                    setMargins(0, 6, 0, 6)
                }
                gravity = Gravity.CENTER_VERTICAL
                addView(TextView(context).apply {
                    text = "📻 $name"; textSize = 16f; setTextColor(colorText)
                    layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
                })
                addView(Button(context).apply {
                    text = if (isPlaying) "⏹" else "▶"
                    setOnClickListener { playStream(url); build() }
                })
            })
        }
        if (isPlaying) {
            main.addView(TextView(context).apply {
                text = "▶ Sedang streaming..."
                textSize = 14f; setTextColor(colorAccent); setPadding(0, 12, 0, 0)
            })
        }
    }

    // ============ MEDIA ============
    private fun renderMedia(main: LinearLayout) {
        main.addView(TextView(context).apply {
            text = "🎵 Media Player"; textSize = 24f; setTextColor(colorAccent); setTypeface(null, Typeface.BOLD)
        })
        main.addView(TextView(context).apply {
            text = "Now: Synthwave Dreams — Neon Pulse"
            textSize = 15f; setTextColor(colorText); setPadding(0, 12, 0, 12)
        })
        main.addView(Button(context).apply {
            text = if (isPlaying) "⏸ Pause" else "▶ Play"
            setOnClickListener { toggleMedia(); build() }
        })
        main.addView(TextView(context).apply {
            text = "\n🎚️ Bass Boost: $eqBass%"
            textSize = 15f; setTextColor(colorText)
        })
        val eqRow = LinearLayout(context).apply { orientation = HORIZONTAL }
        eqRow.addView(Button(context).apply {
            text = "− Bass"; setOnClickListener { eqBass = (eqBass - 10).coerceAtLeast(0); build() }
        })
        eqRow.addView(Button(context).apply {
            text = "+ Bass"; setOnClickListener { eqBass = (eqBass + 10).coerceAtMost(100); build() }
        })
        main.addView(eqRow)
    }

    // ============ WEB / YOUTUBE ============
    private fun renderWeb(main: LinearLayout, url: String) {
        val web = WebView(context).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f)
            loadUrl(url)
        }
        main.addView(web)
    }

    // ============ TEMA ============
    private fun renderTheme(main: LinearLayout) {
        main.addView(TextView(context).apply {
            text = "🎨 Tema"; textSize = 24f; setTextColor(colorAccent); setTypeface(null, Typeface.BOLD)
        })
        val modes = listOf("NEON" to 0, "SUNSET" to 1, "DARK" to 2)
        modes.forEach { (name, idx) ->
            main.addView(LinearLayout(context).apply {
                orientation = HORIZONTAL
                setBackgroundColor(colorCard)
                setPadding(20, 16, 20, 16)
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 80).apply {
                    setMargins(0, 6, 0, 6)
                }
                gravity = Gravity.CENTER_VERTICAL
                setOnClickListener { themeMode = idx; build() }
                addView(TextView(context).apply {
                    text = if (themeMode == idx) "✓ $name" else name
                    textSize = 16f; setTextColor(colorText)
                })
            })
        }
    }

    private fun renderSimple(main: LinearLayout, name: String) {
        main.addView(TextView(context).apply {
            text = "📺 ${name.uppercase()}"; textSize = 24f; setTextColor(colorAccent); setTypeface(null, Typeface.BOLD)
        })
        main.addView(TextView(context).apply {
            text = "Skrin ${name} sedang dibangunkan"; textSize = 14f; setTextColor(colorText)
        })
    }

    // ============ PLAYER ============
    private fun playStream(url: String) {
        player?.release()
        player = ExoPlayer.Builder(context).build().also {
            it.setMediaItem(MediaItem.fromUri(url))
            it.prepare()
            it.playWhenReady = true
        }
        isPlaying = true
    }

    private fun toggleMedia() {
        if (isPlaying) {
            player?.pause()
            isPlaying = false
        } else {
            if (player == null) {
                playStream("https://stream.rcs.repubblica.it/repubblica")
            } else {
                player?.play()
                isPlaying = true
            }
        }
    }
}
EOF
