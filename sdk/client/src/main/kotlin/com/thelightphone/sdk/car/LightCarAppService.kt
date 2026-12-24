package com.thelightphone.sdk.car

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.util.Log

/** State a Light Car protocol app returns for the projected screen. */
data class LightCarAppState(
    val ready: Boolean = false,
    val status: String = "",
    val title: String = "",
    val subtitle: String = "",
    val album: String = "",
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val hasQueue: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String = "",
    val itemIds: List<String> = emptyList(),
    val itemTitles: List<String> = emptyList(),
    val itemSubtitles: List<String> = emptyList(),
    val activeItem: Int = -1,
    val shuffle: Boolean = false,
)

/** Implemented by a tool opting into the SDK's `light-car` capability. */
interface LightCarAppHandler {
    /** The service was created in this process; bring up any background state. */
    fun onServiceCreated() {}

    /** Current state for Light Car's next poll. Called on the main thread. */
    fun state(): LightCarAppState

    /** A transport/app command from Light Car; [itemIndex] is set for `play_item`. */
    fun onCommand(command: String, itemIndex: Int = -1)
}

/** Process-local registration point for the tool's [LightCarAppHandler]. */
object LightCarAppRegistry {
    @Volatile
    var handler: LightCarAppHandler? = null
        private set

    fun register(handler: LightCarAppHandler) {
        this.handler = handler
    }
}

/**
 * Exported bound service implementing the Light Car app protocol. Declared by
 * the `light-car` capability in the tool's generated manifest; tools only
 * register a [LightCarAppHandler] with [LightCarAppRegistry].
 */
class LightCarAppService : Service() {
    private val messenger = Messenger(Handler(Looper.getMainLooper()) { message ->
        onProtocolMessage(message)
        true
    })

    override fun onCreate() {
        super.onCreate()
        runCatching { LightCarAppRegistry.handler?.onServiceCreated() }
            .onFailure { Log.e(TAG, "Light Car app setup failed", it) }
    }

    override fun onBind(intent: Intent?): IBinder = messenger.binder

    private fun onProtocolMessage(message: Message) {
        when (message.what) {
            LightCarProtocol.MSG_STATE_REQUEST -> replyState(message)
            LightCarProtocol.MSG_COMMAND -> {
                val command = message.data?.getString(LightCarProtocol.KEY_COMMAND)
                val itemIndex = message.data?.getInt(LightCarProtocol.KEY_ITEM_INDEX, -1) ?: -1
                val handler = LightCarAppRegistry.handler
                if (command != null && handler != null) {
                    runCatching { handler.onCommand(command, itemIndex) }
                        .onFailure { Log.e(TAG, "Light Car app command failed: $command", it) }
                }
                replyState(message)
            }
        }
    }

    private fun replyState(message: Message) {
        val replyTo = message.replyTo ?: return
        val state = runCatching { LightCarAppRegistry.handler?.state() }
            .getOrNull()
            ?: LightCarAppState(ready = false, status = "Starting")
        val reply = Message.obtain(null, LightCarProtocol.MSG_STATE_REPLY).apply {
            data = state.toBundle()
        }
        runCatching { replyTo.send(reply) }
            .onFailure { Log.w(TAG, "Light Car app state reply failed: ${it.message}") }
    }

    private fun LightCarAppState.toBundle(): Bundle = Bundle().apply {
        putBoolean(LightCarProtocol.KEY_READY, ready)
        putString(LightCarProtocol.KEY_STATUS, status)
        putString(LightCarProtocol.KEY_TITLE, title)
        putString(LightCarProtocol.KEY_SUBTITLE, subtitle)
        putString(LightCarProtocol.KEY_ALBUM, album)
        putBoolean(LightCarProtocol.KEY_PLAYING, playing)
        putBoolean(LightCarProtocol.KEY_BUFFERING, buffering)
        putBoolean(LightCarProtocol.KEY_HAS_QUEUE, hasQueue)
        putLong(LightCarProtocol.KEY_POSITION_MS, positionMs)
        putLong(LightCarProtocol.KEY_DURATION_MS, durationMs)
        putString(LightCarProtocol.KEY_ERROR, error)
        putStringArrayList(LightCarProtocol.KEY_ITEM_IDS, ArrayList(itemIds))
        putStringArrayList(LightCarProtocol.KEY_ITEM_TITLES, ArrayList(itemTitles))
        putStringArrayList(LightCarProtocol.KEY_ITEM_SUBTITLES, ArrayList(itemSubtitles))
        putInt(LightCarProtocol.KEY_ACTIVE_ITEM, activeItem)
        putBoolean(LightCarProtocol.KEY_SHUFFLE, shuffle)
    }

    private companion object {
        const val TAG = "LightCarAppService"
    }
}
