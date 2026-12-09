package com.ruslan.apibalego.client

import com.ruslan.apibalego.config.ApiBalegoConfigHandler
import net.minecraft.client.gui.screens.Screen

object ConfigScreens {
    fun create(parent: Screen?): Screen =
        ApiBalegoConfigHandler.handler.generateGui().generateScreen(parent)
}
