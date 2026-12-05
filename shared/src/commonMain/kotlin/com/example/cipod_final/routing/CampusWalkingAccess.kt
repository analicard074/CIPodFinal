package com.example.cipod_final.routing

import com.example.cipod_final.buildings.BuildingCoordinates

/**
 * Routing points are separate from building labels. Sources and confidence vary by endpoint;
 * none implies a surveyed or wheelchair-accessible entrance. See docs/maps/README.md.
 */
internal object CampusWalkingAccess {
    private val sierraNorthEntrance = BuildingCoordinates(34.1624396, -119.0446072)
    private val sierraSouthEntrance = BuildingCoordinates(34.1621084, -119.0444844)
    private val sierraEastEntrance = BuildingCoordinates(34.1622379, -119.0443425)

    // Block the indoor passage between the north and south doors (OSM way 1361026267).
    private val sierraPassage = listOf(
        BuildingCoordinates(34.162270, -119.044587),
        BuildingCoordinates(34.162270, -119.044517),
        BuildingCoordinates(34.162320, -119.044517),
        BuildingCoordinates(34.162320, -119.044587),
    )

    fun avoidanceArea(startBuildingId: String?, destinationBuildingId: String): List<BuildingCoordinates> {
        if (startBuildingId == "sierra-hall" || destinationBuildingId == "sierra-hall") {
            return sierraPassage
        }
        return emptyList()
    }

    fun departureFor(buildingId: String, destinationId: String): BuildingCoordinates? {
        if (buildingId != "sierra-hall") return forBuilding(buildingId)
        if (destinationId == "broome-library") return sierraEastEntrance
        return sierraSouthEntrance
    }

    fun forBuilding(buildingId: String): BuildingCoordinates? = when (buildingId) {
        // North door at the north end of OSM footway 1361026267.
        "sierra-hall" -> sierraNorthEntrance
        // West end of covered footway 1170524631, connected to approach 817294745.
        "broome-library" -> BuildingCoordinates(34.1626619, -119.0410829)
        // Building-side end of footway 955221409; entrance not tagged in OSM.
        "gateway-hall" -> BuildingCoordinates(34.1649277, -119.0448354)
        // Google Maps-reported main-door approach. Nearest connected OSM footway is
        // Quad path (way 461618016), 15.18 m away; the approach is provisional.
        "petit-salon" -> BuildingCoordinates(34.163637, -119.043736)
        else -> null
    }

    fun arrivalLabel(buildingId: String?): String = when (buildingId) {
        "sierra-hall" -> "North Entrance"
        "broome-library" -> "Main Entrance"
        else -> "Entrance"
    }

    fun supportsBuilding(buildingId: String): Boolean = forBuilding(buildingId) != null
}
