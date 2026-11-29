package com.ppk.easytopup.feature.topup.domain.usecase

import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import com.ppk.easytopup.feature.topup.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow

class ObserveCatalogUseCase(private val repository: CatalogRepository) {
    operator fun invoke(): Flow<List<IspCatalog>> = repository.observeCatalog()
}
