package com.nexus.drive.service
import androidx.car.app.*
import androidx.car.app.validation.HostValidator

class FuturisticCarAppService : CarAppService() {
    override fun createHostValidator() = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    override fun onCreateSession(): Session = object : Session() {
        override fun onCreateScreen(intent: android.content.Intent): Screen = object : Screen(carContext) {
            override fun onGetTemplate(): Template = PaneTemplate.Builder(
                Pane.Builder()
                    .addRow(Row.Builder().setTitle("NEXUS DRIVE").addText("Berjaya!").build())
                    .build()
            ).build()
        }
    }
}
