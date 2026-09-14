package com.vlad.example.vladislavzolotukhin_e_commercestore

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors

const val ONTARIO_HST_RATE = 0.13

class CartActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var cartDao: CartDao
    private lateinit var adapter: CartAdapter

    // first I created a new executor for each task, but it gets reused too often here
    // this caused slowed down performance
    // all operations now use only one executor and performs them sequentially
    val executor = Executors.newSingleThreadExecutor()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cart)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tvSubTotalLabel)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        db = AppDatabase.getDatabase(this)
        cartDao = db.cartDao()
        val recyclerView : RecyclerView = findViewById(R.id.recyclerViewCart)


        adapter = CartAdapter(
            this,
            mutableListOf(),
            { handleIncreaseQty(it) },
            { handleDecreaseQty(it) },
            { handleRemoveItem(it) }
        )
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
        loadCart()

        val btnCart : Button = findViewById(R.id.btnBack)
        btnCart.setOnClickListener {
//            val intent = Intent(this, MainActivity::class.java)
//            startActivity(intent)
            finish()
        }

        val btnCheckout : Button = findViewById(R.id.btnCheckout)
        btnCheckout.setOnClickListener {
            val tvTotalValue : TextView = findViewById(R.id.tvTotalValue)
            val tvTotalText = tvTotalValue.text.toString()
            // this is probably overengineered and caused my app to crash a few times so I just removed it
            // otherwise need to perform text > double conversion, conditional statement, try...catch block...etc.
            //val total = tvTotalText.toDouble()
            //
            if (tvTotalText == "$0.00") {
                Toast.makeText(this, "You don't have any items to check out", Toast.LENGTH_SHORT).show()
            }
            else {
                Toast.makeText(
                    this,
                    "Your total value is ${tvTotalText}. Thank you for shopping with us!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }


    }

    private fun loadCart() {
        executor.execute {
            val items = cartDao.retrieveAll()

            val subtotal = items.sumOf { it.price * it.qty }
            val tax = subtotal * ONTARIO_HST_RATE
            val total = subtotal + tax
            val tvSubTotalValue : TextView = findViewById(R.id.tvSubTotalValue)
            val tvTaxValue : TextView = findViewById(R.id.tvTaxValue)
            val tvTotalValue : TextView = findViewById(R.id.tvTotalValue)

            runOnUiThread {
                adapter.updateData(items)
                tvSubTotalValue.text = "$%.2f".format(subtotal)
                tvTaxValue.text = "$%.2f".format(tax)
                tvTotalValue.text = "$%.2f".format(total)
            }
        }
    }

    private fun handleIncreaseQty(item: Cart) {
        if (item.qty >= 10) {
            Toast.makeText(this, "Max quantity is 10", Toast.LENGTH_SHORT).show()
            return
        }

        executor.execute {
            cartDao.updateQuantity(item.productId, item.qty + 1)
            loadCart()
        }
    }

    private fun handleDecreaseQty(item: Cart) {
        if (item.qty <= 1) return

        executor.execute {
            cartDao.updateQuantity(item.productId, item.qty - 1)
            loadCart()
        }
    }

    private fun handleRemoveItem(item: Cart) {
        executor.execute {
            cartDao.delete(item)
            loadCart()
        }
    }



}