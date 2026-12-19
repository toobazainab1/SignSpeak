package com.signspeak.app.data.local

import android.content.Context

/** Remembers whether the user has already seen the onboarding screens. */
class OnboardingPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("signspeak_prefs", Context.MODE_PRIVATE)

    var completed: Boolean
        get() = prefs.getBoolean(KEY_DONE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_DONE, value).apply()
        }

    private companion object {
        const val KEY_DONE = "onboarding_done"
    }
}
