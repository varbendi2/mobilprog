package com.example.productregistry.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val dao: ProductDao) {

    companion object {
        fun from(context: Context): ProductRepository =
            ProductRepository(AppDatabase.get(context).productDao())
    }

    fun getAll(): Flow<List<Product>> = dao.getAll()

    suspend fun getById(id: Long): Product? = dao.getById(id)

    suspend fun insertIfValid(
        name: String,
        priceText: String,
        quantityText: String
    ): Result<Unit> {
        val n = name.trim()
        if (n.isEmpty()) return Result.failure(IllegalArgumentException("A név nem lehet üres."))

        val price = priceText.toIntOrNull()
            ?: return Result.failure(IllegalArgumentException("Az árnak egész számnak kell lennie."))
        if (price <= 0) return Result.failure(IllegalArgumentException("Az árnak pozitívnak kell lennie."))

        val qty = quantityText.toIntOrNull()
            ?: return Result.failure(IllegalArgumentException("A mennyiségnek egész számnak kell lennie."))
        if (qty < 0) return Result.failure(IllegalArgumentException("A mennyiség nem lehet negatív."))

        val existing = dao.countByName(n)
        if (existing > 0) {
            return Result.failure(IllegalArgumentException("Már létezik ilyen nevű termék."))
        }

        val product = Product(
            name = n,
            price = price,
            quantity = qty
        )
        dao.insert(product)
        return Result.success(Unit)
    }

    suspend fun updateIfValid(
        id: Long,
        name: String,
        priceText: String,
        quantityText: String
    ): Result<Unit> {
        val existingProduct = dao.getById(id)
            ?: return Result.failure(IllegalArgumentException("A termék nem található."))

        val n = name.trim()
        if (n.isEmpty()) return Result.failure(IllegalArgumentException("A név nem lehet üres."))

        val price = priceText.toIntOrNull()
            ?: return Result.failure(IllegalArgumentException("Az árnak egész számnak kell lennie."))
        if (price <= 0) return Result.failure(IllegalArgumentException("Az árnak pozitívnak kell lennie."))

        val qty = quantityText.toIntOrNull()
            ?: return Result.failure(IllegalArgumentException("A mennyiségnek egész számnak kell lennie."))
        if (qty < 0) return Result.failure(IllegalArgumentException("A mennyiség nem lehet negatív."))

        val existingWithName = dao.countByNameExcludingId(n, id)
        if (existingWithName > 0) {
            return Result.failure(IllegalArgumentException("Már létezik másik termék ezen a néven."))
        }

        val updated = existingProduct.copy(
            name = n,
            price = price,
            quantity = qty
        )
        dao.update(updated)
        return Result.success(Unit)
    }

    suspend fun deleteById(id: Long): Result<Unit> {
        dao.deleteById(id)
        return Result.success(Unit)
    }
}
