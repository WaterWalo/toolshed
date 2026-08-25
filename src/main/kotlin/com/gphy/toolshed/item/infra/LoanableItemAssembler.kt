package com.gphy.toolshed.item.infra

import com.gphy.toolshed.item.domain.LoanableItem
import org.springframework.stereotype.Component

@Component
class LoanableItemAssembler {
    fun assemble(model: LoanableItemModel): LoanableItem {
        return LoanableItem(
            id = model.id,
            name = model.name,
            category = model.category,
            replacementCostCents = model.replacementCostCents,
        )
    }

    fun disassemble(item: LoanableItem): LoanableItemModel {
        return LoanableItemModel(
            id = item.id,
            name = item.name,
            category = item.category,
            replacementCostCents = item.replacementCostCents,
            deletedAt = null,
        )
    }
}
