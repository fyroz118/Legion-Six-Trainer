package ai.venice.legionsix.data

data class Gate(val n: Int, val block: Int, val week: Int, val title: String, val items: List<String>)

data class Target(val n: Int, val name: String, val tier: String, val note: String)

object Content {

    val gates = listOf(
        Gate(1, 1, 4, "Gate 1 — week 4", listOf(
            "800 m under 5:30", "10 stand-ups in 70 s", "40 m carry at 15 kg without dropping",
            "3 sitting-to-standing breakfalls on mats", "15/20 balls deflected", "2 × 30 s doorway brace")),
        Gate(2, 1, 8, "Gate 2 — week 8", listOf(
            "800 m under 5:00", "10 stand-ups in 60 s", "40 m carry at 20 kg",
            "5 standing breakfalls on grass", "17/20 balls", "40 s partner crush", "5 min static hide")),
        Gate(3, 1, 12, "Gate 3 — week 12", listOf(
            "5 km ruck at 8 kg under 45 min", "10 stand-ups in 55 s", "40 m carry at 25 kg",
            "3 standing breakfalls on concrete", "18/20 balls", "60 s partner crush with drift",
            "10 min static hide", "2 min de-escalation roleplay")),
        Gate(4, 2, 4, "Gate 4 — week 4", listOf(
            "800 m under 4:50", "10 stand-ups in 55 s", "40 m carry at 27 kg",
            "5 standing breakfalls on concrete", "18/20 balls", "60 s crush with drift",
            "5 min hide", "20 call-out strikes, 16 correctly placed")),
        Gate(5, 2, 8, "Gate 5 — week 8", listOf(
            "5 km ruck at 10 kg under 50 min", "10 stand-ups in 50 s", "40 m carry at 30 kg",
            "3 min continuous knife drill, guard on every rep", "2 rounds sparring", "90 s crush",
            "10 min hide", "Tourniquet in under 60 s", "2 min de-escalation")),
        Gate(6, 2, 12, "Gate 6 — week 12", listOf(
            "10 km night ruck at 8 kg under 95 min", "10 stand-ups in 45 s", "40 m carry at 33 kg",
            "3 min knife v knife", "3 rounds mixed sparring", "2 min crush", "15 min hide",
            "Doorway scenario pass/fail", "24/20 balls")),
        Gate(7, 3, 4, "Gate 7 — week 4", listOf(
            "45 s unscripted knife defence, moving throughout", "Parry-and-step 8/10",
            "Two-on-one strip under 5 s, three times", "Self-tourniquet under 45 s",
            "10 km night ruck at 10 kg under 95 min", "15 min hide")),
        Gate(8, 3, 8, "Gate 8 — week 8", listOf(
            "60 s against two, one armed", "Cover-and-close / cover-and-retreat called correctly 10/10",
            "40 m carry at 33 kg", "3 rounds sparring", "90 s crush", "3 min knife v knife",
            "Wound packing under 90 s", "20 min hide")),
        Gate(9, 3, 12, "Gate 9 — week 12", listOf(
            "60 s against three, unscripted", "90 s knife defence, night",
            "10 km night ruck at 12 kg under 100 min", "45 min hide, dark, unfamiliar",
            "Full paperwork drill — report, certificate, photographs", "3 rounds mixed sparring"))
    )

