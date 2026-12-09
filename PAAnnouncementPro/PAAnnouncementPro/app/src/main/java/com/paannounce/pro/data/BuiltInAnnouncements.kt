package com.paannounce.pro.data

object BuiltInAnnouncements {
    const val EVACUATION_ID = "builtin_evacuation"

    val all: List<Announcement> = listOf(
        Announcement(
            id = "builtin_fire_alarm",
            title = "Fire Alarm Activation",
            text = "May I have your attention please? We are investigating the fire alarm situation; please remain calm and standby for further announcements.",
            builtIn = true
        ),
        Announcement(
            id = "builtin_false_alarm",
            title = "False Alarm",
            text = "May I have your attention please? After investigation, we have determined the alarm is FALSE, and there's no need for concern. We apologize for any inconvenience.",
            builtIn = true
        ),
        Announcement(
            id = EVACUATION_ID,
            title = "Evacuation",
            text = "May I have your attention please? There is an emergency situation within the building. Everyone please calmly evacuate now, using the nearest staircase. Please do not use the lift.",
            builtIn = true
        ),
        Announcement(
            id = "builtin_all_clear",
            title = "Emergency Situation Over",
            text = "May I have your attention please? The situation in the building has been resolved. It has been cleared for you to re-enter and resume your normal duties.",
            builtIn = true
        ),
        Announcement(
            id = "builtin_fire_alarm_test",
            title = "Fire Alarm Testing",
            text = "May I have your attention please? We are testing the Fire Alarm System in the building. Please remain in the building, this is only a test. We apologize for any inconvenience. Thank you.",
            builtIn = true
        ),
        Announcement(
            id = "builtin_fire_drill",
            title = "Fire Drill",
            text = "May I have your attention please? We are conducting a Fire Drill. Please evacuate the building using the nearest staircase. DO NOT USE LIFTS. Thank you for your cooperation.",
            builtIn = true
        ),
        Announcement(
            id = "builtin_bt_evacuation",
            title = "BT Emergency Evacuation",
            text = "May I have your attention please? There is an emergency situation within the building. Everyone please calmly evacuate along with your belongings using the nearest staircase. Please do not use the lift.",
            builtIn = true
        )
    )
}
