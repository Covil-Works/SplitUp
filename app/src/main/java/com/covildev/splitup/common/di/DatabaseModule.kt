package com.covildev.splitup.common.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.covildev.splitup.check.data.CheckDao
import com.covildev.splitup.check.data.ItemDao
import com.covildev.splitup.common.data.local.AppDatabase
import com.covildev.splitup.friend.data.FriendDao
import com.covildev.splitup.friend.data.FriendGroupDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE friend ADD COLUMN friend_is_user INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `friend_group` (
                    `group_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `group_name` TEXT NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `friend_group_cross_ref` (
                    `group_id` INTEGER NOT NULL,
                    `friend_id` INTEGER NOT NULL,
                    PRIMARY KEY(`group_id`, `friend_id`),
                    FOREIGN KEY(`group_id`) REFERENCES `friend_group`(`group_id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(`friend_id`) REFERENCES `friend`(`friend_id`) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_friend_group_cross_ref_group_id` ON `friend_group_cross_ref` (`group_id`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_friend_group_cross_ref_friend_id` ON `friend_group_cross_ref` (`friend_id`)"
            )
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "splitup.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()
    }

    @Provides
    fun provideFriendDao(appDatabase: AppDatabase): FriendDao {
        return appDatabase.friendDao()
    }

    @Provides
    fun provideFriendGroupDao(appDatabase: AppDatabase): FriendGroupDao {
        return appDatabase.friendGroupDao()
    }

    @Provides
    fun provideCheckDao(appDatabase: AppDatabase): CheckDao {
        return appDatabase.checkDao()
    }

    @Provides
    fun provideItemDao(appDatabase: AppDatabase): ItemDao {
        return appDatabase.itemDao()
    }
}