    val targets = listOf(
        Target(1, "Eyes", "FUNCTION", "Best target on the body. Fingertip, thumb, knuckle, palm heel, baton tip, knife point. Instant, total. Your opener at touching range."),
        Target(2, "Nose", "STRUCTURE", "Palm heel, hammer fist, elbow, headbutt. Breaks, bleeds, tears the eyes."),
        Target(2, "Brow ridge", "STRUCTURE", "Splits skin, cuts the eye. Blood, not knockout."),
        Target(3, "Jaw point", "FUNCTION", "Uppercut, palm heel from below, knee in the clinch. Rotational force. Best close-range unarmed strike."),
        Target(4, "Throat / larynx", "FUNCTION", "Spearhand, palm heel, knuckle, baton tip, knife. Laryngeal spasm, airway panic."),
        Target(5, "Jaw angle", "FUNCTION", "Carotid sinus, 2 cm below and behind the jaw corner. Vagal reflex. Elegant baton-butt target."),
        Target(5, "Temple", "FUNCTION", "Thin bone over the middle meningeal artery. The lucid interval kills."),
        Target(6, "Erb's point", "FUNCTION", "2–3 cm above the clavicle, posterior triangle. Arm goes dead for 10–30 s. Nobody trains it."),
        Target(6, "Clavicle", "STRUCTURE", "Baton, knee, ground. Broken clavicle means the arm doesn't work."),
        Target(7, "Solar plexus", "FUNCTION", "Below the xiphoid. Teep, knee, straight, baton thrust. Wind goes, hands drop."),
        Target(8, "Liver", "FUNCTION", "Right, 9th–11th ribs. The best body target there is. Delayed drop, 3–5 s."),
        Target(9, "Spleen", "FUNCTION", "Same but left, more lateral and posterior. Ruptures easier. Kehr's sign — left shoulder-tip pain."),
        Target(10, "Groin", "FUNCTION", "Teep, knee, baton, knife. Less reliable on a big man in a rage."),
        Target(11, "Knee", "FUNCTION", "Teep front, side kick lateral, stomp, baton swing. Stops pursuit, and pursuit is what kills you."),
        Target(12, "Common peroneal", "FUNCTION", "2–3 cm below the joint line, behind the fibular head. Foot drop, he goes over."),
        Target(13, "Shin", "PAIN", "Teep, check, baton. Excruciating for a minute, then walked off."),
        Target(14, "Biceps", "PAIN", "Dead arm. What's presented when his hands are up."),
        Target(15, "Forearm / wrist", "STRUCTURE", "The defanging target. Wrecks the hand holding the thing you fear."),
        Target(16, "Fingers", "STRUCTURE", "Bend back, jam, bite, baton, knife. This is how you break a grip."),
        Target(17, "Instep", "PAIN", "Stomp. Good once he's down."),
        Target(18, "Occiput", "FUNCTION", "Base of the skull. Baton, elbow, forearm, the ground. Where the head hits when you throw someone."),
        Target(19, "Cervical spine", "FUNCTION", "Rear of the neck. Baton, forearm, choke, knife."),
        Target(20, "Ribs", "STRUCTURE", "Baton, knee, elbow. Fracture, flail, pneumothorax if lucky."),
        Target(21, "Kidney / flank", "FUNCTION", "Posterior, 12th rib to iliac crest. Deep ache that doesn't resolve. Opens when you get behind him."),
        Target(22, "Elbow", "STRUCTURE", "Hyperextension from outside, armbar, baton. One direction of travel, and it's the wrong one."),
        Target(23, "Vastus lateralis", "PAIN", "Outside thigh. Charley horse, leg stops taking weight.")
    )

    val rules = listOf(
        "MBBS wins. Every time. No negotiation, no guilt.",
        "Floor week is a real week. Two strength sessions and twelve minutes of feet. That's a pass.",
        "Never miss the daily twelve. Shoes on concrete, every day, floor weeks included.",
        "One new item per fortnight, maximum. Written in the log.",
        "Stop at the last hard rep, not the last possible rep. Two in reserve. Form break ends the set.",
        "Two arts only. Muay Thai basics and wrestling/clinch. Lathi is ten minutes stapled to Tuesday and Saturday.",
        "Lathi, not baton. Bamboo, five to six feet.",
        "Partner or solo, never neither. The solo variant is a complete plan.",
        "Deload is weeks 5 and 9. Tests are weeks 4, 8, 12. Never test on a deload.",
        "Fail a gate, repeat those four weeks. One repeat per gate, then move on."
    )

    val solo = listOf(
        "Projectiles become wall-ball throws against a wall and a rebound catch-step.",
        "Crush becomes the doorway brace only.",
        "Pressure circuit gets an extra round.",
        "Intervals run on stairs instead of hills."
    )

    val med = listOf(
        "Crush syndrome" to "A limb crushed for more than an hour can kill you hours after you're out — muscle breakdown floods the blood, the kidneys shut down. Signs: dark brown or cola-coloured urine, swelling, pain out of proportion, weakness. Action: fluids by mouth if conscious and not vomiting, get to hospital even if they feel fine, and say the words \"crush injury, over an hour\" at triage.",
        "Tourniquet" to "Limb bleed you can't stop with pressure: 5–7 cm above the wound, not on a joint, tighten until the bleeding stops, write the time on the patient's forehead. Don't loosen it. Under 60 s. Do it on your own thigh first.",
        "Burns" to "Twenty minutes of cool running water. Not ice, not toothpaste, not a dry dressing. Then cling film, loose.",
        "Smoke and CO" to "Get low, get out, get to air. CO poisoning looks like a headache and confusion before it looks like anything. A casualty who's drowsy but awake still needs oxygen.",
        "Hypovolaemia" to "Pale, clammy, fast thready pulse, thirsty, confused. Lie flat, legs up, no food, hospital.",
        "Spine" to "Don't move them if the spine is a question, unless the fire is closer than the ambulance. Drag by the collar or armpits, down stairs feet first.",
        "Hypothermia" to "Wet plus wind plus stationary equals cold, fast. Shell off when moving, on when stopped.",
        "Wounds" to "You will be cut on the hands and forearms. Pressure, elevation, get it looked at. Hand wounds and tendon injuries get missed and cost you function for life.",
        "Walk-away rule" to "If a blade was involved, hospital even if it looks trivial. Then police. Then a medical certificate the same day, with photographs.",
        "Aftermath tells" to "Temple or occiput with any loss of consciousness — assume epidural until excluded. Liver or spleen pain — ultrasound; spleen ruptures late. Blood in urine — renal imaging. Voice change after a neck shot — airway, ENT. Foot won't dorsiflex — peroneal."
    )
}
