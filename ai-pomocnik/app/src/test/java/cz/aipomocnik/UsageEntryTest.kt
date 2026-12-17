package cz.aipomocnik

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageEntryTest {
    @Test
    fun cenaSonnetu() {
        // 1 000 000 vstup × $2 + 100 000 výstup × $10 = $2 + $1
        val e = UsageEntry(0, "claude-sonnet-5-5", true, 1_000_000, 0, 0, 100_000, 0)
        assertEquals(3.0, e.costUsd, 1e-9)
    }

    @Test
    fun zapisACteniRadku() {
        val e = UsageEntry(1734430000000, "claude-sonnet-5-5", true, 1523, 10, 20, 4210, 12345)
        assertEquals(e, UsageEntry.fromLine(e.toLine()))
    }
}
