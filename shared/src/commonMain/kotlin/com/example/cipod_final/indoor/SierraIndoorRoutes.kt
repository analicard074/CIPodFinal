package com.example.cipod_final.indoor

import kotlin.math.hypot

/** Routes traced from the labeled first-floor reference draft. */
internal object SierraIndoorRoutes {
    private const val BUILDING_ID = "sierra-hall"
    private const val NORTH_ENTRANCE = "North Entrance"
    private const val EAST_ENTRANCE = "East Entrance"

    // Pixel coordinates and hallway IDs use the 1007 × 1450 tracing image.
    private const val TRACE_WIDTH = 1007f
    private const val TRACE_HEIGHT = 1450f
    private const val IMAGE_ASPECT = 1668.0 / 2400

    private val graph: IndoorRoutingGraph by lazy { buildGraph() }

    fun current(): IndoorRoutingGraph? = graph.takeIf { it.matches(FloorPlanCatalog.plans) }

    private fun buildGraph(): IndoorRoutingGraph {
        val nodes = linkedMapOf<String, IndoorNode>()
        val edges = mutableListOf<IndoorEdge>()

        fun addWaypoint(
            id: String,
            x: Int,
            y: Int,
            label: String = "Hallway",
            roomId: String? = null,
        ) {
            nodes[id] = IndoorNode(
                id = id,
                floorPlanId = FloorPlanCatalog.SIERRA_FIRST_FLOOR_ID,
                position = PlanPoint(x / TRACE_WIDTH, y / TRACE_HEIGHT),
                label = label,
                roomId = roomId,
            )
        }

        fun connectWaypoints(vararg waypointIds: String) {
            for (index in 1 until waypointIds.size) {
                val fromId = waypointIds[index - 1]
                val toId = waypointIds[index]
                val from = nodes.getValue(fromId).position
                val to = nodes.getValue(toId).position

                // Scale X by the image aspect ratio so both deltas use the same units.
                val dx = (to.x - from.x) * IMAGE_ASPECT
                val dy = (to.y - from.y).toDouble()
                edges.add(IndoorEdge(fromId, toId, hypot(dx, dy)))
            }
        }

        fun addRoomDoor(roomNumber: String, side: String, x: Int, y: Int, hallwayId: String) {
            val doorId = "door-$roomNumber-$side"
            addWaypoint(doorId, x, y, "Room $roomNumber doorway", "$BUILDING_ID-$roomNumber")
            connectWaypoints(hallwayId, doorId)
        }

        // Parallel corridors with north and south cross-connections.
        addWaypoint("northwest", 428, 480)
        addWaypoint("northeast", 570, 480)
        addWaypoint("west-1212", 428, 501)
        addWaypoint("east-1212", 570, 501)
        addWaypoint("west-1222", 428, 675)
        addWaypoint("east-1222", 570, 675)
        addWaypoint("west-center", 428, 684)
        addWaypoint("east-center", 570, 684)
        addWaypoint("west-1232", 428, 695)
        addWaypoint("east-1232", 570, 695)
        addWaypoint("west-1242", 428, 869)
        addWaypoint("east-1242", 570, 869)
        addWaypoint("southwest", 428, 911)
        addWaypoint("southeast", 570, 911)
        connectWaypoints("northwest", "northeast")
        connectWaypoints("northwest", "west-1212", "west-1222", "west-center", "west-1232", "west-1242", "southwest")
        connectWaypoints("northeast", "east-1212", "east-1222", "east-center", "east-1232", "east-1242", "southeast")

        addRoomDoor("1212", "west", 450, 501, "west-1212")
        addRoomDoor("1212", "east", 549, 501, "east-1212")
        addRoomDoor("1222", "west", 450, 675, "west-1222")
        addRoomDoor("1222", "east", 550, 675, "east-1222")
        addRoomDoor("1232", "west", 450, 695, "west-1232")
        addRoomDoor("1232", "east", 549, 695, "east-1232")
        addRoomDoor("1242", "west", 451, 870, "west-1242")
        addRoomDoor("1242", "east", 550, 870, "east-1242")

        // West wing.
        addWaypoint("west-north-alcove", 388, 501)
        addWaypoint("approach-1111", 388, 514)
        connectWaypoints("west-1212", "west-north-alcove", "approach-1111")
        addRoomDoor("1111", "east", 360, 514, "approach-1111")

        addWaypoint("west-wing", 371, 684)
        addWaypoint("approach-1121", 371, 672)
        addWaypoint("approach-1131", 371, 697)
        connectWaypoints("west-center", "west-wing", "approach-1121")
        connectWaypoints("west-wing", "approach-1131")
        addRoomDoor("1121", "east", 349, 672, "approach-1121")
        addRoomDoor("1131", "east", 349, 697, "approach-1131")

        addWaypoint("west-south-alcove", 393, 864)
        connectWaypoints("west-1242", "west-south-alcove")
        addRoomDoor("1141", "east", 364, 869, "west-south-alcove")

        // East wing. The draft shows access to 1344 through the 1336 suite.
        addWaypoint("east-north-alcove", 614, 501)
        addWaypoint("approach-1314", 614, 512)
        connectWaypoints("east-1212", "east-north-alcove", "approach-1314")
        addRoomDoor("1314", "west", 635, 512, "approach-1314")

        addWaypoint("east-wing", 614, 684)
        addWaypoint("approach-1324", 614, 672)
        addWaypoint("approach-1334", 614, 700)
        connectWaypoints("east-center", "east-wing", "approach-1324")
        connectWaypoints("east-wing", "approach-1334")
        addRoomDoor("1324", "west", 652, 672, "approach-1324")
        addRoomDoor("1334", "west", 652, 700, "approach-1334")
        addWaypoint("suite-1336-entry", 611, 713)
        addWaypoint("suite-1336-turn", 631, 732)
        addWaypoint("suite-1336", 631, 793)
        connectWaypoints("approach-1334", "suite-1336-entry", "suite-1336-turn", "suite-1336")
        addRoomDoor("1344", "west", 652, 793, "suite-1336")

        // Lower double doors and the adjoining hallway.
        addWaypoint("south-entry", 405, 1060, EAST_ENTRANCE)
        addWaypoint("approach-1411-south", 405, 1036)
        addWaypoint("approach-1411-north", 405, 957)
        addWaypoint("south-entry-hall", 405, 911)
        addWaypoint("approach-1422", 441, 911)
        addWaypoint("approach-1432", 615, 911)
        // The campus North Entrance sits between Room 1344 and the men's restroom.
        addWaypoint("north-entry-turn", 680, 894)
        addWaypoint("north-entry", 777, 894, NORTH_ENTRANCE)
        connectWaypoints("south-entry", "approach-1411-south", "approach-1411-north", "south-entry-hall", "southwest")
        connectWaypoints("southwest", "approach-1422", "southeast", "approach-1432")
        connectWaypoints("approach-1432", "north-entry-turn", "north-entry")
        addRoomDoor("1411", "southeast", 384, 1036, "approach-1411-south")
        addRoomDoor("1411", "northeast", 384, 957, "approach-1411-north")
        addRoomDoor("1422", "north", 441, 943, "approach-1422")
        addRoomDoor("1432", "north", 615, 943, "approach-1432")

        return IndoorRoutingGraph(
            buildingId = BUILDING_ID,
            planRevisions = mapOf(FloorPlanCatalog.SIERRA_FIRST_FLOOR_ID to "reference-draft-2"),
            nodes = nodes.values.toList(),
            edges = edges,
            entrances = listOf(
                IndoorEntrance("north-entry", NORTH_ENTRANCE, isMain = true),
                IndoorEntrance("south-entry", EAST_ENTRANCE),
            ),
        )
    }
}
