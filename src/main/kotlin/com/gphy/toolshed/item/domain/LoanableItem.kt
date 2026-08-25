package com.gphy.toolshed.item.domain

data class LoanableItem(
    val id: LoanableItemId,
    val name: String,
    val category: ItemCategory,
    val replacementCostCents: Long,
) {
    init {
        require(name.isNotBlank()) {
            "A loanable item must have a name."
        }

        require(replacementCostCents > 0) {
            "A loanable item replacement cost must be positive."
        }
    }

    companion object {
        fun create(
            name: String,
            category: ItemCategory,
            replacementCostCents: Long,
        ): LoanableItem {
            return LoanableItem(
                id = LoanableItemId.new(),
                name = name,
                category = category,
                replacementCostCents = replacementCostCents,
            )
        }
    }
}
