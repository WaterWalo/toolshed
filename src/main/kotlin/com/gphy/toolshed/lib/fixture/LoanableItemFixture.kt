package com.gphy.toolshed.lib.fixture

import com.gphy.toolshed.item.domain.ItemCategory
import com.gphy.toolshed.item.domain.LoanableItem
import com.gphy.toolshed.item.domain.LoanableItemId

class LoanableItemFixture : FixtureBuilder<LoanableItem>() {
    private var id: LoanableItemId = LoanableItemId.new()
    private var name: String = DEFAULT_NAME
    private var category: ItemCategory = DEFAULT_CATEGORY
    private var replacementCostCents: Long = DEFAULT_REPLACEMENT_COST_CENTS

    fun withId(id: LoanableItemId): LoanableItemFixture {
        this.id = id

        return this
    }

    fun withName(name: String): LoanableItemFixture {
        this.name = name

        return this
    }

    fun withCategory(category: ItemCategory): LoanableItemFixture {
        this.category = category

        return this
    }

    fun withReplacementCostCents(replacementCostCents: Long): LoanableItemFixture {
        this.replacementCostCents = replacementCostCents

        return this
    }

    override fun build(): LoanableItem {
        return LoanableItem(
            id = id,
            name = name,
            category = category,
            replacementCostCents = replacementCostCents,
        )
    }

    companion object {
        const val DEFAULT_NAME = "Cordless drill"
        const val DEFAULT_REPLACEMENT_COST_CENTS = 12_900L
        val DEFAULT_CATEGORY = ItemCategory.POWER_TOOL
    }
}

fun loanableItemFixture(): LoanableItem {
    return LoanableItemFixture().build()
}

fun loanableItemFixture(init: LoanableItemFixture.() -> Unit): LoanableItem {
    val fixture = LoanableItemFixture()
    fixture.init()

    return fixture.build()
}
