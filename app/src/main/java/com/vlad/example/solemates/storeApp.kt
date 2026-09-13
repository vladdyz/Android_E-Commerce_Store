package com.vlad.example.vladislavzolotukhin_e_commercestore

import android.app.Application
import java.util.concurrent.Executors

class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()

        val db = AppDatabase.getDatabase(this)

        Executors.newSingleThreadExecutor().execute {
            // using both the dao (or only the cart dao) to deleteAll() works too
            // but this seems more appropriate
            // this only runs once on app start
            // onCreate and onDestroy lifecycle activities resulted in the cart
            // clearing out during the app activity (ex: when user switches between activities)
            db.clearAllTables()
        }
    }
}