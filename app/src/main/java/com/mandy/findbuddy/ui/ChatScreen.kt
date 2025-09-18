package com.mandy.findbuddy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.mandy.findbuddy.data.chatId
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())

data class ChatMsg(
    val id:String="", val fromUid:String="", val text:String="",
    val sentAt: com.google.firebase.Timestamp?=null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(nav: NavController, chatId: String) {
    val uid = FirebaseAuth.getInstance().uid ?: return
    val db  = FirebaseFirestore.getInstance()
    var list by remember { mutableStateOf(listOf<ChatMsg>()) }
    var input by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    /* 实时监听消息 */
    DisposableEffect(chatId) {
        val reg = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("sentAt")
            .addSnapshotListener { snap,_ ->
                list = snap?.documents?.map {
                    it.toObject(ChatMsg::class.java)!!.copy(id=it.id)
                } ?: emptyList()
                scope.launch{ listState.animateScrollToItem(list.size) }
            }
        onDispose { reg.remove() }
    }

    Scaffold(topBar={
        CenterAlignedTopAppBar({ Text("聊天") })
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            LazyColumn(
                state=listState,
                modifier=Modifier.weight(1f).fillMaxWidth(),
                contentPadding= PaddingValues(8.dp)
            ) {
                items(list,key={it.id}) { m ->
                    val isMe = m.fromUid==uid
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            if(isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if(isMe)
                                MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                Text(m.text)
                                Text(
                                    sdf.format(m.sentAt?.toDate()?:Date()),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
            Row(Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value=input, onValueChange={input=it},
                    Modifier.weight(1f),
                    placeholder={Text("输入消息…")}
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick={
                    if(input.isBlank()) return@Button
                    val now = com.google.firebase.Timestamp.now()
                    db.collection("chats").document(chatId)
                        .collection("messages").add(
                            mapOf("fromUid" to uid,
                                "text" to input,
                                "sentAt" to now)
                        )
                    /* 更新 lastMsg */
                    db.collection("chats").document(chatId).set(
                        mapOf(
                            "uids" to chatId.split("_"),
                            "lastMsg" to input,
                            "lastTs" to now
                        ),
                        com.google.firebase.firestore.SetOptions.merge()
                    )
                    input=""
                }){ Text("发送") }
            }
        }
    }
}
