package com.jayfay.trektheworld.di

import com.jayfay.trektheworld.usecase.CalculateFellowshipProgressUseCase
import com.jayfay.trektheworld.usecase.CreateFellowshipMapMarkersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {

    @Provides
    fun provideCalculateFellowshipProgressUseCase(): CalculateFellowshipProgressUseCase {
        return CalculateFellowshipProgressUseCase()
    }

    @Provides
    fun provideCreateFellowshipMapMarkersUseCase(
        calculateFellowshipProgress: CalculateFellowshipProgressUseCase
    ): CreateFellowshipMapMarkersUseCase {
        return CreateFellowshipMapMarkersUseCase(calculateFellowshipProgress)
    }
}
