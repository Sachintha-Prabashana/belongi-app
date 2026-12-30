package com.belongi.mobile.feature.item.domain.usecase

import com.belongi.mobile.feature.item.domain.model.ItemDetail
import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class GetItemDetailUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(id: Long): Result<ItemDetail> =
        repository.getItemById(id)
}
