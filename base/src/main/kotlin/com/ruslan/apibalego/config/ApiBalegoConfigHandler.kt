package com.ruslan.apibalego.config

import com.ruslan.apibalego.ApibalegoMod
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder
import dev.isxander.yacl3.platform.YACLPlatform
import net.minecraft.resources.Identifier

/**
 * Wrap/contain config initialization to avoid changing the main mod file
 * if the library changes initialization means between versions.
 */
object ApiBalegoConfigHandler {
    val handler: ConfigClassHandler<ApiBalegoConfig> by lazy {
        ConfigClassHandler.createBuilder(ApiBalegoConfig::class.java)
            .id(Identifier.fromNamespaceAndPath(ApibalegoMod.MOD_ID, "config"))
            .serializer { config ->
                GsonConfigSerializerBuilder.create(config)
                    .setPath(YACLPlatform.getConfigDir().resolve("${ApibalegoMod.MOD_ID}.json5"))
                    .setJson5(true)
                    .build()
            }
            .build()
    }

    var initialized = false
        private set
    private val loadCallbacks: MutableList<(ApiBalegoConfig) -> Unit> = mutableListOf()

    fun initConfig() {
        val migrated = ConfigMigrations.migrate(YACLPlatform.getConfigDir())

        ApiBalegoConfig.setSource { handler.instance() }
        handler.load()
        // rewrite migrated file in YACL format (add comments etc)
        if (migrated) handler.save()
        initialized = true
        loadCallbacks.forEach { it(handler.instance()) }
    }

    fun onConfigLoad(event: (ApiBalegoConfig) -> Unit) {
        loadCallbacks.add(event)
        if (initialized) event(handler.instance())
    }

    fun saveConfig() {
        if (!initialized) {
            throw IllegalStateException("Config not initialized yet!")
        }
        handler.save()
    }
}
