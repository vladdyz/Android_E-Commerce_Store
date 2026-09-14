package com.vlad.example.vladislavzolotukhin_e_commercestore

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.concurrent.Executors
import android.widget.Spinner

class MainActivity : AppCompatActivity(), ShoeAdapter.OnProductClickListener {
    private lateinit var db : AppDatabase
    private lateinit var adapter : ShoeAdapter

    // for the category spinner, its easier to hardcode this
    private val categories = listOf(
        "All",
        "Running Shoes",
        "Casual Wear",
        "Sportswear",
        "Outdoors",
        "Formal Wear",
        "Children's",
        "Platform Shoes",
        "Shoe Care",
        "Insole",
        "Decorative",
        "Tote Bag"
    )
    // Background image (clouds) by Dapo Abideen
    // Taken from Pexels: https://www.pexels.com/photo/wonderful-pink-clouds-in-sky-at-sunset-5677459/
    // Free to Use.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        installSplashScreen()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tvSubTotalLabel)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        val recyclerView : RecyclerView = findViewById(R.id.productListView)
        //val productList : ArrayList<Shoe> = loadInventory()
        //recyclerView.adapter = ShoeAdapter(this, productList, this) // testing to see if products load without db
        adapter = ShoeAdapter(this, ArrayList(), this)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        db = AppDatabase.getDatabase(this)

        Executors.newSingleThreadExecutor().execute {
            // in case the onDestroy lifecycle event isnt called properly during last exit
            // edit: onDestroy and onCreate were causing the cart to empty out unpredictably during the app runtime when user
            // switches between activities. Now instead the cart empties out when the app is first run.
            //db.cartDao().deleteAll()
            //db.shoeDao().deleteAll()

            val dao = db.shoeDao()
            var productsDb = dao.retrieveAll()
            if (productsDb.isEmpty()) {
                dao.insertAll(loadInventory())
                productsDb = dao.retrieveAll()
            }

            // to sync the quantities
            val cartDao = db.cartDao()
            val cartList = db.cartDao().retrieveAll()
            // create a list of quantities
            val qty = cartList.associate { it.productId to it.qty }
            runOnUiThread {
                adapter.updateData(productsDb)
                adapter.setCartQuantities(qty)

            }


        }

        // views for the search filters and buttons
        val spinner = findViewById<Spinner>(R.id.productCategorySpinner)
        val etSearch = findViewById<EditText>(R.id.etProductSearch)
        val clearSearch = findViewById<ImageView>(R.id.imageView5)

        // the category spinner
        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = spinnerAdapter

        clearSearch.setOnClickListener {
            etSearch.text.clear()
        }

        val btnSearch = findViewById<Button>(R.id.btnSearchProducts)

        btnSearch.setOnClickListener {
                val selectedCategory = spinner.selectedItem.toString()
                val searchQuery = etSearch.text.toString().trim()
                val dao = db.shoeDao()


                // If user selects "All" from category and the search field is empty, don't apply any filters
                // use multithreading for this!! performs DB operations
                Executors.newSingleThreadExecutor().execute {
                    val productsDb = dao.retrieveAll() // original unmodified list, returned in case we dont find anything
                    if (selectedCategory == "All" && searchQuery.isEmpty()) {
                        runOnUiThread {
                            adapter.updateData(productsDb)
                        }
                    }

                    // both filters are active
                    var filteredList: List<Shoe> = if (selectedCategory != "All" && searchQuery.isNotEmpty()) {
                        dao.search("%$searchQuery%", selectedCategory)
                    // search for specific product
                    } else if (searchQuery.isNotEmpty()) {
                        // this could be empty if the product doesn't exist (no match on name or wrong category)
                        dao.findByName("%$searchQuery%")
                    // filter products by their type (Running Shoes, Sportswear, etc...)
                    } else if (selectedCategory != "All") {
                        dao.findByCategory(selectedCategory)
                    }
                    else {
                        dao.retrieveAll()
                    }

                    // if the above search filters didn't return any products (ex: a user searched by name and found nothing)
                    // show a toast message and show the default recyclerview list (all products in db)

                    // this now has to sync the quantity with the cart...
                    val cartItems = db.cartDao().retrieveAll()
                    runOnUiThread {

                        val qty = cartItems.associate { it.productId to it.qty }

                        if (filteredList.isEmpty()) {
                            Toast.makeText(this, "Could not find product", Toast.LENGTH_SHORT)
                                .show()
                            spinner.setSelection(0) // reset back to "All" to avoid confusing the user
                            // since no category filter is applied if the search was unsuccessful
                            etSearch.text.clear() // also clear the search text
                            adapter.updateData(productsDb)
                            adapter.setCartQuantities(qty)
                        } else {
                            adapter.updateData(filteredList)
                            adapter.setCartQuantities(qty)
                        }
                    }
                }
        }

