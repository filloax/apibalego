package com.ruslan.apibalego.config

import com.ruslan.apibalego.ApibalegoMod
import com.filloax.fxlib.api.config.configMigrator
import java.nio.file.Path

object ConfigMigrations {
    const val CURRENT_FILE = ApibalegoMod.MOD_ID + ".json5"
    const val OLD_FILE = "${ApibalegoMod.MOD_ID}.jsonc"

    val migrator = configMigrator {
        // rconfig -> yacl
        step { json -> json.remove("rconfig:version") }
    }

    fun migrate(configDir: Path): Boolean = migrator.migrate(
        configDir.resolve(CURRENT_FILE),
        listOf(configDir.resolve(OLD_FILE)),
    )
}
