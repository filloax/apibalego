package com.ruslan.apibalego.config

import dev.isxander.yacl3.config.v2.api.SerialEntry
import dev.isxander.yacl3.config.v2.api.autogen.AutoGen
import dev.isxander.yacl3.config.v2.api.autogen.FloatField
import dev.isxander.yacl3.config.v2.api.autogen.IntField
import dev.isxander.yacl3.config.v2.api.autogen.StringField
import dev.isxander.yacl3.config.v2.api.autogen.TickBox

class ApiBalegoConfig {
    @SerialEntry(comment = "Config format version, do not change")
    var configVersion = CONFIG_VERSION

    @SerialEntry(comment = "CAREFUL: enables gamemaster-mode, allowing the player you decide to connect to to control the mod's features and more. Requires reloading the world.")
    @AutoGen(category = SERVER)
    @TickBox
    var webDataSync = false

    @SerialEntry(comment = "Only connect to trusted sources!")
    @AutoGen(category = SERVER)
    @StringField
    var dataSyncUrl = "http://localhost:5000"

    @SerialEntry
    @AutoGen(category = SERVER)
    @StringField
    var dataSyncEndpoint = "server_data"

    @SerialEntry
    @AutoGen(category = SERVER)
    @StringField
    var dataSyncApiKey = ""

    @SerialEntry(comment = "How much time (in minutes) must pass between each server query. Must be at least 10 seconds.")
    @AutoGen(category = SERVER)
    @FloatField
    var dataSyncReloadTime = 5f

    @SerialEntry(comment = "CAREFUL: creates a websocket connection with the gamemaster, allowing them to control the mod in real time. Requires reloading the world.")
    @AutoGen(category = SERVER)
    @TickBox
    var liveUpdateService = false

    @SerialEntry(comment = "Only connect to trusted sources!")
    @AutoGen(category = SERVER)
    @StringField
    var liveUpdateUrl = "http://localhost:5000"

    @SerialEntry
    @AutoGen(category = SERVER)
    @IntField
    var liveUpdatePort = -1

    @SerialEntry(comment = "Allow the gamemaster to execute any arbitrary command.")
    @AutoGen(category = SERVER)
    @TickBox
    var remoteCommandExecution = false

    @SerialEntry(comment = "Allow the gamemaster to download and enable/disable datapacks. Note that newly loaded content may not be sent to already-connected players until they rejoin.")
    @AutoGen(category = SERVER)
    @TickBox
    var remoteDatapackSync = false

    @SerialEntry(comment = "If disabled, datapack download URLs must be on the same origin as the data sync URL. Enable to allow downloading from any URL.")
    @AutoGen(category = SERVER)
    @TickBox
    var remoteDatapackAllowExternalUrl = false

    @SerialEntry(comment = "CAREFUL: allows the client to connect to a gamemaster on its own, independent of any joined server (e.g. from the main menu).")
    @AutoGen(category = CLIENT)
    @TickBox
    var clientDataSync = false

    @SerialEntry(comment = "Only connect to trusted sources!")
    @AutoGen(category = CLIENT)
    @StringField
    var clientDataSyncUrl = "http://localhost:5000"

    @SerialEntry
    @AutoGen(category = CLIENT)
    @StringField
    var clientDataSyncEndpoint = "client_data"

    @SerialEntry
    @AutoGen(category = CLIENT)
    @StringField
    var clientDataSyncApiKey = ""

    @SerialEntry(comment = "How much time (in minutes) must pass between each client query. Must be at least 10 seconds.")
    @AutoGen(category = CLIENT)
    @FloatField
    var clientDataSyncReloadTime = 5f

    @SerialEntry(comment = "Allow the gamemaster to download and enable/disable resource packs on the client.")
    @AutoGen(category = CLIENT)
    @TickBox
    var clientResourcePackSync = false

    @SerialEntry(comment = "If disabled, resource pack download URLs must be on the same origin as the client data sync URL. Enable to allow downloading from any URL.")
    @AutoGen(category = CLIENT)
    @TickBox
    var clientResourcePackAllowExternalUrl = false

    @SerialEntry(comment = "On server start, dump the currently registered server/client API entries and live sync events to markdown files in the 'apibalego-docs' folder, for reference when writing a gamemaster integration.")
    @AutoGen(category = SERVER)
    @TickBox
    var generateApiDocs = false

    companion object {
        // Bump when changing the file layout (shouldn't happen unless we change config library again)
        const val CONFIG_VERSION = 1
        const val SERVER = "server"
        const val CLIENT = "client"
        private val defaults = ApiBalegoConfig()

        @Volatile
        private var source: () -> ApiBalegoConfig = { defaults }

        internal fun get() = source()

        internal fun setSource(source: () -> ApiBalegoConfig) {
            this.source = source
        }
    }
}

val apibalegoConfig: ApiBalegoConfig get() = ApiBalegoConfig.get()
