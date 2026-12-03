package com.jayfay.trektheworld.usecase

import com.jayfay.trektheworld.model.Location
import javax.inject.Inject

class CalculateFellowshipProgressUseCase @Inject constructor() {

    data class FellowshipProgress(
        val progress: Float,
        val x: Float,
        val y: Float
    )

    operator fun invoke(
        distanceCovered: Double,
        distanceRequired: Int,
        startingLocation: Location,
        endingLocation: Location
    ): FellowshipProgress {
        val progress = (distanceCovered.toFloat() / distanceRequired.toFloat())
            .coerceIn(0f, 1f)

        val currentX = startingLocation.px + (endingLocation.px - startingLocation.px) * progress
        val currentY = startingLocation.py + (endingLocation.py - startingLocation.py) * progress

        return FellowshipProgress(
            progress = progress,
            x = currentX,
            y = currentY
        )
    }
}
