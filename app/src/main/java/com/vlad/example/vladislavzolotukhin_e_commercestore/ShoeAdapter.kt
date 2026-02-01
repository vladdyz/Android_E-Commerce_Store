package com.vlad.example.vladislavzolotukhin_e_commercestore

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import coil.load


/*
 * Adapter for E-Commerce Products (Different types of Shoes, Care products, Laces, etc)
 * Designed following the lecture code implementation
 */
class ShoeAdapter(private val context : Context, private var productList : ArrayList<Shoe>, private val listener: OnProductClickListener) : RecyclerView.Adapter<ShoeAdapter.ViewHolder>() {
    private val quantities = MutableList(productList.size) { 1 } // we dont store quantity in the Shoe class itself as it exists independently
                                                                        // instead use a local variable to give visual context in the listitem
                                                                        // that way it can dynamically change for each item in the list (+/-)
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.list_item,parent ,false)
        return ViewHolder(view)
    }


    fun updateData(newList: List<Shoe>) {
        productList = ArrayList(newList)
        // need to actually refresh the data...
        // not updating the quantities also caused it to crash
        quantities.clear()
        quantities.addAll(List(productList.size) { 1 })
        notifyDataSetChanged()
    }

    interface OnProductClickListener {
        fun onAddToCart(shoe: Shoe, quantity: Int)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        //holder.imageView.setImageResource(productList[position].imgUrl)
        // need a way to retrieve an image without storing it in the DB, use URL string and coil
        val imageString = productList[position].imgUrl
        holder.imageView.load(imageString){}
        holder.title.text = productList[position].name
        holder.description.text = productList[position].description
        //holder.price.text = productList[position].price.toString()
        holder.price.text = "$${productList[position].price}"
        holder.qty.text = quantities[position].toString()




        // event listeners on the buttons
        holder.minusIcon.setOnClickListener {
            // qty value cant be 0, decrement only if its greater than 1 and if decremented update the visual
            if(quantities[position] > 1) {
                quantities[position]--
                holder.qty.text = quantities[position].toString()
            }
        }
        holder.plusIcon.setOnClickListener {
            // put a cap on same product, otherwise the wrap content might behave weird in the UI (user can add 999+ etc)
            if (quantities[position] < 10) {
                quantities[position]++
                holder.qty.text = quantities[position].toString()
            }
            else {
                // best to inform the user why the increment doesn't work if they try to add too much product
                Toast.makeText(context, "Product quantity can't exceed 10 units", Toast.LENGTH_SHORT).show()
            }
        }
        holder.btnCart.setOnClickListener {
            // intent
            // putextras
            // shoe object > send to cart screen
            // can also do a toast message confirmation : Toast.makeText(context, "${productList[position].title} added to cart", Toast.LENGTH_SHORT).show()



            listener.onAddToCart(productList[position], quantities[position])
        }

    }

    override fun getItemCount(): Int {
        return productList.size
    }

    class ViewHolder(view : View) : RecyclerView.ViewHolder(view){
        val imageView : ImageView = view.findViewById(R.id.imageView)
        val title : TextView = view.findViewById(R.id.productNameLabel)
        val description : TextView = view.findViewById(R.id.productDescriptionLabel)
        val price : TextView = view.findViewById(R.id.productPriceLabel)
        val minusIcon : ImageView = view.findViewById(R.id.imageView2)
        val plusIcon : ImageView = view.findViewById(R.id.cartPlusIcon)
        val btnCart : Button = view.findViewById(R.id.btnProductAddToCart)
        val qty : TextView = view.findViewById(R.id.productQty)

    }

    fun setCartQuantities(qtyMap: Map<Int, Int>) {
        quantities.clear()

        for (shoe in productList) {
            val qty = qtyMap[shoe.uid]
            if (qty != null) {
                quantities.add(qty)
            } else {
                quantities.add(1)
            }
        }

        notifyDataSetChanged()
    }



}