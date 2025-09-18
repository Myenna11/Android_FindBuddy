package com.mandy.findbuddy.ui

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.functions.FirebaseFunctions
import com.mandy.findbuddy.data.ActivityRepo
import com.mandy.findbuddy.data.chatId
import com.mandy.findbuddy.ui.nav.Routes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailScreen(actId: String, nav: NavController) {
    val uid = FirebaseAuth.getInstance().uid ?: ""
    val db  = FirebaseFirestore.getInstance()
    var act by remember { mutableStateOf<ActivityRepo.Activity?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(actId) {
        db.collection("activities").document(actId).get().addOnSuccessListener {
            act = it.toObject<ActivityRepo.Activity>()?.copy(id = it.id)
        }
    }

    Scaffold(topBar = {
        CenterAlignedTopAppBar({ Text("活动详情") })
    }) { pad ->
        act?.let { a ->
            Column(Modifier.fillMaxSize().padding(pad).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Text(a.title, style = MaterialTheme.typography.headlineSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    a.tags.forEach { tag ->
                        AssistChip(onClick={}, label={Text(tag)})
                    }
                }
                Text(a.desc, style = MaterialTheme.typography.bodyMedium)

                /* 参与人数进度条 */
                val joinedCnt = a.joined.size
                LinearProgressIndicator(
                    joinedCnt.toFloat()/a.maxPeople,
                    Modifier.fillMaxWidth().height(8.dp)
                )
                Text("$joinedCnt / ${a.maxPeople} 人已加入",
                    style = MaterialTheme.typography.labelSmall)

                Spacer(Modifier.weight(1f))

                /* 底部按钮 */
                val joined = a.joined.contains(uid)
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                    /* 聊一聊（占位） */
                    OutlinedButton(
                        onClick = {
                            val cid = chatId(uid, a.hostUid)
                            nav.navigate(Routes.chat(cid))
                        },
                        modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Chat,null); Spacer(Modifier.width(4.dp))
                        Text("聊一聊")
                    }

                    Button(
                        onClick = {
                            loading = true
                            scope.launch {
                                if (joined) quitAct(db,a,uid) else joinAct(db,a,uid)
                                loading = false
                                nav.popBackStack()   // 返回 Feed
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !loading
                    ) {
                        if (loading) CircularProgressIndicator(Modifier.size(18.dp))
                        else {
                            Icon(Icons.Default.People,null); Spacer(Modifier.width(4.dp))
                            Text(if (joined) "退出" else "加入")
                        }
                    }
                }
            }
        } ?: Box(Modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

/* --- Firestore + Cloud Function 封装 --- */

private fun joinAct(db: FirebaseFirestore, a: ActivityRepo.Activity, uid: String) {
    db.collection("activities").document(a.id)
        .update("joined", FieldValue.arrayUnion(uid))

    // 手动调用通知函数
    FirebaseFunctions.getInstance("asia-east2")
        .getHttpsCallable("notifyJoin")
        .call(mapOf(
            "toUid" to a.hostUid,
            "actId" to a.id,
            "title" to a.title,
            "fromUid" to uid
        ))
        .addOnFailureListener { e ->
            Log.e("JoinAct", "加入通知发送失败", e)
        }
}

private fun quitAct(db: FirebaseFirestore, a: ActivityRepo.Activity, uid: String) {
    db.collection("activities").document(a.id)
        .update("joined", FieldValue.arrayRemove(uid))

    if (uid != a.hostUid) {
        // 添加日志检查参数
        Log.d("QuitAct", "发送参数 - toUid: ${a.hostUid}, actId: ${a.id}, title: ${a.title}, fromUid: $uid")

        FirebaseFunctions.getInstance("asia-east2")
            .getHttpsCallable("notifyQuit")
            .call(mapOf(
                "toUid" to a.hostUid,
                "actId" to a.id,
                "title" to a.title,
                "fromUid" to uid
            ))
            .addOnSuccessListener {
                Log.d("QuitAct", "退出通知发送成功")
            }
            .addOnFailureListener { e ->
                Log.e("QuitAct", "退出通知发送失败: ${e.message}", e)
            }
    }
}