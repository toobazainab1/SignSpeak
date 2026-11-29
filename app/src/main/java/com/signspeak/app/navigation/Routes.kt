package com.signspeak.app.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TRANSLATE = "translate"
    const val LEARN_SIGNS = "learn_signs"
    const val SIGN_DETAIL = "sign_detail/{signId}"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val HELP = "help"
    const val ABOUT = "about"

    fun signDetail(signId: String) = "sign_detail/$signId"
}
