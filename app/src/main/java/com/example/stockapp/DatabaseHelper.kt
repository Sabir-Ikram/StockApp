package com.example.stockapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION), ProductDao {

    companion object {
        private const val DATABASE_NAME = "stock.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_PRODUCT = "product"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_QUANTITY = "quantity"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE " + TABLE_PRODUCT + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_QUANTITY + " INTEGER" + ")")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCT")
        onCreate(db)
    }

    override fun insert(product: Product): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, product.name)
            put(COLUMN_QUANTITY, product.quantity)
        }
        val id = db.insert(TABLE_PRODUCT, null, values)
        db.close()
        return id
    }

    override fun delete(id: Int): Int {
        val db = this.writableDatabase
        val rowsAffected = db.delete(TABLE_PRODUCT, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
        return rowsAffected
    }

    override fun update(product: Product): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, product.name)
            put(COLUMN_QUANTITY, product.quantity)
        }
        val rowsAffected = db.update(TABLE_PRODUCT, values, "$COLUMN_ID = ?", arrayOf(product.id.toString()))
        db.close()
        return rowsAffected
    }

    override fun getAll(): List<Product> {
        val productList = ArrayList<Product>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCT", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
                val quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY))
                productList.add(Product(id, name, quantity))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return productList
    }
}
