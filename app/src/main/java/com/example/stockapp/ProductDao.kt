package com.example.stockapp

interface ProductDao {
    fun insert(product: Product): Long
    fun delete(id: Int): Int
    fun update(product: Product): Int
    fun getAll(): List<Product>
}
