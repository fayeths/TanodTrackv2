package com.example.tanodtrack_v2

data class CheckpointInfo(
    val id: String,        // what the beacon broadcasts, e.g. "A1"
    val name: String,
    val routeId: String,
    val order: Int
)

data class RouteInfo(
    val id: String,
    val name: String,
    val area: String,
    val checkpoints: List<CheckpointInfo>
)

object PatrolData {
    const val BARANGAY = "Alangilan"

    val routes = listOf(
        RouteInfo(
            id = "A",
            name = "Route A",
            area = "Golden Country Homes Subdivision",
            checkpoints = listOf(
                CheckpointInfo("A1", "Mars Street", "A", 1),
                CheckpointInfo("A2", "Jupiter Street", "A", 2),
                CheckpointInfo("A3", "Uranus Street", "A", 3)
            )
        ),
        RouteInfo(
            id = "B",
            name = "Route B",
            area = "Annalyn Subdivision",
            checkpoints = listOf(
                CheckpointInfo("B1", "Argon Street", "B", 1),
                CheckpointInfo("B2", "Cattleya Street", "B", 2),
                CheckpointInfo("B3", "Rose Street", "B", 3)
            )
        )
    )

    val allCheckpoints: List<CheckpointInfo> = routes.flatMap { it.checkpoints }

    fun checkpointById(id: String): CheckpointInfo? = allCheckpoints.find { it.id == id }
}