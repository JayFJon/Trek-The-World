package com.jayfay.trektheworld.di

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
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
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: DefaultAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindGameRepository(
        impl: DefaultGameRepository
    ): GameRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: DefaultUserPreferencesRepository
    ): UserPreferencesRepository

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
        fun provideUpdateRepository(
            @ApplicationScope applicationScope: CoroutineScope,
            remoteConfig: FirebaseRemoteConfig
        ): UpdateRepository {
            return DefaultUpdateRepository(applicationScope, remoteConfig).apply {
                startUpdateCheck()
            }
        }
    }
}