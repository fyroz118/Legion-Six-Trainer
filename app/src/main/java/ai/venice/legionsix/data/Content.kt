package ai.venice.legionsix.data

data class Gate(val n: Int, val block: Int, val week: Int, val title: String, val items: List<String>)

object Content {
    val gates = listOf(
        Gate(1, 1, 4, "Gate 1 — week 4", listOf("800 m easy time trial; record time", "10 controlled floor-to-stand repetitions", "40 m carry at current safe load", "5 low step-downs with stable landing", "2 min balance and direction-change test", "2 min calm breathing and verbal exit identification")),
        Gate(2, 1, 8, "Gate 2 — week 8", listOf("800 m repeat; compare with week 4", "10 floor-to-stand repetitions with consistent form", "40 m carry at current safe load", "10 controlled low step-downs", "5 min easy aerobic effort", "5 min situational-awareness walk and de-escalation roleplay")),
        Gate(3, 1, 12, "Gate 3 — week 12", listOf("5 km comfortable ruck; record time and RPE", "10 controlled floor-to-stand repetitions", "40 m carry at current safe load", "Instructor-assessed beginner breakfall on mats only", "10 min calm awareness and exit-planning exercise", "2 min de-escalation roleplay")),
        Gate(4, 2, 4, "Gate 4 — week 4", listOf("800 m easy time trial; compare with prior block", "10 controlled floor-to-stand repetitions", "40 m carry with stable posture", "10 low step-downs with quiet landings", "2 × 90 s supervised technical movement rounds", "5 min situational-awareness walk")),
        Gate(5, 2, 8, "Gate 5 — week 8", listOf("5 km ruck at a sustainable pace", "10 controlled floor-to-stand repetitions", "40 m carry at current safe load", "3 min non-contact shadowboxing flow", "2 × 90 s supervised light technical rounds, protective gear", "First-aid skills review with qualified instructor", "2 min de-escalation roleplay")),
        Gate(6, 2, 12, "Gate 6 — week 12", listOf("10 km ruck only if previously conditioned; record RPE", "10 controlled floor-to-stand repetitions", "40 m carry at current safe load", "3 × 90 s supervised technical sport rounds", "15 min calm awareness and route-planning exercise", "Doorway and crowd-exit scenario: avoid contact and reach a safe exit")),
        Gate(7, 3, 4, "Gate 7 — week 4", listOf("60 s non-contact movement and exit-footwork assessment", "Direction-change balance test: 8/10 controlled reps", "First-aid emergency-call and scene-safety assessment", "10 km ruck only if conditioned; record RPE", "15 min situational-awareness exercise")),
        Gate(8, 3, 8, "Gate 8 — week 8", listOf("90 s non-contact movement and exit-footwork assessment", "Correctly identify safe exit options in 10/10 prompts", "40 m carry at current safe load", "3 × 90 s supervised light technical rounds", "First-aid bleeding-control knowledge check with instructor", "20 min awareness and calm breathing practice")),
        Gate(9, 3, 12, "Gate 9 — week 12", listOf("2 min non-contact movement and exit-footwork assessment", "10 km ruck only if conditioned and medically appropriate", "45 min ordinary daylight hike or walk; no isolation challenge", "Full incident documentation exercise: factual report and timeline", "3 × 90 s supervised technical sport rounds", "Final first-aid and de-escalation review"))
    )

    val rules = listOf(
        "MBBS wins. Every time. No negotiation, no guilt.",
        "Friday is the full rest day. Floor weeks reduce volume rather than add missed sessions.",
        "Daily Twelve is a mobility and foot-control routine; stop if it causes pain.",
        "Add load or volume gradually. Do not increase both in the same week.",
        "Keep two repetitions in reserve. Form breakdown ends the set.",
        "Combat-sport skills are non-contact unless supervised by a qualified coach in a suitable gym.",
        "No concrete breakfalls, partner compression drills, weapon practice or unsupervised sparring.",
        "Use a solo option when a qualified partner or coach is unavailable.",
        "Deload weeks 5 and 9; review performance at weeks 4, 8 and 12 without maximal testing.",
        "If a gate is missed, reduce the next block's load and repeat the relevant conditioning phase."
    )

    val solo = listOf(
        "Use wall-ball toss and catch or a reaction-ball drill in a clear space.",
        "Replace partner pressure drills with wall sits, carries, dead bugs and controlled step-downs.",
        "Use a longer rest interval rather than adding extra circuit rounds when fatigued.",
        "Use brisk walking or gentle stairs instead of maximal hill sprints."
    )

    val med = listOf(
        "Crush injury" to "A prolonged compression injury can cause muscle breakdown, kidney injury and dangerous electrolyte disturbance. Warning signs include severe pain, swelling, weakness and dark urine. Treat it as an emergency; do not delay medical assessment after release.",
        "Major bleeding" to "Ensure scene safety, call emergency services and apply firm direct pressure with a dressing. Use a commercial tourniquet only for life-threatening limb bleeding when trained; follow its instructions and do not loosen it once applied.",
        "Burns" to "Cool a thermal burn under cool running water for 20 minutes. Remove jewellery and loose clothing, but do not pull away material stuck to skin. Avoid ice, toothpaste and creams; seek urgent care for serious burns.",
        "Smoke and carbon monoxide" to "Move to fresh air without entering a dangerous atmosphere. Call emergency services. Headache, dizziness, nausea and confusion can indicate carbon monoxide exposure; urgent medical assessment is required.",
        "Shock" to "Suspect shock after major injury or bleeding if the person is pale, clammy, weak, confused or breathing rapidly. Call emergency services, control external bleeding, keep them warm and monitor breathing. Do not give food or drink.",
        "Spinal injury" to "Avoid unnecessary movement after suspected spinal injury. Keep the person still and supported, monitor airway and breathing, and follow emergency-dispatch instructions. Move only when there is immediate danger or airway necessity.",
        "Hypothermia" to "Move the person out of wind and wet conditions, replace wet layers when possible, insulate them and handle gently. Severe confusion, reduced consciousness or very slow breathing requires emergency care.",
        "Wounds" to "Use gloves if available, apply direct pressure to bleeding and seek assessment for deep, contaminated, gaping or hand wounds, or wounds with numbness or impaired movement. Check tetanus status with a clinician.",
        "Penetrating injury" to "Any suspected penetrating injury to the neck, chest, abdomen or a major blood vessel needs emergency medical care, even if the external wound looks small. Do not remove an embedded object; stabilise it and call for help.",
        "Head and abdominal trauma" to "Loss of consciousness, worsening headache, repeated vomiting, confusion, seizure, abdominal pain, faintness or blood in urine after trauma require urgent assessment. Do not return to training until medically cleared."
    )
}
