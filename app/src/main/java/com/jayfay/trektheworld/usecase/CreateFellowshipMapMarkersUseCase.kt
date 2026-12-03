package com.jayfay.trektheworld.usecase

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.toColorInt
import com.jayfay.trektheworld.model.Character
import com.jayfay.trektheworld.model.Fellowship
import com.jayfay.trektheworld.model.FellowshipCharacters
import com.jayfay.trektheworld.model.Game
import com.jayfay.trektheworld.model.Location
import com.jayfay.trektheworld.model.getActiveFellowshipCharacterMap
import com.jayfay.trektheworld.model.getDistanceCoveredAveraged
import com.jayfay.trektheworld.model.toLocationIds
import com.jayfay.trektheworld.viewmodel.MapViewModel
import javax.inject.Inject

class CreateFellowshipMapMarkersUseCase @Inject constructor(
    private val calculateFellowshipProgress: CalculateFellowshipProgressUseCase
) {
    operator fun invoke(
        game: Game,
        locations: List<Location>,
        allCharacters: List<Character>,
        allFellowships: List<Fellowship>
    ): List<MapViewModel.FellowshipMapMarker> {

        val fellowshipCharactersMap = game.getActiveFellowshipCharacterMap()

        val fellowshipMarkers = fellowshipCharactersMap.keys.mapNotNull { fellowshipId ->
            val presentCharacters = fellowshipCharactersMap[fellowshipId]
                .orEmpty()
                .mapNotNull { characterId -> allCharacters.find { it.id == characterId } }
            if (presentCharacters.isEmpty()) return@mapNotNull null

            val (startingLocationId, endingLocationId) = fellowshipId.toLocationIds()
            val startingLocation = locations.find { it.id == startingLocationId } ?: return@mapNotNull null
            val endingLocation = locations.find { it.id == endingLocationId } ?: return@mapNotNull null

            val distanceCoveredAveragedMetres = game.getDistanceCoveredAveraged(fellowshipId)

            val fellowship = allFellowships.find { it.id == fellowshipId }

            val distanceRequiredMetres = fellowship?.distanceMetres ?: return@mapNotNull null

            val progress = calculateFellowshipProgress(
                distanceCovered = distanceCoveredAveragedMetres,
                distanceRequired = distanceRequiredMetres,
                startingLocation = startingLocation,
                endingLocation = endingLocation
            )

            MapViewModel.FellowshipMapMarker(
                fellowshipId = fellowshipId,
                fellowshipName = fellowship.name,
                characters = game.fellowshipCharactersLookup[fellowshipId]
                    ?: FellowshipCharacters(),
                characterNames = presentCharacters.map { it.name },
                color = fellowship.theme.background.runCatching { toColorInt() }.getOrNull()
                    ?: Color.Blue.toArgb(),
                x = progress.x,
                y = progress.y
            )
        }
        return fellowshipMarkers.sortedBy { it.fellowshipName }
    }
}
