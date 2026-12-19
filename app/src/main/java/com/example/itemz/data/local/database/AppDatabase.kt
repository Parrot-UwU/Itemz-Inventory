package com.example.itemz.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.itemz.data.local.dao.CategoryDao
import com.example.itemz.data.local.dao.HistoryDao
import com.example.itemz.data.local.dao.ItemDao
import com.example.itemz.data.local.entity.CategoryEntity
import com.example.itemz.data.local.entity.HistoryEntity
import com.example.itemz.data.local.entity.ItemEntity
import com.example.itemz.data.local.entity.ItemFlag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ItemEntity::class, CategoryEntity::class, HistoryEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun itemDao(): ItemDao
    abstract fun categoryDao(): CategoryDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "itemz_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(database: AppDatabase) {
            val categoryDao = database.categoryDao()
            val itemDao = database.itemDao()

            // Prepopulate default categories
            val decorId = categoryDao.insertCategory(CategoryEntity(name = "Decor", hexColor = "#FFEB3B"))
            val techId = categoryDao.insertCategory(CategoryEntity(name = "Tech", hexColor = "#2196F3"))
            val generalId = categoryDao.insertCategory(CategoryEntity(name = "General", hexColor = "#E0E0E0"))

            // Prepopulate some items
            itemDao.insertItem(ItemEntity(
                name = "Warm Fairy Lights",
                categoryId = decorId,
                quantity = 3.0,
                unitPrimary = "packs",
                unitSecondary = "pcs",
                unitConversionRate = 1.0,
                flag = ItemFlag.STAR,
                price = 15.99,
                trackingId = "TRK123456"
            ))

            itemDao.insertItem(ItemEntity(
                name = "Gaming Mouse",
                categoryId = techId,
                quantity = 1.0,
                unitPrimary = "pcs",
                unitSecondary = null,
                unitConversionRate = 1.0,
                flag = ItemFlag.NONE,
                price = 59.99,
                trackingId = "UPS789012"
            ))

            itemDao.insertItem(ItemEntity(
                name = "Batteries AA",
                categoryId = generalId,
                quantity = 12.0,
                unitPrimary = "pcs",
                unitSecondary = "pack",
                unitConversionRate = 4.0,
                flag = ItemFlag.WARNING,
                price = 8.50
            ))
        }
    }
}
