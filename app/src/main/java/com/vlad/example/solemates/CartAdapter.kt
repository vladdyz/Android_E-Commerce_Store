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
import java.util.concurrent.Executors

class CartAdapter(
    private val context: Context,
    private var cartItems: MutableList<Cart>,
    // moved database operations into Activity from adapter and using more callbacks
    private val onIncreaseQty: (Cart) -> Unit,
    private val onDecreaseQty: (Cart) -> Unit,
    private val onRemoveItem: (Cart) -> Unit,
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.cart_item, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = cartItems.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = cartItems[position]

        // Using coil to load image from url string, same as ShoeAdapter
        holder.imageView.load(item.imgUrl)
        holder.tvName.text = item.name
        holder.tvPrice.text = "$${item.price}"
        holder.tvQty.text = item.qty.toString()
        holder.tvTotalPrice.text = "$%.2f".format(item.qty * item.price)

        // initially I had the onclick listeners performing database operations here
        // this was not in accordance to best practices and caused unexpected behavior
        // i tried to refactor them to use callbacks instead (previously I used a callback only for when a cart changes)

        holder.btnMinus.setOnClickListener {
            onDecreaseQty(item)
        }

        holder.btnPlus.setOnClickListener {
            onIncreaseQty(item)
        }

        holder.btnRemove.setOnClickListener {
            onRemoveItem(item)
        }

    }



    fun updateData(newList: List<Cart>) {
        cartItems = newList.toMutableList()
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView6)
        val btnMinus: ImageView = view.findViewById(R.id.cartMinusIcon)
        val btnPlus: ImageView = view.findViewById(R.id.cartPlusIcon)
        val tvQty: TextView = view.findViewById(R.id.productQty2)
        val tvName: TextView = view.findViewById(R.id.tvProductName)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvTotalPrice: TextView = view.findViewById(R.id.totalProductPrice)
        val btnRemove: Button = view.findViewById(R.id.btnRemoveCart)
    }
}

