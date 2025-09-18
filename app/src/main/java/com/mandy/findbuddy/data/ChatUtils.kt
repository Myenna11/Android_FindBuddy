package com.mandy.findbuddy.data
fun chatId(uidA: String, uidB: String) =
    if (uidA < uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"
