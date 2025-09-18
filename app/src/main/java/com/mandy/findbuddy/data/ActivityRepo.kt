package com.mandy.findbuddy.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

object ActivityRepo {
    private val db  = FirebaseFirestore.getInstance()
    private val col get() = db.collection("activities")
    private val http = OkHttpClient()

    private const val EMBED_URL =
        "https://embedactivity-ngxheur6qq-df.a.run.app"
    private val JSON = "application/json".toMediaType()

    /* 数据模型 */
    data class Activity(
        val id: String = "",
        val hostUid: String = "",
        val type: String = "",
        val title: String = "",
        val desc: String = "",
        val tags: List<String> = emptyList(),          // ← 新增
        val maxPeople: Int = 0,
        val joined: List<String> = emptyList(),
        val timeStart: Timestamp? = null,              // ← 新增
        val timeEnd: Timestamp? = null,                // ← 新增
        val createdAt: Timestamp? = null
    )

    /* 发布活动 */
    fun create(
        title: String, desc: String, type: String,
        tags: List<String>, max: Int,
        start: Timestamp, end: Timestamp,
        onDone: () -> Unit = {}
    ) = col.add(
        mapOf(
            "hostUid"   to FirebaseAuth.getInstance().uid,
            "title"     to title,
            "desc"      to desc,
            "type"      to type,
            "tags"      to tags,
            "maxPeople" to max,
            "joined"    to listOf<String>(),
            "timeStart" to start,
            "timeEnd"   to end,
            "createdAt" to FieldValue.serverTimestamp()
        )
    ).addOnSuccessListener { ref ->
        onDone()                                     // ★ 立即回主线程返回 UI

        /* 向量后台生成，无需通知 UI */
        val body = JSONObject().put("id", ref.id)
            .toString().toRequestBody(JSON)
        http.newCall(
            Request.Builder().url(EMBED_URL).post(body).build()
        ).enqueue(object : Callback {
            override fun onResponse(c: Call, r: Response) {}
            override fun onFailure(c: Call, e: IOException) {}
        })
    }


    fun recentQuery() = col.orderBy("createdAt").limitToLast(50)
}
