package com.mandy.findbuddy.ui

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.functions.FirebaseFunctions
import com.mandy.findbuddy.data.ActivityRepo
import com.mandy.findbuddy.ui.nav.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageScreen(rootNav: NavController) {
    val uid = FirebaseAuth.getInstance().uid ?: return
    var tab by remember { mutableStateOf(0) }

    Scaffold(topBar = {
        CenterAlignedTopAppBar({ Text("我的活动") })
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {

            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab==0, onClick={tab=0}, text={Text("我发布")})
                Tab(selected = tab==1, onClick={tab=1}, text={Text("我加入")})
            }

            when(tab) {
                0 -> MyPostsList(rootNav, uid)
                1 -> JoinedList(rootNav, uid)
            }
        }
    }
}

/* ------------------- 我发布 ------------------- */
@Composable
private fun MyPostsList(nav: NavController, uid: String) {
    var list by remember { mutableStateOf(listOf<ActivityRepo.Activity>()) }
    DisposableEffect(uid) {
        val reg = FirebaseFirestore.getInstance().collection("activities")
            .whereEqualTo("hostUid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap,_ ->
                list = snap?.documents?.mapNotNull {
                    it.toObject(ActivityRepo.Activity::class.java)?.copy(id=it.id)
                } ?: emptyList()
            }
        onDispose { reg.remove() }
    }

    LazyColumn(Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(list, key={it.id}) { act ->
            ActivityCard(act,
                onClick = { nav.navigate(Routes.detail(act.id)) },
                /* 右侧删除按钮 */
                trailing = {
                    IconButton(onClick = {
                        FirebaseFirestore.getInstance()
                            .collection("activities").document(act.id).delete()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "删除")
                    }
                }
            )
        }
    }
}

/* ------------------- 我加入 ------------------- */
@Composable
private fun JoinedList(nav: NavController, uid: String) {
    val db = FirebaseFirestore.getInstance()
    var list by remember { mutableStateOf(listOf<ActivityRepo.Activity>()) }

    DisposableEffect(uid) {
        val reg = db.collection("activities")
            .whereArrayContains("joined", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap,_ ->
                list = snap?.documents?.mapNotNull {
                    it.toObject(ActivityRepo.Activity::class.java)?.copy(id=it.id)
                } ?: emptyList()
            }


        onDispose { reg.remove() }
    }

    LazyColumn(Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(list, key={it.id}) { act ->
            ActivityCard(act,
                onClick = { nav.navigate(Routes.detail(act.id)) },
                /* 右侧退出按钮 */
                trailing = {
                    TextButton(onClick = { quitActivity(db, act, uid) }) {
                        Text("退出")
                    }
                }
            )
        }
    }
}

private fun quitActivity(
    db: FirebaseFirestore,
    act: ActivityRepo.Activity,
    uid: String
) {
    // 更新 Firestore
    db.collection("activities").document(act.id)
        .update("joined", FieldValue.arrayRemove(uid))

    // 发送通知（如果不是主办人）
    if (uid != act.hostUid) {
        FirebaseFunctions.getInstance("asia-east2")
            .getHttpsCallable("notifyQuit")
            .call(
                mapOf(
                    "toUid" to act.hostUid,
                    "actId" to act.id,
                    "title" to act.title,
                    "fromUid" to uid
                )
            )
            .addOnFailureListener { e ->
                Log.e("QuitAct", "退出通知发送失败", e)
            }
    }
}

