package cz.aipomocnik

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnswerParserTest {
    @Test
    fun poznaJednoPismeno() {
        for ((input, expected) in listOf(
            "C" to 'C', "c" to 'C', " b. " to 'B', "(d)" to 'D', "a)" to 'A',
            "**E**" to 'E', "f" to 'F', "Odpověď: B" to 'B', "Správná odpověď je d" to 'D',
            "1) C" to 'C', "1. a" to 'A', "c) 42 cm" to 'C', "B: Praha" to 'B',
        )) {
            assertEquals("vstup: '$input'", expected, AnswerParser.letter(input))
        }
    }

    @Test
    fun ostatniNeniPismeno() {
        for (input in listOf(
            "", "G", "x = 5", "Ahoj", "42", "abc", "Big Ben",
            "1) B\n2) C", "Odpověď je 12 cm", "a b",
        )) {
            assertNull("vstup: '$input'", AnswerParser.letter(input))
        }
    }
}
