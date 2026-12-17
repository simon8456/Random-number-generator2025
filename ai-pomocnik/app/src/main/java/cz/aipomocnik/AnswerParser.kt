package cz.aipomocnik

/** Pozná, jestli celá odpověď je jen jedno písmeno a–f (úloha s výběrem odpovědí). */
object AnswerParser {
    private val letterAnswer = Regex(
        // volitelně "1." / "1)"; volitelně "Odpověď:" / "Správná odpověď je";
        // pak písmeno a–f (i v závorce) a případně krátký text možnosti za ")", "." nebo ":".
        """^(?:\d+\s*[.)]\s*)?(?:(?:správná\s+)?odpověď\s*(?:je)?\s*[:\-–]?\s*)?\(?([a-f])\)?(?:[.):]\s*.{0,80})?$""",
        setOf(RegexOption.IGNORE_CASE),
    )

    /** Vrátí velké písmeno A–F, nebo null, když odpověď není jedno písmeno. */
    fun letter(answer: String): Char? {
        val clean = answer.replace("*", "").trim()
        if (clean.isEmpty() || clean.contains('\n')) return null
        val m = letterAnswer.matchEntire(clean) ?: return null
        return m.groupValues[1].uppercase().first()
    }
}
