package com.belongi.mobile.feature.item.domain.usecase

import com.belongi.mobile.feature.item.domain.repository.ItemRepository
import javax.inject.Inject

class DeleteItemUseCase @Inject constructor(
    private val repository: ItemRepository
) {
    suspend operator fun invoke(id: Long): Result<Unit> =
        repository.deleteItem(id)
}
