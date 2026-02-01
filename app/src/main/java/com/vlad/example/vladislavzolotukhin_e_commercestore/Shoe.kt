package com.vlad.example.vladislavzolotukhin_e_commercestore

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Shoe (
    @PrimaryKey(autoGenerate = true)
    val uid: Int = 0,
    @ColumnInfo(name="Name")
    val name : String,
    val imgUrl : String,
    val description : String,
    val price : Double,
    val type : String, // the classification of the product (Running shoe, casual wear, outdoors, etc)
)
{}