package com.jayfay.trektheworld.di

import android.content.Context
import android.content.SharedPreferences
import com.jayfay.trektheworld.ExceptionManager
import com.jayfay.trektheworld.data.network.FirebaseDatabaseAPI
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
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
    fun provideFirebaseDatabaseAPI(
        db: com.google.firebase.database.FirebaseDatabase,
        exceptionManager: ExceptionManager
    ): NetworkDatabaseAPI = FirebaseDatabaseAPI(db, exceptionManager)

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("TrekTheWorldPrefs", Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideFirebaseDatabaseRtdb(): com.google.firebase.database.FirebaseDatabase =
        com.google.firebase.database.FirebaseDatabase.getInstance("")
}