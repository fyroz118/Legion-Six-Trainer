package ai.venice.legionsix.data

enum class Kind { WORK, REST, NOTE }

data class Step(
    val kind: Kind,
    val title: String,
    val detail: String = "",
    val secs: Int = 0,
    val set: String? = null,
    val label: String? = null
)

data class Presc(
    val from: Int,
    val to: Int,
    val name: String,
    val sets: Int,
    val reps: Int,
    val timed: Boolean = false,
    val per: String? = null,
    val load: String? = null,
    val extra: List<Presc> = emptyList()
)

private fun p(
    from: Int, to: Int, name: String, sets: Int, reps: Int,
    timed: Boolean = false, per: String? = null, load: String? = null,
    extra: List<Presc> = emptyList()
) = Presc(from, to, name, sets, reps, timed, per, load, extra)

data class Block(
    val id: Int,
    val name: String,
    val tag: String,
    val a: Map<String, List<Presc>>,
    val b: Map<String, List<Presc>>
)

object Program {

    val slotsA = listOf("push", "squat", "hinge", "neck", "grip", "brace")
    val slotsB = listOf("pullh", "pullv", "carry", "land", "calf", "plank")

    val slotNames = mapOf(
        "push" to "Push", "squat" to "Squat", "hinge" to "Hinge",
        "neck" to "Neck", "grip" to "Grip", "brace" to "Brace",
        "pullh" to "Horizontal pull", "pullv" to "Vertical pull",
        "carry" to "Carry", "land" to "Landing", "calf" to "Calf", "plank" to "Side plank"
    )

