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
            override fun onGetTemplate(): Template {
                return MessageTemplate.Builder("NEXUS DRIVE aktif dalam Android Auto.")
                    .setTitle("NEXUS DRIVE")
                    .setHeaderAction(Action.APP_ICON)
                    .build()
            }
        }
    }
}
