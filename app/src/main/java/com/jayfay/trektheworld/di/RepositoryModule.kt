package com.jayfay.trektheworld.di

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.jayfay.trektheworld.data.local.LocalDatabase
import com.jayfay.trektheworld.data.network.NetworkDatabaseAPI
import com.jayfay.trektheworld.data.repository.AuthRepository
import com.jayfay.trektheworld.data.repository.CharacterRepository
import com.jayfay.trektheworld.data.repository.DefaultAuthRepository
import com.jayfay.trektheworld.data.repository.DefaultCharacterRepository
import com.jayfay.trektheworld.data.repository.DefaultFellowshipRepository
import com.jayfay.trektheworld.data.repository.DefaultGameRepository
import com.jayfay.trektheworld.data.repository.DefaultLocationRepository
import com.jayfay.trektheworld.data.repository.DefaultModeOfTravelRepository
import com.jayfay.trektheworld.data.repository.DefaultThemeRepository
import com.jayfay.trektheworld.data.repository.DefaultUpdateRepository
import com.jayfay.trektheworld.data.repository.DefaultUserPreferencesRepository
import com.jayfay.trektheworld.data.repository.FellowshipRepository
import com.jayfay.trektheworld.data.repository.GameRepository
import com.jayfay.trektheworld.data.repository.LocationRepository
import com.jayfay.trektheworld.data.repository.ModeOfTravelRepository
import com.jayfay.trektheworld.data.repository.ThemeRepository
import com.jayfay.trektheworld.data.repository.UpdateRepository
import com.jayfay.trektheworld.data.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun provideFellowshipRepository(
        impl: DefaultFellowshipRepository
    ): FellowshipRepository

    @Binds
    @Singleton
    abstract fun provideModesOfTravelRepository(
        impl: DefaultModeOfTravelRepository
    ): ModeOfTravelRepository

    @Binds
    @Singleton
    abstract fun provideThemeRepository(
        impl: DefaultThemeRepository
    ): ThemeRepository

    @Binds
    @Singleton
    abstract fun provideLocationRepository(
        impl: DefaultLocationRepository
    ): LocationRepository

    @Binds
    @Singleton
    abstract fun provideCharacterRepository(
        impl: DefaultCharacterRepository
    ): CharacterRepository


    companion object {
        @Provides
        @Singleton
        fun provideUserPreferencesRepository(
            localDatabase: LocalDatabase,
            @ApplicationScope applicationScope: CoroutineScope
        ): UserPreferencesRepository {
            return DefaultUserPreferencesRepository(localDatabase, applicationScope).apply {
                setup()
            }
        }

        @Provides
        @Singleton
        fun provideUpdateRepository(
            @ApplicationScope applicationScope: CoroutineScope,
            remoteConfig: FirebaseRemoteConfig
        ): UpdateRepository {
            return DefaultUpdateRepository(applicationScope, remoteConfig).apply {
                startUpdateCheck()
            }
        }

        @Provides
        @Singleton
        fun provideAuthRepository(
            firebaseDatabase: NetworkDatabaseAPI,
            localDatabase: LocalDatabase,
            @ApplicationScope applicationScope: CoroutineScope,
            @IoDispatcher ioDispatcher: CoroutineDispatcher
        ): AuthRepository {
            return DefaultAuthRepository(
                firebaseDatabase,
                localDatabase,
                applicationScope,
                ioDispatcher
            ).apply {
                startAnonymousAuthentication()
            }
        }

        @Provides
        @Singleton
        fun provideGameRepository(
            @ApplicationScope applicationScope: CoroutineScope,
            firebaseDatabase: NetworkDatabaseAPI,
            localDatabase: LocalDatabase,
            authRepository: AuthRepository,
            characterRepository: CharacterRepository,
            fellowshipRepository: FellowshipRepository,
            modesOfTravelRepository: ModeOfTravelRepository
        ): GameRepository {
            return DefaultGameRepository(
                applicationScope,
                firebaseDatabase,
                localDatabase,
                authRepository,
                characterRepository,
                fellowshipRepository,
                modesOfTravelRepository
            ).apply {
                startSetup()
            }
        }
    }
}