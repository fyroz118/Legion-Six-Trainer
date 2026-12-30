package ai.venice.legionsix.data

object SessionBuilder {

    private fun repsText(p: Presc): String =
        if (p.timed) "${p.reps} s"
        else if (p.per != null) "${p.reps} / ${p.per} reps"
        else "${p.reps} reps"

    fun build(block: Int, week: Int, key: String, partner: Boolean): List<Step> = when (key) {
        "A", "B" -> strength(block, week, key)
        "feet" -> feet()
        "skill", "kdef" -> skill(block, week)
        "aerobic" -> {
            val a = Program.pick(Program.aer, week)
            listOf(
                Step(Kind.NOTE, "Aerobic", "Full sentences out loud the whole way. If you can't say a sentence, you're too fast."),
                Step(Kind.WORK, a.name, "${a.reps} min", a.reps * 60, label = "Aerobic")
            )
        }
        "ruck" -> {
            val r = Program.pick(Program.ruck.getValue(block), week)
            listOf(
                Step(Kind.NOTE, r.name, "${r.reps} km at ${r.load}. Headlamp, phone, no music. Shorten the stride, head up."),
                Step(Kind.WORK, r.name, "${r.reps} km · ${r.load}", 0, label = "Ruck")
            )
        }
        "pressure" -> pressure(block, week, week % 2 == 0, partner)
        "p1" -> pressure(block, week, true, partner)
        "p2" -> spar(week) + scenario(week) + listOf(
            Step(Kind.WORK, "Target map at full speed", "Hands-up rule enforced. Every combination ends in three.", 600, label = "Targets"),
            Step(Kind.NOTE, "Debrief out loud", "What worked, what didn't, one thing to change.")
        )
        else -> emptyList()
    }

    private fun strength(block: Int, week: Int, day: String): List<Step> {
        val blk = Program.blocks.getValue(block)
        val slots = if (day == "A") Program.slotsA else Program.slotsB
        val table = if (day == "A") blk.a else blk.b
        val deload = week == 5 || week == 9

        val out = mutableListOf(
            Step(Kind.NOTE, "Warm-up", "2 min march in place, 10 arm circles, 10 bodyweight squats. Two in reserve. Form break ends the set.")
        )

        slots.forEachIndexed { si, slot ->
            val p = Program.pick(table.getValue(slot), week)
            val sets = if (deload) maxOf(2, Math.round(p.sets * 0.6f)) else p.sets
            val parts = listOf(p.copy(sets = sets)) + p.extra

            parts.forEachIndexed { pi, part ->
                for (i in 1..part.sets) {
                    val detail = repsText(part) + (part.load?.let { " · $it" } ?: "")
                    out += Step(
                        Kind.WORK, part.name, detail,
                        if (part.timed) part.reps else 0,
                        set = "$i/${part.sets}", label = Program.slotNames[slot]
                    )
                    val last = i == part.sets && pi == parts.lastIndex && si == slots.lastIndex
                    if (!last) {
                        val rest = if (si < 3 && i == part.sets && pi == parts.lastIndex) 120 else 45
                        out += Step(Kind.REST, "Rest", "Breathe. Reset the brace.", rest)
                    }
                }
            }
        }
        return out
    }

    private fun feet(): List<Step> {
        val cues = listOf(
            "Edge walks, heel to toe", "Slow calf raises", "Toe spreads and curls",
            "Weight to the outside edge, then the inside", "Single-leg balance",
            "Walk on the balls of your feet"
        )
        val out = mutableListOf(
            Step(Kind.NOTE, "Daily twelve", "Barefoot six minutes, then the same six in shoes. Concrete. Every day.")
        )
        cues.forEach { out += Step(Kind.WORK, it, "Barefoot", 60, label = "Barefoot") }
        out += Step(Kind.NOTE, "Shoes on", "Same six. Edge walks, calf raises, toe spreads, balance.")
        cues.forEach { out += Step(Kind.WORK, it, "In shoes", 60, label = "In shoes") }
        return out
    }

