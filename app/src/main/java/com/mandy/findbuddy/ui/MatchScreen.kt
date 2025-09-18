package com.mandy.findbuddy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mandy.findbuddy.data.MatchRepo
import com.mandy.findbuddy.data.ActivityRepo
import androidx.compose.runtime.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchScreen(nav: NavController) {
    var list by remember { mutableStateOf(listOf<ActivityRepo.Activity>()) }
    var query by remember { mutableStateOf("") }

    Scaffold(topBar = {
        CenterAlignedTopAppBar({ Text("智能匹配") })
    }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(12.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("说说你想找什么搭子…(英/中皆可)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val words = query.split(Regex("\\s+")).filter { it.isNotBlank() }
                    MatchRepo.getMatches(words, query) { list = it }
                },
                modifier = Modifier.align(Alignment.End)
            ) { Text("匹配一下") }
            Spacer(Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { ActivityCard(it) }
            }
        }
    }
}



