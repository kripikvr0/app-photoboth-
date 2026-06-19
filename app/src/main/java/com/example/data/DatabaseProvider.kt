package com.example.data

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    lateinit var db: GalleryDatabase

    fun init(context: Context) {
        if (!::db.isInitialized) {
            db = Room.databaseBuilder(
                context.applicationContext,
                GalleryDatabase::class.java,
                "comic_gallery.db"
            ).build()
        }
    }
}
