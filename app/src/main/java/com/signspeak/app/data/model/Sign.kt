package com.signspeak.app.data.model

data class Sign(
    val id: String,          // used in navigation, e.g. "hello"
    val label: String,       // text shown / spoken, e.g. "Hello"
    val description: String  // "how to perform" text for Learn Signs
)

// TODO (Tooba): finalize this list once you decide the supported signs.
// The ML model's output labels must match these labels EXACTLY.
// The descriptions below are placeholders: verify each against the real sign before release.
object SignCatalog {
    val signs: List<Sign> = listOf(
        Sign("hello", "Hello", "Open palm facing forward, wave gently."),
        Sign("thanks", "Thank you", "Flat hand from chin moving forward and down."),
        Sign("yes", "Yes", "Closed fist nodding up and down."),
        Sign("no", "No", "Index and middle finger tap against thumb."),
        Sign("please", "Please", "Flat hand circling on the chest."),
        Sign("help", "Help", "Fist resting on open palm, lift both upward.")
    )

    fun byId(id: String): Sign? = signs.firstOrNull { it.id == id }
}
