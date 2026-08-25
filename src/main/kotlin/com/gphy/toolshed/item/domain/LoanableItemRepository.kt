package com.gphy.toolshed.item.domain

interface LoanableItemRepository {
    fun findById(id: LoanableItemId): LoanableItem?

    fun save(item: LoanableItem)
}

fun LoanableItemRepository.getById(id: LoanableItemId): LoanableItem {
    return findById(id) ?: throw LoanableItemNotFoundException(id)
}