        val btnCart = findViewById<Button>(R.id.btnCart)
        btnCart.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }
    }

    // populate dummy data into the store
    fun loadInventory(): ArrayList<Shoe> {
        return arrayListOf(
            /*
            * Note: All images sourced from Pixabay and free for use under the Pixabay Content License
            * I do not know the actual product names of the shoes and sometimes not even the brand as it is not mentioned
            * Therefore, fictional names are used in place of real products
            */
            // 1st Product Type: Running Shoes
            Shoe(
                name = "Asics Supersonics MkII",
                // Image credit to stux
                imgUrl = "https://cdn.pixabay.com/photo/2014/04/10/18/39/running-shoe-321199_1280.jpg",
                description="Lightweight and colourful shoes for daily athletic activity made with high quality materials",
                price = 199.99,
                type = "Running Shoes"
            ),
            Shoe(
                name = "Brooks Bubblegum Vintage",
                // Image credit to stux
                imgUrl = "https://cdn.pixabay.com/photo/2014/06/18/18/41/running-shoe-371624_1280.jpg",
                description="Fast and comfortable for athletic performance while looking fashioable",
                price = 249.99,
                type = "Running Shoes"
            ),
            Shoe(
                name = "Brooks Blue Lightning",
                // Image credit to stux
                imgUrl = "https://cdn.pixabay.com/photo/2014/06/18/18/42/running-shoe-371625_1280.jpg",
                description="Sleek and high performance running shoes endorsed by top athletes",
                price = 399.99,
                type = "Running Shoes"
            ),
            Shoe(
                name = "Cosmic Sunset",
                // Image credit to edwintop. I have no idea what this shoe is
                imgUrl = "https://cdn.pixabay.com/photo/2016/02/22/12/01/shoe-1215384_1280.jpg",
                description="Balancing affordability and performance, these shoes are great for every day sportswear",
                price = 79.99,
                type = "Running Shoes"
            ),
            Shoe(
                name = "Asics Infernos",
                // Image credit to Hans
                imgUrl = "https://cdn.pixabay.com/photo/2015/11/05/22/33/sneaker-1024981_1280.jpg",
                description="These scorching hot shoes will leave fiery trails on any court or track",
                price = 199.49,
                type = "Running Shoes"
            ),
            Shoe(
                name = "Cosmic Galaxy",
                // Image credit to edwintop. Mystery shoe #2
                imgUrl = "https://cdn.pixabay.com/photo/2016/02/22/12/01/shoe-1215388_1280.jpg",
                description="These stylish running shoes look and feel great",
                price = 99.99,
                type = "Running Shoes"
            ),
            Shoe(
                name = "Chung Shi Duxfree Savannah Low-tops",
                // Image credit to Alexas_Fotos. I had to do reverse image search to figure this one out.
                imgUrl = "https://cdn.pixabay.com/photo/2018/01/25/00/18/sneakers-3105120_1280.jpg",
                description="These sneakers provide a perfect relief for leisure and sports",
                price = 109.49,
                type = "Running Shoes"
            ),
            Shoe(
                name = "Asics Radioactive",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2017/09/20/14/37/sneaker-2768760_1280.jpg",
                description="These high performance shoes will have your friends glowing with envy",
                price = 269.99,
                type = "Running Shoes"
            ),
            // 2nd Product Type: Sportswear
            Shoe(
                name = "Cyber Evos II",
                // Image credit to WebTechExperts
                imgUrl = "https://cdn.pixabay.com/photo/2020/07/15/18/32/sneakers-5408674_1280.png",
                description="These shoes are perfectly calibrated for intense on-the-court action and have been tested by professional athletes",
                price = 449.49,
                type = "Sportswear"
            ),
            Shoe(
                name = "Nike Total 90 Laser IV FG",
                // Image credit to GlamourPixel. Reverse image searched source.
                imgUrl = "https://cdn.pixabay.com/photo/2022/03/02/09/30/footwear-7042722_1280.jpg",
                description="These cleats equip the wearer with highly innovative state of the art sportswear technology",
                price = 599.99,
                type = "Sportswear"
            ),
            Shoe(
                name = "Nike Torch 70",
                // Image credit to Lovechin. Not a real shoe.
                imgUrl = "https://cdn.pixabay.com/photo/2024/03/19/20/44/ai-generated-8644121_1280.png",
                description="Optimal grip on courts for manoeuvrability",
                price = 139.59,
                type = "Sportswear"
            ),
            // 3rd Product: Casual Wear
            Shoe(
                name = "Converse Chuck Taylor All Star Red",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2017/09/20/11/31/sneakers-2768218_1280.png",
                description="Stylish high-top sneakers in red",
                price = 79.99,
                type = "Casual Wear"
            ),
            Shoe(
                name = "Converse Chuck Taylor All Star Purple",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2017/09/20/11/46/sneakers-2768260_1280.png",
                description="Stylish high-top sneakers in purple",
                price = 79.99,
                type = "Casual Wear"
            ),
            Shoe(
                name = "Converse Chuck Taylor All Star Teal",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2017/09/20/11/47/sneakers-2768264_1280.png",
                description="Stylish high-top sneakers in teal blue",
                price = 79.99,
                type = "Casual Wear"
            ),
            Shoe(
                name = "Converse Chuck Taylor All Star Green",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2017/09/20/11/47/sneakers-2768263_1280.png",
                description="Stylish high-top sneakers in green",
                price = 79.99,
                type = "Casual Wear"
            ),
            Shoe(
                name = "Converse Chuck Taylor All Star DC Comics Superhero",
                // Image credit to cegoh
                imgUrl = "https://cdn.pixabay.com/photo/2016/06/03/17/35/shoes-1433925_1280.jpg",
                description="Stylish high-top sneakers with red laces",
                price = 84.99,
                type = "Casual Wear"
            ),
            Shoe(
                name = "Differente Blue Canvas Loafers",
                // Image credit to Pexels
                imgUrl = "https://cdn.pixabay.com/photo/2016/03/27/07/29/fashion-1282297_1280.jpg",
                description="Perfect shoes for comfort and relaxation",
                price = 49.99,
                type = "Casual Wear"
            ),
            Shoe(
                name = "Adidas Superstar Metallic Gold",
                // Image credit to WebTechExperts
                imgUrl = "https://cdn.pixabay.com/photo/2020/07/15/18/24/footwear-5408636_1280.png",
                description="Great quality unisex footwear for affordable prices",
                price = 69.99,
                type = "Casual Wear"
            ),
            Shoe(
                name ="Aurum Elegance High-tops",
                // Image credit to Krimker
                imgUrl = "https://cdn.pixabay.com/photo/2024/04/12/11/49/ai-generated-8691762_1280.png",
                description = "This shoe is not made out of actual gold",
                price = 399.99,
                type = "Casual Wear"
            ),
            // 4th Product Type: Outdoors
            Shoe(
                name ="Husky Taiga Winter Wear Boots",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2018/01/01/01/15/winter-boots-3053452_1280.jpg",
                description = "These faux-fur trimmed winter boots with immaculate details will keep your feet stylish and well insulated during the cold winter months",
                price = 169.99,
                type = "Outdoors"
            ),
            Shoe(
                name ="Meindl Hiking Boots",
                // Image credit to stux
                imgUrl = "https://cdn.pixabay.com/photo/2015/02/09/13/41/shoe-629645_1280.jpg",
                description = "Whether you want to hike up a mountain or down the street, these boots have you covered",
                price = 119.49,
                type = "Outdoors"
            ),
            Shoe(
                name ="Acti Leather Boots",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2018/01/03/02/04/hiking-shoes-3057428_1280.jpg",
                description = "Ideal for outdoor and work wear, these steel-toed boots will protect your feet in any environment",
                price = 149.99,
                type = "Outdoors"
            ),
            Shoe(
                name ="Meindl Trail Shoes Lime",
                // Image credit to stux
                imgUrl = "https://cdn.pixabay.com/photo/2015/02/09/13/40/shoe-629643_1280.jpg",
                description = "These lightweight comfortable shoes are great for experiencing the natural world",
                price = 79.99,
                type = "Outdoors"
            ),
            Shoe(
                name ="Lowa Renegade GTX",
                // Image credit to stux
                imgUrl = "https://cdn.pixabay.com/photo/2016/09/08/17/55/shoe-1655010_1280.png",
                description = "Feature Gore-Tex waterproof lining and a highly breathable interior, these hiking boots are well equipped for rugged off-trail terrain",
                price = 269.99,
                type = "Outdoors"
            ),
            Shoe(
                name ="Meindl Mountain Boots",
                imgUrl = "https://cdn.pixabay.com/photo/2015/02/09/13/41/shoe-629644_1280.jpg",
                description = "For those high achievers who can overcome any challenges and look great while doing it, these shoes offer insulated waterproof interiors and made out of the most durable material",
                price = 189.49,
                type = "Outdoors"
            ),
            Shoe(
                name ="Timberland Alpines",
                // Image credit to Alexas_Fotos. Not sure what these are.
                imgUrl = "https://cdn.pixabay.com/photo/2018/01/01/18/01/hiking-shoes-3054634_1280.jpg",
                description = "Made from high quality imitiation leather, these eco-friendly boots are great for all-seasonal outdoor wear",
                price = 129.49,
                type = "Outdoors"
            ),
            Shoe(
                name ="Black Leather Womens Boots",
                // image credit to ddalki3003
                imgUrl = "https://cdn.pixabay.com/photo/2014/10/28/16/57/boots-506830_1280.jpg",
                description = "These knee-high leather boots are ideal for those who want to stand out from the crowd",
                price = 199.99,
                type = "Outdoors"
            ),
            Shoe(
                name ="Black Panther Outdoor Shoes",
                // Image credit to ah-design_altheim
                imgUrl = "https://cdn.pixabay.com/photo/2020/04/18/08/54/shoe-5058300_1280.jpg",
                description = "Featuring the latest Gore-Tex technology, these shoes are maximized for extreme conditions",
                price = 199.49,
                type = "Outdoors"
            ),
            // 5th Product: Formal Wear
            Shoe(
                name ="Sapato Formal Wear",
                // Image credit to antoniojroficial
                imgUrl = "https://cdn.pixabay.com/photo/2019/07/21/16/47/sapato-4353103_1280.jpg",
                description = "Made from high quality imitation leather",
                price = 99.99,
                type = "Formal Wear"
            ),
            Shoe(
                name ="Leather Pioneer Shoes",
                // Image credit to Vizetelly
                imgUrl = "https://cdn.pixabay.com/photo/2021/08/30/14/56/shoe-6586028_1280.png",
                description = "True comfort transcends any age, just like this shoe",
                price = 59.69,
                type = "Formal Wear"
            ),
            Shoe(
                name ="Stilettos Satin Red",
                // Image credit to Ralphs_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2017/09/24/07/34/high-heeled-shoes-2781084_1280.png",
                description = "Modern and stylish heels for formal occassions",
                price = 69.99,
                type = "Formal Wear"
            ),
            Shoe(
                name ="High Heels Beige",
                // Image credit to monicore
                imgUrl = "https://cdn.pixabay.com/photo/2016/04/13/15/15/high-heels-1327022_1280.jpg",
                description = "Simple yet elegant for the perfect moment",
                price = 69.49,
                type = "Formal Wear"
            ),
            Shoe(
                name ="Hetschke Leather Captoe Oxford Shoes Green",
                // Image credit to Gifennse and special shoutout for actually identifying them
                imgUrl = "https://cdn.pixabay.com/photo/2024/09/12/06/05/shoes-9041399_1280.jpg",
                description = "Leather dress shoes crafted and honed with unerring attention to detail",
                price = 199.99,
                type = "Formal Wear"
            ),
            Shoe(
                name ="Women's Ankle Boots",
                // Image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2018/01/01/01/31/ankle-boots-3053473_1280.jpg",
                description = "Elegant and stylish with immaculate attention to detail",
                price = 109.49,
                type = "Outdoors"
            ),
            Shoe(
                name ="Cordovan Leather Shoes",
                // Image credit to legitagram
                imgUrl = "https://cdn.pixabay.com/photo/2017/06/28/10/59/leather-shoes-2450253_1280.jpg",
                description = "Made in Britain. Dress shoes for formal occassions.",
                price = 119.99,
                type = "Formal Wear"
            ),
            Shoe(
                name ="Hetschke Leather Captoe Oxford Shoes Brown",
                // Image credit to Gifennse and special shoutout for actually identifying them
                imgUrl = "https://cdn.pixabay.com/photo/2024/09/12/06/05/shoes-9041402_1280.jpg",
                description = "Leather dress shoes crafted and honed with unerring attention to detail",
                price = 199.99,
                type = "Formal Wear"
            ),
            // 6th Product: Children's Shoes
            Shoe(
                name ="Stars Children's Sneakers",
                // image credit to Alexas Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2018/01/03/03/16/childrens-shoes-3057497_1280.jpg",
                description = "Grey and white children shoes",
                price = 49.99,
                type = "Children's"
            ),
            Shoe(
                name ="Pink Checkered Children's Shoes",
                // image credit to Alexas_Fotos
                imgUrl = "https://cdn.pixabay.com/photo/2018/01/24/21/31/childrens-shoes-3104832_1280.jpg",
                description = "Pink and white children's shoes",
                price = 49.99,
                type = "Children's"
            ),
            Shoe(
                name="Royal Blue Heels",
                // Image credit to Alexas_Fotos
                imgUrl="https://cdn.pixabay.com/photo/2024/06/01/15/01/ai-generated-8802531_1280.png",
                description="Premium stilettos that will have you look like the belle of the ball",
                price=299.99,
                type="Formal Wear"
            ),
            Shoe(
                name="Children's Shoes Hearts",
                // image credit to alexas_fotos
                imgUrl="https://cdn.pixabay.com/photo/2018/01/10/23/43/childrens-shoes-3075082_1280.png",
                description="Red and pink children's shoes with hearts pattern",
                price=44.99,
                type="Children's"
            ),
            // 7th Product: Decorative
            Shoe(
                name="Shoe Pot",
                // Image credit to Frantisek_Krejci
                imgUrl="https://cdn.pixabay.com/photo/2015/07/19/13/58/shoe-851537_1280.jpg",
                description="This shoe-shaped ceramic flower pot adds a lot of character to your home",
                price=39.99,
                type="Decorative"
            ),
            // 8th Category: Shoe Care
            Shoe(
                name="Shoe Brush",
                // Image credit to OpenClipart-Vectors
                imgUrl="https://cdn.pixabay.com/photo/2014/12/21/23/39/shoe-brush-575755_1280.png",
                description="Horse hair bristle brush for cleaning shoes",
                price=19.99,
                type="Shoe Care"
            ),
            Shoe(
                name="Mavi Step Shoe Polish Set",
                // image credit to mavistepbrand
                imgUrl="https://cdn.pixabay.com/photo/2022/08/01/06/25/shoe-7357447_1280.jpg",
                description="Included: Shoe polish, Shoe cream, Shoe Balm, Shoe Brush",
                price=79.99,
                type="Shoe Care"
            ),
            Shoe(
                name="Cyclamen Flower Pot",
                // Image credit to greissdesign
                imgUrl="https://cdn.pixabay.com/photo/2014/09/15/21/51/cyclamen-447499_1280.png",
                description="Cute ceramic blue flower pot, perfect for any home",
                price=45.99,
                type="Decorative"
            ),
            // 9th Product: Insoles
            Shoe(
                name="Insoles",
                // Image credit to Hans
                imgUrl="https://cdn.pixabay.com/photo/2016/02/11/23/04/deposits-1194946_1280.jpg",
                description="Blue standard insoles for shoes",
                price=19.99,
                type="Insole"
            ),
            Shoe(
                name="Formotix Orthopedic Insoles",
                // image credit to Ermokhin
                imgUrl="https://cdn.pixabay.com/photo/2021/09/23/09/53/formotix-6649317_1280.png",
                description="Orthopedic insoles for shoes",
                price=39.99,
                type="Insole"
            ),
            Shoe(
                name="Blue Tennis Shoes",
                // image credit to TAIDE_SALAZAR_18
                imgUrl="https://cdn.pixabay.com/photo/2021/02/21/22/16/tennis-6038094_1280.jpg",
                description="Premium sportswear tennis shoes in blue",
                price=199.99,
                type="Sportswear"
            ),
            Shoe(
                name="New Balance Sneakers",
                // image credit to Licht-aus
                imgUrl="https://cdn.pixabay.com/photo/2022/10/02/10/39/shoe-7493218_1280.jpg",
                description="Metallic grey sneakers for comfort and casual wear",
                price=79.99,
                type="Casual Wear"
            ),
            //10th category: Platform Shoes
            Shoe(
                name="Platform Shoes",
                // image credit to Alexas_fotos
                imgUrl="https://cdn.pixabay.com/photo/2017/09/20/17/23/shoe-2769335_1280.png",
                description="These 3' elevated platform shoes will raise you to greater heights",
                price=79.99,
                type="Platform Shoes"
            ),
            //11th Product: Tote Bag
            Shoe(
                name="Tote Bag",
                // image credit to Marlon_Delibasic
                imgUrl="https://cdn.pixabay.com/photo/2017/05/30/08/33/handbag-2356179_1280.jpg",
                description="Only available for a limited time, this eco-friendly tote bag is perfect for carrying all your shoes",
                price=19.99,
                type="Tote Bag"
            ),





        )
    }

    override fun onAddToCart(
        shoe: Shoe,
        quantity: Int
    ) {
        // should be multithreaded
        Executors.newSingleThreadExecutor().execute {
            val dao = db.cartDao()
            val existing = dao.findCartItem(shoe.uid)

            if (existing != null) {
                val newQty = (existing.qty + quantity).coerceAtMost(10)
                //existing.qty = newQty
                dao.updateQuantity(existing.productId, newQty)
            } else {
                dao.insertCart(
                    Cart(
                        productId = shoe.uid,
                        name = shoe.name,
                        price = shoe.price,
                        imgUrl = shoe.imgUrl,
                        qty = quantity
                    )
                )
            }
        }
        Toast.makeText(this, "${shoe.name} ($quantity) added to cart", Toast.LENGTH_SHORT).show()
    }

}


