package com.example.cipod_final.indoor

internal object IndoorRouteCatalog {
    fun forBuilding(buildingId: String): IndoorRoutingGraph? = when (buildingId) {
        "broome-library" -> BroomeIndoorRoutes.current()
        "sierra-hall" -> SierraIndoorRoutes.current()
        else -> null
    }
}
