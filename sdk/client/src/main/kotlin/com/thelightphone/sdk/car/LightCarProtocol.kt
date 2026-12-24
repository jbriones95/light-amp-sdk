package com.thelightphone.sdk.car

/**
 * Light Car app protocol, version 1. Mirrors the contract in Light Car's SDK:
 * exported bound Service with [ACTION_APP], state via [MSG_STATE_REQUEST] and
 * [MSG_STATE_REPLY], commands via [MSG_COMMAND].
 */
object LightCarProtocol {
    const val ACTION_APP = "dev.jbrio.lightcar.action.APP"
    const val META_PROTOCOL = "dev.jbrio.lightcar.protocol"
    const val META_KIND = "dev.jbrio.lightcar.kind"
    const val PROTOCOL_VERSION = 1

    const val KIND_MEDIA = "MEDIA"
    const val KIND_NAVIGATION = "NAVIGATION"
    const val KIND_OTHER = "OTHER"

    const val MSG_STATE_REQUEST = 1
    const val MSG_STATE_REPLY = 2
    const val MSG_COMMAND = 3

    const val KEY_READY = "ready"
    const val KEY_STATUS = "status"
    const val KEY_TITLE = "title"
    const val KEY_SUBTITLE = "subtitle"
    const val KEY_ALBUM = "album"
    const val KEY_PLAYING = "playing"
    const val KEY_BUFFERING = "buffering"
    const val KEY_HAS_QUEUE = "has_queue"
    const val KEY_POSITION_MS = "position_ms"
    const val KEY_DURATION_MS = "duration_ms"
    const val KEY_ERROR = "error"
    const val KEY_COMMAND = "command"
    const val KEY_ITEM_IDS = "item_ids"
    const val KEY_ITEM_TITLES = "item_titles"
    const val KEY_ITEM_SUBTITLES = "item_subtitles"
    const val KEY_ACTIVE_ITEM = "active_item"
    const val KEY_SHUFFLE = "shuffle"
    const val KEY_ITEM_INDEX = "item_index"

    const val CMD_TOGGLE = "toggle"
    const val CMD_PLAY = "play"
    const val CMD_PAUSE = "pause"
    const val CMD_NEXT = "next"
    const val CMD_PREVIOUS = "previous"
    const val CMD_PLAY_ITEM = "play_item"
    const val CMD_SHUFFLE = "shuffle"
}
