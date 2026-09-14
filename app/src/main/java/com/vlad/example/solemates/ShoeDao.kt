package com.vlad.example.vladislavzolotukhin_e_commercestore

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ShoeDao {
    @Insert
    fun insertShoe(shoe : Shoe)
    @Insert
    fun insertAll(shoe : List<Shoe>)
    @Query("Select * from shoe")
    fun retrieveAll() : List<Shoe>
    @Query("SELECT * FROM shoe WHERE name LIKE :name") // updated to remove LIMIT 1
    fun findByName(name: String): List<Shoe> // might not find anything or might find multiple products
    @Query("SELECT * FROM shoe WHERE price BETWEEN :low AND :high")
    fun findByPrice(low: Double, high: Double): List<Shoe> // both these queries can return multiple objects
    @Query(value="SELECT * FROM shoe WHERE type LIKE :type")
    fun findByCategory(type : String): List<Shoe>
    @Query("DELETE FROM Shoe")
    fun deleteAll()
    @Query("SELECT * FROM shoe WHERE name LIKE :name AND (:type = 'All' OR type LIKE :type)")
    fun search(name: String, type: String): List<Shoe>


}