package hr.kvit.ui.expenseform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseFormValidatorTest {

    private fun validState() = ExpenseFormUiState(
        isLoading = false,
        description = "Večera",
        amountInput = "100,00",
        paidByMemberId = 1L,
        participantIds = setOf(1L, 2L),
    )

    @Test
    fun parseAmount_acceptsCommaAndDot() {
        assertEquals(1050L, parseAmountToCents("10,5"))
        assertEquals(1050L, parseAmountToCents("10.50"))
        assertEquals(1000L, parseAmountToCents("10"))
    }

    @Test
    fun parseAmount_rejectsInvalid() {
        assertNull(parseAmountToCents(""))
        assertNull(parseAmountToCents("."))
        assertNull(parseAmountToCents("10,555"))
    }

    @Test
    fun validForm_hasNoErrors() {
        assertFalse(validateExpenseForm(validState()).hasErrors)
    }

    @Test
    fun blankDescription_isError() {
        assertNotNull(validateExpenseForm(validState().copy(description = "  ")).description)
    }

    @Test
    fun zeroOrEmptyAmount_isError() {
        assertNotNull(validateExpenseForm(validState().copy(amountInput = "")).amount)
        assertNotNull(validateExpenseForm(validState().copy(amountInput = "0")).amount)
    }

    @Test
    fun noParticipants_isError() {
        assertNotNull(validateExpenseForm(validState().copy(participantIds = emptySet())).participants)
    }

    @Test
    fun manualSplit_sumMustEqualAmount() {
        val state = validState().copy(
            splitMode = SplitMode.MANUAL,
            manualShareInputs = mapOf(1L to "60", 2L to "30"),
        )
        assertNotNull(validateExpenseForm(state).manualShares)

        val ok = state.copy(manualShareInputs = mapOf(1L to "60", 2L to "40"))
        assertNull(validateExpenseForm(ok).manualShares)
    }

    @Test
    fun errorsHiddenUntilShowErrors() {
        val state = validState().copy(description = "")
        assertFalse(state.errors.hasErrors)
        assertTrue(state.copy(showErrors = true).errors.hasErrors)
    }
}
