package com.gphy.toolshed.item.infra

import com.gphy.toolshed.item.domain.LoanableItem
import com.gphy.toolshed.item.domain.LoanableItemId
import com.gphy.toolshed.item.domain.LoanableItemRepository
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

@Component
class LoanableItemInMemoryRepository(
    private val loanableItemAssembler: LoanableItemAssembler,
) : LoanableItemRepository {
    private val rows = ConcurrentHashMap<LoanableItemId, LoanableItemModel>()

    override fun findById(id: LoanableItemId): LoanableItem? {
        val model = rows[id] ?: return null

        if (model.deletedAt != null) {
            return null
        }

        return loanableItemAssembler.assemble(model)
    }

    override fun save(item: LoanableItem) {
        rows[item.id] = loanableItemAssembler.disassemble(item)
    }
}
