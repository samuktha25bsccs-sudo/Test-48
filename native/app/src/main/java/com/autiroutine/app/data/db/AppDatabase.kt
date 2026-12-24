package com.autiroutine.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.autiroutine.app.data.dao.*
import com.autiroutine.app.data.model.*

@Database(
    entities = [
        UserAccount::class,
        ChildProfile::class,
        PictureCard::class,
        ActivityEntity::class,
        ActivityCompletion::class,
        RewardEntity::class,
        RoutineTemplate::class,
        CareNote::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun childDao(): ChildDao
    abstract fun pictureCardDao(): PictureCardDao
    abstract fun activityDao(): ActivityDao
    abstract fun completionDao(): CompletionDao
    abstract fun rewardDao(): RewardDao
    abstract fun templateDao(): TemplateDao
    abstract fun noteDao(): NoteDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "autiroutine_family.db"
            ).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
