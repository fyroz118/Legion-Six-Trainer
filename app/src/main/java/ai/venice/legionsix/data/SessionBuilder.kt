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
        "p2" -> pressureTwo(week)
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
        val out = mutableListOf(
            Step(Kind.NOTE, "Pressure day", "Conditioning, balance and awareness. Keep every drill non-contact and stop before technique deteriorates.")
        )
        val phase = when (week) {
            in 1..4 -> "Foundation: comfortable range, steady breathing and basic balance."
            in 5..8 -> "Development: combine controlled carries, low step-downs and direction changes."
            else -> "Consolidation: maintain form while speaking, scanning the environment and choosing a calm exit."
        }
        out += Step(Kind.NOTE, "Pressure-day progression · week $week", phase)
        out += Step(Kind.WORK, "Controlled floor-to-stand", "Stand up smoothly from the floor, then return under control. Use a hand support if needed.", 0, label = "Mobility")
        out += Step(Kind.WORK, "Reaction-ball catch", "Solo: toss a soft ball against a wall and catch the rebound. Keep distance and speed comfortable.", 300, label = "Coordination")
        if (circuit) {
            val rounds = 3
            out += Step(Kind.NOTE, "Conditioning circuit — $rounds rounds", "30 s wall sit · 10 controlled stand-ups · 40 m carry · 20 s supported hang · 8 low step-downs. Rest 60–90 s between rounds.")
            for (r in 1..rounds) {
                out += Step(Kind.WORK, "Wall sit", "30 s", 30, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "Floor-to-stand", "10 controlled repetitions", 0, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "Carry", "40 m · moderate load", 0, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "Supported hang", "20 s; feet-assisted if needed", 20, set = "$r/$rounds", label = "Circuit")
                out += Step(Kind.WORK, "Low step-down", "8 controlled repetitions", 0, set = "$r/$rounds", label = "Circuit")
                if (r < rounds) out += Step(Kind.REST, "Rest", "60–90 s. Resume only when breathing is controlled.", 90)
            }
        } else {
            out += Step(Kind.NOTE, "Aerobic intervals", "8 × 20 s brisk uphill walk or gentle stair climb. Walk easily for 60–90 s between efforts. No maximal sprinting.")
            for (i in 1..8) {
                out += Step(Kind.WORK, "Brisk incline effort", "20 s at controlled effort", 20, set = "$i/8", label = "Intervals")
                out += Step(Kind.REST, "Easy recovery", "60–90 s", 75)
            }
        }
        out += Step(Kind.WORK, "Situational-awareness walk", "Walk in a familiar, public, well-lit area. Notice exits, open routes and safe places; do not approach or follow anyone.", 480, label = "Awareness")
        out += Step(Kind.WORK, "Calm exit-planning", "In a familiar building, identify two ordinary exits and describe how you would leave calmly without contact.", 300, label = "Awareness")
        out += Step(Kind.WORK, "De-escalation rehearsal", "Practise a calm voice, non-threatening posture, concise boundary and disengagement. No roleplay involving physical attacks.", 120, label = "Communication")
        return out
    }

    private fun pressureTwo(week: Int): List<Step> {
        val out = mutableListOf(
            Step(Kind.NOTE, "Pressure day 2", "Non-contact assessment day. Do not simulate assaults, weapon attacks or physical restraint. Use a coach for any contact sport.")
        )
        val phase = when (week) {
            in 1..6 -> "Doorway and wall awareness: keep a comfortable distance, maintain a clear route and practise leaving calmly."
            in 7..10 -> "De-escalation and route choice: use a calm voice, neutral posture and early disengagement."
            else -> "Stairs, night-time and crowd planning: use familiar, well-lit routes and avoid isolated or unfamiliar challenge drills."
        }
        out += Step(Kind.NOTE, "Scenario focus · week $week", phase)
        out += Step(Kind.WORK, "Non-contact movement round", "90 s · shadowbox lightly or practise neutral footwork in open space. No partner target.", 90, set = "1/3", label = "Movement")
        out += Step(Kind.REST, "Recovery", "60 s easy breathing and posture reset.", 60)
        out += Step(Kind.WORK, "Non-contact movement round", "90 s · repeat at a comfortable pace, prioritising balance and control.", 90, set = "2/3", label = "Movement")
        out += Step(Kind.REST, "Recovery", "60 s easy breathing and posture reset.", 60)
        out += Step(Kind.WORK, "Non-contact movement round", "90 s · finish with a controlled exit step and neutral stance.", 90, set = "3/3", label = "Movement")
        out += Step(Kind.WORK, "Awareness and exit-planning", "5 min · identify ordinary exits, open routes and safe public places in a familiar setting.", 300, label = "Awareness")
        out += Step(Kind.WORK, "De-escalation rehearsal", "2 min · calm voice, concise boundary, non-threatening posture and disengagement.", 120, label = "Communication")
        out += Step(Kind.NOTE, "Debrief", "Record what was noticed, the safest exit option and one improvement for next time.")
        return out
    }

    private fun skill(block: Int, week: Int): List<Step> {
        val out = mutableListOf<Step>()
        out += Step(Kind.NOTE, "Skill session", "Non-contact sport conditioning. Use open space or a heavy bag. Partner drills and sparring require a qualified coach, suitable mats and protective equipment.")
        val focus = when (week) {
            1, 3, 5 -> "Boxing movement: relaxed stance, straight-punch shadowboxing, balance and guard recovery."
            2, 4, 6 -> "Wrestling movement: athletic stance, short level changes, forward/backward/lateral steps. No takedowns."
            7, 9, 11 -> "Boxing movement: add controlled angle steps and varied footwork while shadowboxing."
            else -> "Wrestling movement: stance transitions, lateral movement and stable level changes. Solo only."
        }
        out += Step(Kind.NOTE, "Week $week focus", focus)
        out += Step(Kind.WORK, "Stance and footwork", "2 min · relaxed stance, short forward/backward steps, lateral steps, then return to stance. Keep balance and breathe.", 120, label = "Skill")
        val combos = listOf(
            "Combo 1 — jab, cross, reset" to "Shadowbox: lead straight, rear straight, return hands to a comfortable guard and reset your feet. No person as a target.",
            "Combo 2 — jab, cross, lead hook, reset" to "Add a compact lead hook through a comfortable range. Keep movement controlled and avoid over-rotation.",
            "Combo 3 — jab, step out, cross, reset" to "Take a small balanced angle step between two shadowboxing straights, then recover your stance.",
            "Combo 4 — double jab, cross, exit step" to "Two light lead-hand straights, one rear straight, then step away and reset. Prioritise balance over speed."
        )
        val selected = if (week % 2 == 0) combos.reversed() else combos
        selected.forEachIndexed { index, combo ->
            out += Step(Kind.WORK, combo.first, combo.second, 90, set = "${index + 1}/4", label = "Combo")
            if (index < selected.lastIndex) out += Step(Kind.REST, "Reset", "Relax the shoulders, breathe and prepare for the next round.", 30)
        }
        out += Step(Kind.WORK, "Shadowboxing flow", "2 min · choose a simple sequence, move lightly and reset after every repetition. Smooth technique only.", 120, label = "Skill")
        out += Step(Kind.WORK, "Wrestling stance movement", "2 min · comfortable athletic base; short forward, backward and lateral steps with controlled level changes. Solo movement only.", 120, label = "Skill")
        out += Step(Kind.WORK, "Balance and exit footwork", "2 min · step diagonally away, regain a stable stance, scan the space and repeat in both directions.", 120, label = "Skill")
        if (block == 3) {
            out += Step(Kind.WORK, "Awareness and disengagement", "Practise creating distance, keeping a clear route to an exit and leaving early. No weapon or disarming practice.", 180, label = "Safety")
        }
        out += Step(Kind.NOTE, "Cooldown", "Walk slowly for one minute. Let breathing settle. Record discomfort and keep the next session within current capacity.")
        return out
    }
}