    private fun pressure(block: Int, week: Int, circuit: Boolean, partner: Boolean): List<Step> {
        val solo = !partner
        val out = mutableListOf(Step(Kind.NOTE, "Pressure day", "Fixed order. Do not rearrange it."))

        val f = Program.pick(Program.fall.getValue(block), week)
        out += Step(Kind.NOTE, "Falling — 5 min", "${f.name} · ${f.reps} reps. Chin to chest, slap the ground with a flat arm, exhale on contact.")
        out += Step(Kind.WORK, f.name, "${f.reps} reps", 0, label = "Falling")

        val pj = Program.pick(Program.proj.getValue(block), week)
        out += Step(
            Kind.WORK,
            if (solo) "Wall-ball throws and rebound catch-step" else pj.name,
            "Score out loud, out of 20", 300, label = "Projectiles"
        )

        val cr = Program.pick(Program.crush.getValue(block), week)
        val crushText = if (solo) "Doorway brace — arms up on the frame, breathe against it" else cr.name
        val sets = if (solo) 3 else cr.sets
        for (i in 1..sets) {
            out += Step(
                Kind.WORK, crushText,
                "${cr.reps} s. Arms up before compression, chin down, one leg back, breathe out against the load, look for the drift.",
                cr.reps, set = "$i/$sets", label = "Crush"
            )
            if (i < sets) out += Step(Kind.REST, "Rest", "Shake the arms out.", 45)
        }

        if (circuit) {
            val rounds = if (solo) 4 else 3
            out += Step(
                Kind.NOTE, "Pressure circuit — $rounds rounds",
                "30 s wall sit, 10 stand-ups, 40 m carry, 20 s dead hang, 10 step-offs, 30 s doorway brace. 60 s between rounds."
            )
            for (r in 1..rounds) {
                out += Step(Kind.WORK, "Wall sit", "30 s", 30, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "10 stand-ups", "From the floor, no hands", 0, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "40 m carry", "Loaded", 0, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "Dead hang", "20 s", 20, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "10 step-offs", "Stick each landing", 0, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "Doorway brace", "30 s", 30, set = "$r/$rounds", label = "Circuit")
                if (r < rounds) out += Step(Kind.REST, "Rest 60 s", "Breathe. Then again.", 60)
            }
        } else {
            out += Step(Kind.NOTE, "Intervals", "8 × 20 s ${if (solo) "stairs" else "hill or stair"}, walk down. 60 s between.")
            for (i in 1..8) {
                out += Step(Kind.WORK, "${if (solo) "Stairs" else "Hill"} ×20 s", "Hard, not maximal", 20, set = "$i/8", label = "Intervals")
                out += Step(Kind.REST, "Walk down", "60 s", 60)
            }
        }

        val hd = Program.pick(Program.hide.getValue(block), week)
        out += Step(Kind.WORK, hd.name, "Corner or doorway, eyes up, count exits, breathe 4 in / 6 out", hd.reps, label = "Hide")
        out += Step(Kind.WORK, "Recce under load", "Walk the immediate area talking out loud — exits, shutters, crowd temperature", 480, label = "Recce")
        if (block > 1) out += Step(Kind.WORK, "Target-map drill", "Call-out, number drill, three-hit bursts. Hands-up rule enforced.", 600, label = "Targets")
        return out
    }

    private fun spar(week: Int): List<Step> {
        val fmt = when {
            week >= 12 -> "Alternating rounds: MT, wrestling, mixed"
            week == 11 -> "Wrestling from the wall — back to wall, escape"
            week == 10 -> "Muay Thai — hands, teep, knees in clinch, 60%"
            week == 8 -> "Wrestling, pummelling only"
            week == 7 -> "Muay Thai — hands and teep, 60%"
            else -> "Muay Thai, hands only, 50%"
        }
        val rounds = if (week >= 10) 3 else 2
        val out = mutableListOf(
            Step(Kind.NOTE, "Sparring", "$fmt. $rounds rounds of 90 s, 60 s rest. Controlled, not competitive. Someone lands clean and you reset.")
        )
        for (i in 1..rounds) {
            out += Step(Kind.WORK, "Round $i", fmt, 90, set = "$i/$rounds", label = "Spar")
            out += Step(Kind.REST, "Rest 60 s", "Breathe. Nobody wins a round.", 60)
        }
        return out
    }

