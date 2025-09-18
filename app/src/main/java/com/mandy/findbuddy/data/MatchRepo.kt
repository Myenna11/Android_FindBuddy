package com.mandy.findbuddy.data

import com.google.firebase.functions.FirebaseFunctions

object MatchRepo {
    private val fn = FirebaseFunctions.getInstance("asia-east2")

    /* 把 Any? 转成 List<String>，兼容 ArrayList / HashMap / null */
    private fun anyToStringList(raw: Any?): List<String> = when (raw) {
        is List<*> -> raw.map { it.toString() }
        is Map<*,*> -> raw.values.map { it.toString() }
        else -> emptyList()
    }

    fun getMatches(
        interests: List<String>,
        desc: String,
        onResult: (List<ActivityRepo.Activity>) -> Unit
    ) {
        fn.getHttpsCallable("matchActivities")
            .call(mapOf("interests" to interests, "actDesc" to desc))
            .addOnSuccessListener { snap ->
                val list = (snap.data as List<*>).mapNotNull { any ->
                    val m = any as? Map<*, *> ?: return@mapNotNull null

                    ActivityRepo.Activity(
                        id        = m["id"] as String,
                        hostUid   = m["hostUid"] as String,
                        type      = m["type"] as String,
                        title     = m["title"] as String,
                        desc      = m["desc"] as String,
                        tags      = anyToStringList(m["tags"]),        // ★ 兼容 HashMap
                        maxPeople = (m["maxPeople"] as Long).toInt(),
                        joined    = anyToStringList(m["joined"])       // ★ 已兼容
                    )
                }
                onResult(list)
            }
            .addOnFailureListener { /* TODO: Toast 或 Log */ }
    }
}
