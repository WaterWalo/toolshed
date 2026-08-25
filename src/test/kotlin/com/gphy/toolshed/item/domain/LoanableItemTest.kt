package com.gphy.toolshed.item.domain

import com.gphy.toolshed.lib.fixture.loanableItemFixture
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class LoanableItemTest {
    @Test
    fun `when adding an item to the shed, should keep its name, category and replacement cost`() {
        val item =
            LoanableItem.create(
                name = ITEM_NAME,
                category = ItemCategory.LADDER,
                replacementCostCents = REPLACEMENT_COST_CENTS,
            )

        assertThat(item.name).isEqualTo(ITEM_NAME)
        assertThat(item.category).isEqualTo(ItemCategory.LADDER)
        assertThat(item.replacementCostCents).isEqualTo(REPLACEMENT_COST_CENTS)
    }

    @Test
    fun `given a blank name, when building an item, should throw`() {
        assertThrows<IllegalArgumentException> {
            loanableItemFixture { withName(BLANK_NAME) }
        }
    }

    @Test
    fun `given a replacement cost of zero, when building an item, should throw`() {
        assertThrows<IllegalArgumentException> {
            loanableItemFixture { withReplacementCostCents(NO_REPLACEMENT_COST) }
        }
    }

    companion object {
        private const val ITEM_NAME = "Extension ladder"
        private const val BLANK_NAME = "   "
        private const val REPLACEMENT_COST_CENTS = 24_500L
        private const val NO_REPLACEMENT_COST = 0L
    }
}