    private fun scenario(week: Int): List<Step> {
        val list = when {
            week >= 11 -> listOf(
                "Stairs — retreat down, don't turn your back",
                "Night — headlamp on, they come from the dark side",
                "Crowd walk — narrow passage, jostling, one grab attempt",
                "De-escalation — two minutes of talking him down"
            )
            week >= 7 -> listOf(
                "Doorway — you're in a frame, they push through. Arms up before the squeeze",
                "Wall — back to a wall, crowd pressing, find the drift",
                "De-escalation — two minutes, hands up, no strike"
            )
            else -> listOf("Doorway", "Wall")
        }
        val out = mutableListOf(
            Step(Kind.NOTE, "Scenario", "Partner-driven, no choreography. They set the problem, you solve it. Debrief out loud: what would have killed me.")
        )
        list.forEach { out += Step(Kind.WORK, it, "10–15 min", 0, label = "Scenario") }
        return out
    }

    private fun skill(block: Int, week: Int): List<Step> {
        val out = mutableListOf<Step>()
        out += Step(
            Kind.NOTE,
            "Skill session",
            "Non-contact combat-sport conditioning. Use open space or a heavy bag. All combinations are shadowboxing patterns: no partner targets, weapon drills or forceful contact."
        )

        out += Step(
            Kind.WORK,
            "Stance and footwork",
            "2 min · relaxed stance, short forward/backward steps, lateral steps, then return to stance. Keep balance and breathe.",
            120,
            label = "Skill"
        )

        val combos = listOf(
            "Combo 1 — jab, cross, reset" to
                "From a comfortable boxing stance: lead straight, rear straight, bring both hands back to guard, pause and reset your feet. Shadowbox or use a bag; do not strike a person.",
            "Combo 2 — jab, cross, lead hook, reset" to
                "Lead straight, rear straight, compact lead hook through a comfortable range, then return to stance. Keep the movement controlled and avoid over-rotating.",
            "Combo 3 — jab, step out, cross, reset" to
                "Lead straight, take a small balanced angle step, rear straight into open space or a bag, then recover your stance. Prioritise foot placement over speed.",
            "Combo 4 — double jab, cross, exit step" to
                "Two light lead-hand straights, one rear straight, then step away and reset. Keep the sequence smooth and stop if your balance or shoulder position deteriorates."
        )

        combos.forEachIndexed { index, combo ->
            out += Step(
                Kind.WORK,
                combo.first,
                combo.second,
                90,
                set = "${index + 1}/4",
                label = "Combo"
            )
            if (index < combos.lastIndex) {
                out += Step(Kind.REST, "Reset", "Relax the shoulders, breathe and prepare for the next round.", 30)
            }
        }

        out += Step(
            Kind.WORK,
            "Shadowboxing flow",
            "2 min · choose one of the four combinations, move lightly between repetitions, and reset after every sequence. Smooth technique only.",
            120,
            label = "Skill"
        )
        out += Step(
            Kind.WORK,
            "Wrestling stance movement",
            "2 min · maintain a comfortable athletic base; practise short forward, backward and lateral steps with controlled level changes. Solo movement only.",
            120,
            label = "Skill"
        )
        out += Step(
            Kind.WORK,
            "Balance and exit footwork",
            "2 min · step diagonally away, regain a stable stance, scan the space and repeat in both directions without rushing.",
            120,
            label = "Skill"
        )
        out += Step(
            Kind.NOTE,
            "Cooldown",
            "Walk slowly for one minute. Let breathing settle. Record any discomfort and keep the next session within your current capacity."
        )
        return out
    }
}
