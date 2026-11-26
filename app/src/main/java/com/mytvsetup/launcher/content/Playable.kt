package com.mytvsetup.launcher.content

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The app that plays each streaming service's titles. */
val SERVICE_PACKAGES = mapOf(
    "prv" to "com.amazon.amazonvideo.livingroom", "jhs" to "in.startv.hotstar", "snl" to "com.sonyliv",
    "zee" to "com.graymatrix.did", "atp" to "com.apple.atve.androidtv.appletv"
)

/** Services whose app is installed, in preference order: titles from an uninstalled app are not shown. */
fun playableServices(installed: Set<String>): List<String> = VIDEO_SERVICES.filter { SERVICE_PACKAGES[it] in installed }

/**
 * The services playable on this TV right now. Read when titles are shown, never when they are fetched or stored,
 * so reinstalling an app brings its titles straight back. Until the app list is known, every service counts.
 */
object Playable {
    private val state = MutableStateFlow(VIDEO_SERVICES)
    val services: StateFlow<List<String>> = state
    fun setInstalled(installed: Set<String>) { state.value = playableServices(installed) }
}

/** The offer to open for [title]: on an installed app, in one of [langs]. */
fun playableOffer(title: Title, langs: Set<String>, services: List<String> = Playable.services.value): Offer? =
    bestOffer(title, langs, services)
