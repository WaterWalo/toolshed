package com.gphy.toolshed.item.domain

import com.gphy.toolshed.lib.DomainException

class LoanableItemNotFoundException(
    itemId: LoanableItemId,
) : DomainException(
        code = "LOANABLE_ITEM_NOT_FOUND",
        message = "No loanable item found for id $itemId.",
    )
