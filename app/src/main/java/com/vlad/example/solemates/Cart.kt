package com.vlad.example.vladislavzolotukhin_e_commercestore

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// a separate class for the items in the user's shopping cart
// this is to adhere to ways in which this would function in a normal database
// as the quantity of the product should exist independently of the product itself and is related to the current user only

@Entity
data class Cart(
    @PrimaryKey(autoGenerate = true)
    val uid: Int = 0,
    // initially I used a productId field as a FK to establish a relation between Cart and Shoe and defined the relation
    // however this is actually really complicated and also requires JOINS and additional data class(es) to handle this
    // ex: CartShoe / CartProduct etc even though its a many-to-one relationship
    // in the end I opted to just duplicate the fields I needed from Shoe into this class for the solution to work
    // even though its not the best practice to duplicate data and i would not do this in a SQL database
    val productId: Int, // this is the shoe uid, like a Foreign Key. Should be unique since no duplicate product entries allowed
                        // if this value repeats across different rows, add the qty together and remove the duplicate(s)
    val name: String,
    val price: Double,
    val imgUrl: String,
    var qty: Int // this has to be mutable otherwise user is not able to increment/decrement from cart :(
){
}