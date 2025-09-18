package com.mandy.findbuddy.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.mandy.findbuddy.ui.nav.Routes
import java.text.SimpleDateFormat
import java.util.*

private val fmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

data class SystemNotif(
    val id: String = "",
    val type: String = "",
    val actId: String = "",
    val title: String = "",
    val fromUid: String = "",
    val sentAt: com.google.firebase.Timestamp? = null,
    val read: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(nav: NavController) {
    var tab by remember { mutableStateOf(0) }

    Scaffold(topBar = {
        CenterAlignedTopAppBar({ Text("消息") })
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected=tab==0,onClick={tab=0},text={Text("系统通知")})
                Tab(selected=tab==1,onClick={tab=1},text={Text("聊天")})
            }
            when(tab){
                0 -> SystemList(nav)
                1 -> ChatsList(nav)
            }
        }
    }
}

@Composable
private fun SystemList(nav: NavController) {
    val uid = FirebaseAuth.getInstance().uid ?: return
    var list by remember { mutableStateOf(listOf<SystemNotif>()) }
    val db = FirebaseFirestore.getInstance()

    DisposableEffect(uid){
        val reg = db.collection("system_notifications")
            .document(uid).collection("list")
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap,_ ->
                list = snap?.documents?.map {
                    it.toObject(SystemNotif::class.java)!!.copy(id = it.id)
                } ?: emptyList()
            }
        onDispose { reg.remove() }
    }

    LazyColumn(Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(list,key={it.id}) { n ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable {
                    /* 标记已读 */
                    db.collection("system_notifications").document(uid)
                        .collection("list").document(n.id).update("read",true)
                    /* 跳转活动详情 */
                    nav.navigate(Routes.detail(n.actId))
                }
            ) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Icon(
                        when(n.type){
                            "join" -> Icons.Default.PersonAdd
                            "quit" -> Icons.Default.PersonRemove
                            else   -> Icons.Default.Event
                        },
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${if(n.type=="join")"有人加入" else "有人退出"}: ${n.title}",
                            style = MaterialTheme.typography.bodyMedium)
                        Text(fmt.format(n.sentAt?.toDate()?:Date()),
                            style = MaterialTheme.typography.labelSmall)
                    }
                    if(!n.read) Badge()
                }
            }
        }
    }
}
@Composable
private fun ChatsList(nav: NavController){
    val uid = FirebaseAuth.getInstance().uid ?: return
    val db = FirebaseFirestore.getInstance()
    var list by remember { mutableStateOf(listOf<Map<String,Any>>()) }

    DisposableEffect(uid){
        val reg = db.collection("chats")
            .whereArrayContains("uids", uid)
            .orderBy("lastTs", Query.Direction.DESCENDING)
            .addSnapshotListener { snap,_ ->
                list = snap?.documents?.map { it.data!! + ("id" to it.id) } ?: emptyList()
            }
        onDispose { reg.remove() }
    }
    LazyColumn(Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(list,key={it["id"] as String}){ m ->
            Card(Modifier.fillMaxWidth().clickable{
                nav.navigate(Routes.chat(m["id"] as String))
            }){
                Column(Modifier.padding(12.dp)){
                    Text(m["lastMsg"] as String,
                        style=MaterialTheme.typography.bodyMedium)
                    Text(sdf.format((m["lastTs"] as com.google.firebase.Timestamp).toDate()),
                        style=MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}