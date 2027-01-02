package com.aurora.player.media

import com.sun.jna.Library
import com.sun.jna.Pointer

/** Parte da API C da libmpv (client.h) usada pelo aplicativo. */
@Suppress("FunctionName")
interface LibMpv : Library {
    fun mpv_create(): Pointer?
    fun mpv_initialize(handle: Pointer): Int
    fun mpv_terminate_destroy(handle: Pointer)
    fun mpv_set_option_string(handle: Pointer, name: String, value: String): Int
    fun mpv_set_property_string(handle: Pointer, name: String, value: String): Int
    fun mpv_get_property_string(handle: Pointer, name: String): Pointer?
    fun mpv_free(data: Pointer)
    fun mpv_command(handle: Pointer, args: Array<String>): Int
    fun mpv_wait_event(handle: Pointer, timeout: Double): Pointer
}
