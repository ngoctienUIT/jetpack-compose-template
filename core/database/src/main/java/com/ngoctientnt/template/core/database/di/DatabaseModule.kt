package com.ngoctientnt.template.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ngoctientnt.template.core.common.config.AppConfig
import com.ngoctientnt.template.core.common.logging.AppLogger
import com.ngoctientnt.template.core.database.AppDatabase
import com.ngoctientnt.template.core.database.ManualMigrations
import com.ngoctientnt.template.core.database.dao.UserDao
import com.ngoctientnt.template.core.database.security.DatabasePassphraseProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        passphraseProvider: Provider<DatabasePassphraseProvider>,
        appConfig: AppConfig,
    ): AppDatabase {
        val passphrase = if (!appConfig.isDebug) {
            passphraseProvider.get().getPassphrase()
        } else {
            null
        }

        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME,
        ).apply {
            if (passphrase != null) {
                try {
                    openHelperFactory(SupportOpenHelperFactory(passphrase))
                } finally {
                    passphrase.fill(0)
                }
            }
            if (appConfig.isDebug) {
                fallbackToDestructiveMigration(dropAllTables = true)
            } else {
                addMigrations(*ManualMigrations.ALL)
            }
            addCallback(
                object : RoomDatabase.Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        AppLogger.d(TAG, "AppDatabase opened (version=${db.version})")
                    }
                },
            )
        }.build()
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()

    private const val TAG = "DatabaseModule"
}
