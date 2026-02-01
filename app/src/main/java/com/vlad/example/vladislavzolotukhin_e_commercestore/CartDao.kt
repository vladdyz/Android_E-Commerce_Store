package com.vlad.example.vladislavzolotukhin_e_commercestore

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface CartDao {
    @Insert
    fun insertCart(cart : Cart)
    @Query("Select * from cart")
    fun retrieveAll() : List<Cart>
    @Query("UPDATE Cart SET qty = :qty WHERE productId = :productId")
    fun updateQuantity(productId: Int, qty: Int)
    @Update
    fun update(cart: Cart)
    @Delete
    fun delete(cart: Cart)
    @Query("SELECT * FROM Cart WHERE productId = :shoeId LIMIT 1") // for synchronizing quantities
    fun findCartItem(shoeId: Int): Cart?
    // for exiting the app, wipe the database entirely
    @Query("DELETE FROM cart")
    fun deleteAll()
    // to synchronize the quantities in the Cart screen list and the MainActivity products list
}