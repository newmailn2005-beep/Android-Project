package com.branch.messaging.di

import android.content.Context
import com.branch.messaging.data.local.BranchMessagingDatabase
import com.branch.messaging.data.local.dao.MessageDao
import com.branch.messaging.data.local.dao.ThreadDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BranchMessagingDatabase {
        return BranchMessagingDatabase.getDatabase(context)
    }
    
    @Provides
    fun provideThreadDao(database: BranchMessagingDatabase): ThreadDao {
        return database.threadDao()
    }
    
    @Provides
    fun provideMessageDao(database: BranchMessagingDatabase): MessageDao {
        return database.messageDao()
    }
}