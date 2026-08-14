package com.hasancbngl.testclaude.di

import android.content.Context
import androidx.room.Room
import com.hasancbngl.testclaude.data.local.TodoDao
import com.hasancbngl.testclaude.data.local.TodoDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TodoDatabase =
        Room.databaseBuilder(context, TodoDatabase::class.java, TodoDatabase.NAME).build()

    @Provides
    fun provideTodoDao(database: TodoDatabase): TodoDao = database.todoDao()
}
