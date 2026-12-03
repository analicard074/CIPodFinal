package com.example.cipod_final.indoor

data class RoomLabel(val roomId: String, val point: PlanPoint)

/** Positions measured from the supplied annotated Sierra image, normalized to the matching plan. */
object RoomLabelRegistry {
    const val SIERRA_PLAN = "sierra-first-floor-reference-draft"
    const val SIERRA_REVISION = "reference-draft-2"

    // Centers are measured from room interiors in the bundled 1668 x 2400 PNG, not copied
    // from the annotation's differently padded canvas.
    private val centers = mapOf(
        "1111" to (.272182f to .372917f), "1121" to (.267386f to .434167f),
        "1131" to (.267386f to .505000f), "1141" to (.273381f to .566250f),
        "1112" to (.377098f to .372500f), "1119" to (.369305f to .420000f),
        "1132" to (.369305f to .527083f), "1139" to (.377098f to .578333f),
        "1212" to (.497002f to .372500f), "1222" to (.495803f to .439167f),
        "1232" to (.496403f to .504583f), "1242" to (.500600f to .571250f),
        "1312" to (.617506f to .372500f), "1323" to (.625300f to .420000f),
        "1336" to (.625300f to .527083f),
        "1314" to (.722422f to .372500f), "1324" to (.728417f to .434167f),
        "1334" to (.728417f to .505000f), "1344" to (.730216f to .566250f),
        "1411" to (.312950f to .690417f), "1422" to (.472422f to .690417f),
        "1432" to (.576139f to .690417f), "1444" to (.654077f to .716667f),
        "1301" to (.716427f to .304167f), "1303" to (.755995f to .297917f),
        "1305" to (.794365f to .300000f),
    )

    val labels: List<RoomLabel> = centers.mapNotNull { (number, point) ->
        RoomDirectory.find("sierra-hall", "sierra-hall-$number")?.takeIf {
            it.floorPlanId == SIERRA_PLAN
        }?.let { RoomLabel(it.id, PlanPoint(point.first, point.second)) }
    }

    fun forPlan(plan: FloorPlan): List<RoomLabel> =
        if (plan.id == SIERRA_PLAN && plan.revision == SIERRA_REVISION) labels else emptyList()

    fun find(roomId: String, plan: FloorPlan): RoomLabel? =
        forPlan(plan).firstOrNull { it.roomId == roomId }

    fun highlight(roomId: String, plan: FloorPlan): RoomHighlight? {
        if (plan.id != SIERRA_PLAN || plan.revision != SIERRA_REVISION) return null
        val room = RoomDirectory.find("sierra-hall", roomId) ?: return null
        val (left, top, right, bottom) = bounds[room.number] ?: return null
        return RoomHighlight(room.id, plan.id, plan.revision, left, top, right, bottom)
    }

    // Room interior bounds traced against the original PNG and inset from the visible walls.
    private val bounds = mapOf(
        "1111" to listOf(.190048f,.342917f,.354317f,.402917f), "1121" to listOf(.191247f,.399583f,.343525f,.468750f),
        "1131" to listOf(.191247f,.475417f,.343525f,.534583f), "1141" to listOf(.190048f,.531250f,.356715f,.601250f),
        "1112" to listOf(.351918f,.362083f,.402278f,.382917f), "1119" to listOf(.336331f,.388750f,.402278f,.451250f),
        "1132" to listOf(.336331f,.492917f,.402278f,.561250f), "1139" to listOf(.351918f,.567083f,.402278f,.589583f),
        "1212" to listOf(.444245f,.342083f,.549760f,.402917f), "1222" to listOf(.441847f,.409583f,.549760f,.468750f),
        "1232" to listOf(.443046f,.475417f,.549760f,.533750f), "1242" to listOf(.451439f,.540417f,.549760f,.602083f),
        "1312" to listOf(.591727f,.362083f,.643285f,.382917f), "1323" to listOf(.591727f,.388750f,.658873f,.451250f),
        "1336" to listOf(.591727f,.492917f,.658873f,.561250f),
        "1314" to listOf(.636091f,.342083f,.808753f,.402917f), "1324" to listOf(.649281f,.399583f,.807554f,.468750f),
        "1334" to listOf(.649281f,.475417f,.807554f,.534583f), "1344" to listOf(.652878f,.531250f,.807554f,.601250f),
        "1411" to listOf(.247602f,.653750f,.378297f,.727083f), "1422" to listOf(.426259f,.653750f,.518585f,.727083f),
        "1432" to listOf(.528177f,.653750f,.624101f,.727083f), "1444" to listOf(.633693f,.706250f,.674460f,.727083f),
        "1301" to listOf(.698441f,.285417f,.734412f,.322917f), "1303" to listOf(.742806f,.285417f,.769185f,.310417f),
        "1305" to listOf(.775180f,.277083f,.813549f,.322917f),
    )
}
