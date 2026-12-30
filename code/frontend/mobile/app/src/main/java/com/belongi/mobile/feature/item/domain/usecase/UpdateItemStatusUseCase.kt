package com.belongi.mobile.feature.item.domain.usecase

import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class UpdateItemStatusUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(
        id: Long,
        targetStatus: ItemStatus
    ): Result<ItemDetail> {
        if (targetStatus != ItemStatus.OPEN && targetStatus != ItemStatus.CLOSED) {
            return Result.failure(ItemDomainException(ItemFailure.INVALID_INPUT))
        }
        return repository.updateItemStatus(id = id, status = targetStatus)
    }
}
