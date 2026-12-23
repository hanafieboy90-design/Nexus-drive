package com.nexus.drive.service

import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator

class FuturisticCarAppService : CarAppService() {
    override fun createHostValidator() = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = object : Session() {
        override fun onCreateScreen(intent: android.content.Intent): Screen =
            object : Screen(carContext) {
                override fun onGetTemplate(): Template =
                    MessageTemplate.Builder("⚡ NEXUS DRIVE\n\nAplikasi berjaya dipasang!")
                        .setTitle("NEXUS DRIVE")
                        .setHeaderAction(Action.APP_ICON)
                        .build()
            }
    }
}
