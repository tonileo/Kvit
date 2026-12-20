package hr.kvit.ui.format

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatTest {

    private val hr = Locale.forLanguageTag("hr-HR")

    @Test
    fun formatiraCenteUValutuSDecimalnimZarezom() {
        assertEquals("24,50 €", formatMoney(2450, "€", hr))
    }

    @Test
    fun grupiraTisucice() {
        assertEquals("1.234,05 €", formatMoney(123405, "€", hr))
    }

    @Test
    fun nulaSeFormatiraSDvijeDecimale() {
        assertEquals("0,00 EUR", formatMoney(0, "EUR", hr))
    }

    @Test
    fun negativniIznos() {
        assertEquals("-3,07 €", formatMoney(-307, "€", hr))
    }

    @Test
    fun praznaValutaNemaRazmakNaKraju() {
        assertEquals("5,00", formatMoney(500, "", hr))
    }
}