    val blocks: Map<Int, Block> = mapOf(
        1 to Block(
            1, "Block one", "Foundations",
            mapOf(
                "push" to listOf(
                    p(1, 2, "Incline push-up", 3, 6),
                    p(3, 4, "Incline push-up", 3, 10),
                    p(5, 8, "Flat push-up", 3, 6),
                    p(9, 12, "Flat push-up", 3, 10, extra = listOf(p(9, 12, "Feet-elevated push-up", 3, 5)))
                ),
                "squat" to listOf(
                    p(1, 2, "Bodyweight squat, 3 s down", 3, 10),
                    p(3, 4, "Split squat", 3, 6, per = "leg"),
                    p(5, 8, "Split squat", 3, 10, per = "leg"),
                    p(9, 12, "Rear-foot elevated split squat", 3, 6, per = "leg")
                ),
                "hinge" to listOf(
                    p(1, 2, "Hip bridge", 3, 12),
                    p(3, 4, "Single-leg RDL, water can", 3, 6, per = "leg"),
                    p(5, 8, "Single-leg RDL, water can", 3, 10, per = "leg"),
                    p(9, 12, "Backpack deadlift", 3, 8, load = "15 kg")
                ),
                "neck" to listOf(
                    p(1, 2, "4-direction neck isometric", 2, 10, timed = true),
                    p(3, 4, "4-direction neck isometric", 3, 10, timed = true),
                    p(5, 8, "4-direction neck isometric", 3, 15, timed = true),
                    p(9, 12, "4-direction neck isometric", 4, 15, timed = true,
                        extra = listOf(p(9, 12, "Chin tuck", 3, 10)))
                ),
                "grip" to listOf(
                    p(1, 2, "Dead hang", 3, 15, timed = true),
                    p(3, 4, "Dead hang", 3, 20, timed = true),
                    p(5, 8, "Dead hang", 3, 25, timed = true),
                    p(9, 12, "Towel hang", 3, 30, timed = true)
                ),
                "brace" to listOf(
                    p(1, 2, "Dead bug", 3, 6, per = "side"),
                    p(3, 4, "Dead bug", 3, 8, per = "side"),
                    p(5, 8, "Dead bug", 3, 10, per = "side"),
                    p(9, 12, "Suitcase hold", 3, 20, timed = true, per = "side")
                )
            ),
            mapOf(
                "pullh" to listOf(
                    p(1, 2, "Band row", 4, 10),
                    p(3, 4, "Table row", 4, 8),
                    p(5, 8, "Table row", 4, 12),
                    p(9, 12, "Towel row under table", 4, 8)
                ),
                "pullv" to listOf(
                    p(1, 2, "Pull-up negative", 3, 2),
                    p(3, 4, "Pull-up negative", 3, 3),
                    p(5, 8, "Pull-up negative", 3, 4),
                    p(9, 12, "Pull-up negative", 3, 5)
                ),
                "carry" to listOf(
                    p(1, 2, "Carry", 1, 40, load = "15 kg"),
                    p(3, 4, "Carry, faster", 1, 40, load = "15 kg"),
                    p(5, 8, "Carry", 1, 40, load = "20 kg"),
                    p(9, 12, "Carry", 1, 40, load = "25 kg")
                ),
                "land" to listOf(
                    p(1, 2, "Step-off 20 cm, stick the landing", 3, 5),
                    p(3, 4, "Step-off 30 cm, stick", 3, 5),
                    p(5, 8, "Step-off 30 cm, eyes closed", 3, 5),
                    p(9, 12, "Step-off 40 cm, load in pack", 3, 5)
                ),
                "calf" to listOf(
                    p(1, 2, "Single-leg calf raise", 3, 10),
                    p(3, 4, "Single-leg calf raise", 3, 12),
                    p(5, 8, "Single-leg calf raise", 3, 15),
                    p(9, 12, "Single-leg calf raise off a step", 3, 15)
                ),
                "plank" to listOf(
                    p(1, 2, "Side plank", 3, 15, timed = true, per = "side"),
                    p(3, 4, "Side plank", 3, 20, timed = true, per = "side"),
                    p(5, 8, "Side plank", 3, 25, timed = true, per = "side"),
                    p(9, 12, "Side plank", 3, 30, timed = true, per = "side")
                )
            )
        ),
        2 to Block(
            2, "Block two", "Skill Development",
            mapOf(
                "push" to listOf(
                    p(1, 2, "Flat push-up", 3, 10),
                    p(3, 4, "Feet-elevated push-up", 3, 6),
                    p(5, 8, "Feet-elevated push-up", 3, 10),
                    p(9, 12, "Archer push-up", 3, 5, per = "side")
                ),
                "squat" to listOf(
                    p(1, 2, "Rear-foot elevated split squat", 3, 8, per = "leg"),
                    p(3, 4, "Rear-foot elevated split squat", 3, 10, per = "leg"),
                    p(5, 8, "Rear-foot elevated split squat", 3, 10, per = "leg", load = "+5 kg"),
                    p(9, 12, "Pistol to a box", 3, 5, per = "leg")
                ),
                "hinge" to listOf(
                    p(1, 2, "Backpack deadlift", 3, 10, load = "20 kg"),
                    p(3, 4, "Backpack deadlift", 3, 10, load = "25 kg"),
                    p(5, 8, "Backpack deadlift", 3, 8, load = "30 kg"),
                    p(9, 12, "Single-leg RDL", 3, 10, per = "leg", load = "12 kg")
                ),
                "neck" to listOf(
                    p(1, 2, "4-direction neck isometric", 4, 15, timed = true,
                        extra = listOf(p(1, 2, "Chin tuck", 3, 12))),
                    p(3, 4, "4-direction neck isometric, 2 kg plate on forehead", 4, 15, timed = true),
                    p(5, 8, "4-direction neck isometric, 2 kg plate", 5, 15, timed = true),
                    p(9, 12, "4-direction neck isometric, 2 kg plate", 5, 15, timed = true)
                ),
                "grip" to listOf(
                    p(1, 2, "Towel hang", 3, 20, timed = true),
                    p(3, 4, "Towel hang", 3, 25, timed = true),
                    p(5, 8, "Towel hang", 3, 30, timed = true),
                    p(9, 12, "One-arm hang", 3, 10, timed = true, per = "side")
                ),
                "brace" to listOf(
                    p(1, 2, "Suitcase hold", 3, 25, timed = true, per = "side"),
                    p(3, 4, "Suitcase hold", 3, 30, timed = true, per = "side"),
                    p(5, 8, "Suitcase hold", 3, 35, timed = true, per = "side"),
                    p(9, 12, "Suitcase carry", 3, 20, per = "side", load = "20 kg")
                )
            ),
            mapOf(
                "pullh" to listOf(
                    p(1, 2, "Towel row", 4, 8),
                    p(3, 4, "Towel row", 4, 10),
                    p(5, 8, "Towel row", 4, 12),
                    p(9, 12, "Single-arm row", 4, 8, per = "side")
                ),
                "pullv" to listOf(
                    p(1, 2, "Pull-up negative", 3, 5),
                    p(3, 4, "Pull-up negative", 4, 5),
                    p(5, 8, "Band-assisted pull-up", 4, 5),
                    p(9, 12, "Pull-up", 4, 3)
                ),
                "carry" to listOf(
                    p(1, 2, "Carry", 1, 40, load = "25 kg"),
                    p(3, 4, "Carry", 1, 40, load = "27 kg"),
                    p(5, 8, "Carry", 1, 40, load = "30 kg"),
                    p(9, 12, "Carry", 1, 40, load = "33 kg")
                ),
                "land" to listOf(
                    p(1, 2, "Step-off 40 cm, loaded", 3, 5),
                    p(3, 4, "Step-off 40 cm, one leg", 3, 4),
                    p(5, 8, "Step-off 50 cm, loaded", 3, 5),
                    p(9, 12, "Step-off 50 cm, eyes closed", 3, 4)
                ),
                "calf" to listOf(
                    p(1, 2, "Calf raise off a step", 3, 15),
                    p(3, 4, "Calf raise off a step", 3, 18, load = "5 kg"),
                    p(5, 8, "Calf raise off a step", 3, 20, load = "10 kg"),
                    p(9, 12, "Single-leg calf raise", 3, 12)
                ),
                "plank" to listOf(
                    p(1, 2, "Side plank", 3, 30, timed = true, per = "side"),
                    p(3, 4, "Side plank", 3, 35, timed = true, per = "side"),
                    p(5, 8, "Side plank", 3, 40, timed = true, per = "side"),
                    p(9, 12, "Side plank + reach-through", 3, 45, timed = true, per = "side")
                )
            )
        ),
        3 to Block(
            3, "Block three", "Movement & Safety",
            mapOf(
                "push" to listOf(p(1, 12, "Push-up, maintenance", 2, 8)),
                "squat" to listOf(p(1, 12, "Rear-foot elevated split squat", 2, 8, per = "leg")),
                "hinge" to listOf(p(1, 12, "Backpack deadlift", 2, 8, load = "30 kg")),
                "neck" to listOf(p(1, 12, "4-direction neck isometric", 3, 15, timed = true)),
                "grip" to listOf(p(1, 12, "Dead hang", 2, 30, timed = true)),
                "brace" to listOf(p(1, 12, "Suitcase hold", 2, 30, timed = true, per = "side"))
            ),
            mapOf(
                "pullh" to listOf(p(1, 12, "Towel row", 2, 8)),
                "pullv" to listOf(p(1, 12, "Pull-up", 2, 3)),
                "carry" to listOf(p(1, 12, "Carry", 1, 40, load = "30 kg")),
                "land" to listOf(p(1, 12, "Step-off 40 cm, stick", 3, 4)),
                "calf" to listOf(p(1, 12, "Calf raise off a step", 2, 15)),
                "plank" to listOf(p(1, 12, "Side plank", 2, 40, timed = true, per = "side"))
            )
        )
    )

