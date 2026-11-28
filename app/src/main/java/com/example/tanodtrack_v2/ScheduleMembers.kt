package com.example.tanodtrack_v2

/** Everyone a schedule is for, as (uid, name). Old single-tanod schedules give one entry. */
fun scheduleMembers(s: Schedule): List<Pair<String, String>> {
    if (s.memberUids.isEmpty()) return listOf(s.tanodUid to s.tanodName)
    return s.memberUids.mapIndexed { i, uid ->
        uid to (s.memberNames.getOrNull(i) ?: s.tanodName)
    }
}

fun headName(s: Schedule): String {
    val i = s.memberUids.indexOf(s.headUid)
    return s.memberNames.getOrNull(i) ?: s.tanodName
}