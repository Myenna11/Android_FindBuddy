package com.mandy.findbuddy.ui

import com.google.firebase.functions.FirebaseFunctions

fun sendJoinNotice(hostUid: String, title: String) {
    FirebaseFunctions.getInstance("asia-east2")
        .getHttpsCallable("notifyJoin")
        .call(mapOf("toUid" to hostUid, "title" to title))
}
