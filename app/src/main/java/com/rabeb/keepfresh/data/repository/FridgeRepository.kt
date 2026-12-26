package com.rabeb.keepfresh.data.repository

import com.rabeb.keepfresh.data.local.Product
import com.rabeb.keepfresh.data.local.ProductDao
import com.rabeb.keepfresh.data.local.ProductStatus
import com.rabeb.keepfresh.data.local.toDomain
import com.rabeb.keepfresh.data.local.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FridgeRepository(
    private val productDao: ProductDao
) {

    fun observeProducts(): Flow<List<Product>> =
        productDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    fun observeProductsByStatus(status: ProductStatus): Flow<List<Product>> =
        productDao.observeByStatus(status).map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun getProductById(id: Long): Product? =
        productDao.getById(id)?.toDomain()

    suspend fun addProduct(product: Product): Long =
        productDao.insert(product.toEntity())

    suspend fun updateProduct(product: Product) {
        productDao.update(product.toEntity())
    }

    suspend fun updateQuantity(id: Long, quantity: Int) {
        productDao.updateQuantity(id, quantity)
    }

    suspend fun updateStatus(id: Long, status: ProductStatus) {
        productDao.updateStatus(id, status)
    }

    suspend fun deleteProduct(id: Long) {
        productDao.deleteById(id)
    }

    suspend fun seedIfEmpty(samples: List<Product>) {
        if (productDao.countAll() == 0 && samples.isNotEmpty()) {
            productDao.insertAll(samples.map { it.toEntity() })
        }
    }
}
