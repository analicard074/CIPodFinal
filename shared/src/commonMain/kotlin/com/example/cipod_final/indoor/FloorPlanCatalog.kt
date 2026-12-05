package com.example.cipod_final.indoor

import cipodfinal.shared.generated.resources.Res
import cipodfinal.shared.generated.resources.broome_library_floor_1
import cipodfinal.shared.generated.resources.broome_library_floor_2
import cipodfinal.shared.generated.resources.sierra_hall_first_floor_labeled

object FloorPlanCatalog {
    internal const val SIERRA_FIRST_FLOOR_ID = "sierra-first-floor-reference-draft"

    val plans: List<FloorPlan> = listOf(
        FloorPlan(
            id = SIERRA_FIRST_FLOOR_ID,
            buildingId = "sierra-hall",
            label = "First Floor • Reference draft",
            revision = "reference-draft-2",
            aspectRatio = 1668f / 2400f,
            content = FloorPlanContent.ReferenceDraftImage(Res.drawable.sierra_hall_first_floor_labeled),
            floorNumber = 1,
        ),
        FloorPlan(
            id = "broome-library-first-floor-draft",
            buildingId = "broome-library",
            label = "First Floor • Reference draft",
            revision = "reference-draft-1",
            aspectRatio = 2414f / 2149f,
            content = FloorPlanContent.ReferenceDraftImage(Res.drawable.broome_library_floor_1),
            floorNumber = 1,
        ),
        FloorPlan(
            id = "broome-library-second-floor-draft",
            buildingId = "broome-library",
            label = "Second Floor • Reference draft",
            revision = "reference-draft-1",
            aspectRatio = 1224f / 1105f,
            content = FloorPlanContent.ReferenceDraftImage(Res.drawable.broome_library_floor_2),
            floorNumber = 2,
        ),
    )

    fun forBuilding(id: String): List<FloorPlan> = plans.filter { it.buildingId == id }
}