/* Database example from lecture
       val db = Room.databaseBuilder(
           applicationContext,
           AppDatabase::class.java, "user-database"
       ).allowMainThreadQueries().build() // <- Better not to do this! db queries/operations etc should not run on main thread as it can crash the app, use multithreading!

       btnInsertDataToDB.setOnClickListener {
           val user1 = User(firstName = "John", lastName = "Wick")
           // add multithreading (see above note)
           Executors.newSingleThreadExecutor().execute {
           db.userDao().insertUser(user1) <- userDao is the data access object (get, update, put, delete etc entities from table)
           }
           val textView : TextView = findViewById(R.id.textView)
           textView.setOnClickListener {
               Executors.newSingleThreadExecutor().execute {
                   var usersRetrieved : List<user> = db.userDao().retrieveAllUsers()
                   // need to make a recycler view for usersRetrieved
                   // can do something like
                   runOnUiThread {
                    textView.text = usersRetrieved.joinToString { it ->
                       "${it.uid} - ${it.firstName} - ${it.lastName}"
                       }
                    }
               }
            }

           // Example of a data access object (Dao) for User entity
           import androidx.room.Dao
           import androidx.room.Insert

           @Dao
           interface UserDao {
               @Insert
               fun insertUser(user : User)
               @Query("Select * from user")
               fun retrieveUsers() : List<User>
               //Example of a specific query
               @Query("SELECT * FROM user WHERE firstName LIKE :first AND lastName LIKE :last LIMIT 1")
               fun findByName(first: String, last: String): User

           }

           // Example of a User class file
           import androidx.room.ColumnInfo
           import androidx.room.Entity
           import androidx.room.PrimaryKey

           @Entity
           data class User (
               @PrimaryKey(autoGenerate = true)
               val uid: Int = 0,
               @ColumnInfo(name = "fName")
               val firstName: String?,
               val lastName : String?

          // AppDatabase.kt
          import androidx.room.Database
          import androidx.room.RoomDatabase

          @Database(entities = [User::class], version = 1)
          abstract class AppDatabase : RoomDatabase() {
               abstract fun userDao() : UserDao
          }

       }
        */