package com.gphy.toolshed.item.infra

import com.gphy.toolshed.item.domain.ItemCategory
import com.gphy.toolshed.item.domain.LoanableItemId
import java.time.Instant

data class LoanableItemModel(
    val id: LoanableItemId,
    val name: String,
    val category: ItemCategory,
    val replacementCostCents: Long,
    val deletedAt: Instant?,
)
