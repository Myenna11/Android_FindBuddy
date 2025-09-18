package com.mandy.findbuddy.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.ktx.toObject
import com.mandy.findbuddy.data.ActivityRepo
import com.mandy.findbuddy.data.ActivityRepo.Activity
import com.mandy.findbuddy.ui.nav.Routes
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    var list by remember { mutableStateOf(listOf<Activity>()) }

    // 实时监听
    DisposableEffect(Unit) {
        val reg = FirebaseFirestore.getInstance()
            .collection("activities")
            .orderBy("createdAt").limitToLast(50)
            .addSnapshotListener { snap, _ ->
                list = snap?.documents?.mapNotNull {
                    it.toObject(ActivityRepo.Activity::class.java)?.copy(id = it.id)

                } ?: emptyList()
            }
        onDispose { reg.remove() }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("活动列表") },
                actions = {
                    IconButton({ nav.navigate(Routes.MATCH) }) {
                        Icon(Icons.Default.Search, null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick={ nav.navigate(Routes.PUBLISH) }) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list, key = { it.id }) { act ->
                ActivityCard(act, onClick = { nav.navigate(Routes.detail(act.id)) })
            }

        }
    }
}
