package hr.kvit.ui.format

import hr.kvit.ui.groupdetail.TransferItem
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class SettlementTextTest {

    private val hr = Locale.forLanguageTag("hr-HR")

    @Test
    fun naslovISvakiPrijenosUZasebnomRedu() {
        val transfers = listOf(
            TransferItem("Ana", "Marko", 2450),
            TransferItem("Ivan", "Marko", 1000),
        )

        val text = buildSettlementText("Ljetovanje", "€", transfers, hr)

        assertEquals(
            "Obračun – Ljetovanje\nAna → Marko: 24,50 €\nIvan → Marko: 10,00 €",
            text,
        )
    }

    @Test
    fun bezPrijenosaPisePodmirenoJe() {
        val text = buildSettlementText("Ljetovanje", "€", emptyList(), hr)

        assertEquals("Obračun – Ljetovanje\nSvi su kvit.", text)
    }
}
