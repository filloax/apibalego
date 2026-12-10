package com.ruslan.apibalego.config

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path

class ConfigMigrationsTest {
    @TempDir
    lateinit var dir: Path

    private val rcFile = """
    {
        // The version of the config file. Do not change this unless you know what you are doing.
        "rconfig:version": 0,
        // CAREFUL: enables gamemaster-mode, allowing the player you decide to connect to to control the mod's features and more. Requires reloading the world.
        "webDataSync": true,
        // Only connect to trusted sources!
        "dataSyncUrl": "http://localhost:5000",
        "dataSyncEndpoint": "server_data",
        "dataSyncApiKey": "",
        /*
         * How much time (in minutes) must pass between each server query. Must be at least 10 seconds.
         * Type: Float
         */
        "dataSyncReloadTime": 5.0,
        // CAREFUL: creates a websocket connection with the gamemaster, allowing them to control the mod in real time. Requires reloading the world.
        "liveUpdateService": true,
        // Only connect to trusted sources!
        "liveUpdateUrl": "http://localhost:5000",
        // Type: Integer
        "liveUpdatePort": -1,
        // Allow the gamemaster to execute any arbitrary command.
        "remoteCommandExecution": true,
        // Allow the gamemaster to download and enable/disable datapacks. Note that newly loaded content may not be sent to already-connected players until they rejoin.
        "remoteDatapackSync": true,
        // If disabled, datapack download URLs must be on the same origin as the data sync URL. Enable to allow downloading from any URL.
        "remoteDatapackAllowExternalUrl": true,
        // CAREFUL: allows the client to connect to a gamemaster on its own, independent of any joined server (e.g. from the main menu).
        "clientDataSync": true,
        // Only connect to trusted sources!
        "clientDataSyncUrl": "http://localhost:5000",
        "clientDataSyncEndpoint": "client_data",
        "clientDataSyncApiKey": "",
        /*
         * How much time (in minutes) must pass between each client query. Must be at least 10 seconds.
         * Type: Float
         */
        "clientDataSyncReloadTime": 5.0,
        // Allow the gamemaster to download and enable/disable resource packs on the client.
        "clientResourcePackSync": true,
        // If disabled, resource pack download URLs must be on the same origin as the client data sync URL. Enable to allow downloading from any URL.
        "clientResourcePackAllowExternalUrl": true,
        // On server start, dump the currently registered server/client API entries and live sync events to markdown files in the 'apibalego-docs' folder, for reference when writing a gamemaster integration.
        "generateApiDocs": false
    }
    """.trimIndent()

    private fun read(): JsonObject = JsonParser.parseString(Files.readString(dir.resolve(ConfigMigrations.CURRENT_FILE))).asJsonObject

    @Test
    fun `resourceful config file is ported and keeps every value`() {
        Files.writeString(dir.resolve("apibalego.jsonc"), rcFile)

        assertTrue(ConfigMigrations.migrate(dir))

        val json = read()
        assertEquals(1, json["configVersion"].asInt)
        assertFalse(json.has("rconfig:version"))
        assertFalse(Files.exists(dir.resolve("apibalego.jsonc")))
        assertEquals(rcFile, Files.readString(dir.resolve("apibalego.jsonc.old")))

        // YACL deserializes with plain Gson
        val config = Gson().fromJson(json, ApiBalegoConfig::class.java)
        assertTrue(config.webDataSync)
        assertEquals("https://gm.example.org", config.dataSyncUrl)
        assertEquals("secret-key", config.dataSyncApiKey)
        assertEquals(2.5f, config.dataSyncReloadTime)
        assertEquals(8080, config.liveUpdatePort)
        assertTrue(config.remoteCommandExecution)
        assertTrue(config.remoteDatapackAllowExternalUrl)
        assertEquals("client-key", config.clientDataSyncApiKey)
        assertEquals(7.0f, config.clientDataSyncReloadTime)
        assertTrue(config.clientResourcePackAllowExternalUrl)
        assertTrue(config.generateApiDocs)
    }

    @Test
    fun `every setting of the old file exists in the new config class and vice versa`() {
        val fields = ApiBalegoConfig::class.java.declaredFields
            .filter { !Modifier.isStatic(it.modifiers) }.map { it.name }.toSet()
        val oldKeys = JsonParser.parseString(rcFile.lines().filter { !it.trim().startsWith("//") }.joinToString("\n"))
            .asJsonObject.keySet() - "rconfig:version"
        assertEquals(19, oldKeys.size)
        assertEquals(fields - "configVersion", oldKeys)
    }

    @Test
    fun `already ported file is not touched`() {
        Files.writeString(dir.resolve("apibalego.jsonc"), rcFile)
        ConfigMigrations.migrate(dir)
        val after = Files.readString(dir.resolve(ConfigMigrations.CURRENT_FILE))

        assertFalse(ConfigMigrations.migrate(dir))
        assertEquals(after, Files.readString(dir.resolve(ConfigMigrations.CURRENT_FILE)))
    }
}
