package com.dobby.control

/**
 * Alertes du Dobby, d'après DoFun (engine/b.java g(i) + textes anglais d'origine).
 * Le paquet d'état (module 0x48) contient un champ de 32 bits aux octets 25..28
 * (poids faible en premier) : le bit i levé = alerte i active.
 * « (atterrissage) » = alerte qui fait se poser le drone selon DoFun.
 */
object Warnings {
    private val TEXT = mapOf(
        1 to "Compass abnormal (landing)",
        2 to "Low battery (landing)",
        3 to "Critically low battery (landing)",
        4 to "GPS failure",
        5 to "No-fly zone: takeoff not allowed",
        6 to "Optical flow fault (positioning camera)",
        7 to "Ultrasonic failure",
        8 to "Barometer failure",
        9 to "Motor controller (ESC) failure",
        10 to "IMU abnormal",
        11 to "Battery failure",
        12 to "Compass failure (landing)",
        13 to "Internal storage failure",
        15 to "Ultrasonic abnormal",
        16 to "Ultrasonic abnormal",
        17 to "IMU failure",
        18 to "IMU sensor abnormal",
        19 to "Weak GPS signal (landing)",
        22 to "Drone overheating",
        23 to "Magnetic interference (landing)",
        24 to "Compass abnormal or magnetic interference (landing)",
        25 to "Barometer abnormal"
    )

    fun describe(w: Long): List<String> =
        (0 until 32).filter { ((w ushr it) and 1L) == 1L }.map { TEXT[it] ?: "alert #$it" }

    // 1 and 2 come from DoFun's code; 3 and 5 are inferred from logs
    // (in flight -> 3 or 5 -> on ground at each landing).
    fun flyName(s: Int): String = when (s) {
        1 -> "on ground"
        2 -> "in flight"
        3 -> "landing (3)"
        5 -> "landing (5)"
        else -> "state $s"
    }
}
