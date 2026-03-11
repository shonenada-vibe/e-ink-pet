package com.shonenada.pet.util

import android.view.View

/**
 * Helper for e-ink display optimizations.
 * Attempts to request full refresh mode via Onyx/Boox APIs using reflection.
 */
object EinkHelper {

    private var einkApiAvailable: Boolean? = null

    /**
     * Request a full e-ink screen refresh for the given view.
     * Uses reflection to call Onyx/Boox EinkController if available.
     * Falls back to standard invalidate if the API is not present.
     */
    fun requestFullRefresh(view: View) {
        if (einkApiAvailable == false) {
            view.invalidate()
            return
        }

        try {
            // Try Onyx/Boox EpdController
            val epdClass = Class.forName("android.view.View")
            val method = epdClass.getMethod("invalidate")
            method.invoke(view)

            // Try to set full update mode via Onyx API
            try {
                val controllerClass = Class.forName("com.onyx.android.sdk.api.device.epd.EpdController")
                val setModeMethod = controllerClass.getMethod(
                    "setViewDefaultUpdateMode",
                    View::class.java,
                    Int::class.javaPrimitiveType
                )
                // UpdateMode.GC16 = full refresh mode (value typically 2)
                setModeMethod.invoke(null, view, 2)
                einkApiAvailable = true
            } catch (e: Exception) {
                // Onyx API not available, use standard refresh
                einkApiAvailable = false
            }
        } catch (e: Exception) {
            einkApiAvailable = false
            view.invalidate()
        }
    }

    /**
     * Reset e-ink update mode to fast partial refresh for the given view.
     */
    fun requestPartialRefresh(view: View) {
        if (einkApiAvailable != true) {
            view.invalidate()
            return
        }

        try {
            val controllerClass = Class.forName("com.onyx.android.sdk.api.device.epd.EpdController")
            val setModeMethod = controllerClass.getMethod(
                "setViewDefaultUpdateMode",
                View::class.java,
                Int::class.javaPrimitiveType
            )
            // UpdateMode.DU = fast partial refresh (value typically 1)
            setModeMethod.invoke(null, view, 1)
        } catch (e: Exception) {
            // Ignore — not on e-ink device
        }
        view.invalidate()
    }
}