    val schedule: Map<Int, Map<String, List<String>>> = mapOf(
        1 to mapOf(
            "mon" to listOf("A"), "tue" to listOf("skill"), "wed" to listOf("aerobic"),
            "thu" to listOf("B"), "fri" to emptyList(), "sat" to listOf("pressure"), "sun" to listOf("ruck")
        ),
        2 to mapOf(
            "mon" to listOf("A"), "tue" to listOf("skill"), "wed" to listOf("p1"),
            "thu" to listOf("B"), "fri" to emptyList(), "sat" to listOf("p2"), "sun" to listOf("ruck")
        ),
        3 to mapOf(
            "mon" to listOf("A"), "tue" to listOf("kdef"), "wed" to listOf("p1"),
            "thu" to listOf("B"), "fri" to emptyList(), "sat" to listOf("p2"), "sun" to listOf("ruck")
        )
    )

    val names = mapOf(
        "A" to "Strength A", "B" to "Strength B",
        "skill" to "Skill — boxing footwork & wrestling movement",
        "kdef" to "Skill — movement, awareness & exit footwork",
        "aerobic" to "Aerobic", "pressure" to "Pressure day",
        "p1" to "Pressure day 1", "p2" to "Pressure day 2",
        "ruck" to "Ruck", "feet" to "Daily twelve"
    )

    val aer = listOf(
        p(1, 3, "Walk 3 / jog 2, repeat", 1, 30),
        p(4, 6, "Continuous easy jog or brisk walk-jog", 1, 40),
        p(7, 9, "Continuous easy", 1, 45),
        p(10, 12, "Continuous easy", 1, 60)
    )

    val ruck: Map<Int, List<Presc>> = mapOf(
        1 to listOf(
            p(1, 2, "Ruck", 1, 4, load = "6 kg"),
            p(3, 4, "Ruck", 1, 5, load = "8 kg"),
            p(5, 6, "Ruck — night", 1, 5, load = "10 kg"),
            p(7, 8, "Ruck", 1, 6, load = "10 kg"),
            p(9, 10, "Ruck — night", 1, 8, load = "8 kg"),
            p(11, 12, "Ruck — night", 1, 10, load = "6 kg")
        ),
        2 to listOf(
            p(1, 2, "Night ruck", 1, 6, load = "10 kg"),
            p(3, 4, "Night ruck", 1, 7, load = "10 kg"),
            p(5, 6, "Night ruck", 1, 8, load = "12 kg"),
            p(7, 8, "Night ruck, hills", 1, 8, load = "10 kg"),
            p(9, 10, "Night ruck", 1, 10, load = "10 kg"),
            p(11, 12, "Night ruck, unfamiliar route", 1, 10, load = "8 kg")
        ),
        3 to listOf(p(1, 12, "Night ruck, cold", 1, 10, load = "10 kg"))
    )

    // High-risk partner, projectile and weapon material is intentionally not stored in the app.
    val fall = mapOf<Int, List<Presc>>()
    val proj = mapOf<Int, List<Presc>>()
    val crush = mapOf<Int, List<Presc>>()
    val hide = mapOf<Int, List<Presc>>()

    fun pick(list: List<Presc>, week: Int): Presc =
        list.firstOrNull { week in it.from..it.to } ?: list.last()
}
