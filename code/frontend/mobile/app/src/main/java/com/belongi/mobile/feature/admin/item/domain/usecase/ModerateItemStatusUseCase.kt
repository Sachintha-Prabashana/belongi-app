package com.belongi.mobile.feature.admin.item.domain.usecase

import com.belongi.mobile.feature.admin.item.domain.repository.AdminItemRepository
import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.model.ItemDomainException
import com.belongi.mobile.feature.item.domain.model.ItemFailure
import com.belongi.mobile.feature.item.domain.model.ItemStatus
import javax.inject.Inject

class ModerateItemStatusUseCase @Inject constructor(
    private val repository: AdminItemRepository
) {
    suspend operator fun invoke(
        id: Long,
        targetStatus: ItemStatus
    ): Result<ItemDetail> {
        if (targetStatus != ItemStatus.OPEN &&
            targetStatus != ItemStatus.CLOSED &&
            targetStatus != ItemStatus.REMOVED
        ) {
            return Result.failure(ItemDomainException(ItemFailure.INVALID_INPUT))
        }
        return repository.moderateItemStatus(id = id, status = targetStatus)
    }
}
