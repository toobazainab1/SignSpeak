package com.signspeak.app.data.model

data class Sign(
    val id: String,            // MUST equal the model's label in labels.txt, e.g. "thankyou"
    val label: String,         // nice text for the UI, e.g. "Thank you"
    val category: String,
    val howTo: List<String>,   // step by step instructions
    val tip: String
)

// Signs follow common American Sign Language (ASL) usage. Please double check each
// description against a trusted ASL video source before the final demo.
object SignCatalog {
    val signs: List<Sign> = listOf(
        Sign("hello", "Hello", "Greetings",
            listOf("Hold your hand flat with the fingers together.",
                "Touch your fingertips to your forehead, near the temple.",
                "Move the hand outward and slightly forward, like a relaxed salute."),
            "Keep the movement small and friendly."),
        Sign("bye", "Bye", "Greetings",
            listOf("Raise your open hand with the palm facing the other person.",
                "Keep your fingers together.",
                "Fold the fingers down and up a few times, like a wave."),
            "A normal wave from the wrist also works."),
        Sign("thankyou", "Thank you", "Greetings",
            listOf("Hold your hand flat with the fingertips touching your chin.",
                "Move the hand forward and down, towards the person you are thanking."),
            "Smile while you sign it."),
        Sign("please", "Please", "Greetings",
            listOf("Place your flat hand on your chest.",
                "Rub it in a slow circle."),
            "Use a soft, gentle expression."),
        Sign("morning", "Morning", "Greetings",
            listOf("Hold one forearm flat in front of your body, like the horizon.",
                "Place your other hand in the bend of that elbow.",
                "Raise the hand upward like the sun rising."),
            "Imagine the sun coming up over your arm."),
        Sign("night", "Night", "Greetings",
            listOf("Hold one forearm flat in front of your body, like the horizon.",
                "Curve your other hand and hold it above that forearm.",
                "Arc it down over the forearm, like the sun setting."),
            "This is the opposite movement of Morning."),
        Sign("yes", "Yes", "Answers",
            listOf("Make a fist.",
                "Nod the fist up and down, like a head nodding."),
            "Keep your wrist loose."),
        Sign("no", "No", "Answers",
            listOf("Hold your index and middle fingers out together, with the thumb below.",
                "Tap the two fingers against the thumb a couple of times."),
            "Shake your head slightly as you sign it."),
        Sign("fine", "Fine", "Answers",
            listOf("Open your hand with the fingers spread and the thumb pointing up.",
                "Touch your thumb to your chest and move the hand slightly forward."),
            "Keep your shoulders relaxed."),
        Sign("where", "Where", "Questions",
            listOf("Raise your index finger with the other fingers closed.",
                "Shake the finger from side to side."),
            "Raise your eyebrows to show you are asking."),
        Sign("who", "Who", "Questions",
            listOf("Make an L shape with your thumb and index finger.",
                "Rest the thumb against your chin.",
                "Bend and straighten the index finger a few times."),
            "Keep your hand close to your mouth."),
        Sign("why", "Why", "Questions",
            listOf("Touch your fingertips to your forehead.",
                "Pull the hand away while changing it into a Y shape: thumb and little finger out."),
            "Frown slightly to show a question."),
        Sign("wait", "Wait", "Needs",
            listOf("Hold both hands out in front of you with the palms facing up.",
                "Wiggle your fingers gently."),
            "Hold the hands steady while the fingers move."),
        Sign("hungry", "Hungry", "Needs",
            listOf("Curve your hand into a C shape.",
                "Place it at the top of your chest.",
                "Move it down towards your stomach."),
            "Keep the C shape the whole way down."),
        Sign("water", "Water", "Needs",
            listOf("Hold up three fingers (index, middle and ring) to make a W.",
                "Tap the index finger side against your chin twice."),
            "Keep the other fingers closed and the tap light.")
    )

    fun byId(id: String): Sign? = signs.firstOrNull { it.id == id }
}
