package com.mandy.findbuddy.ui

import android.hardware.biometrics.BiometricManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.mandy.findbuddy.ui.nav.Routes
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll        // ← 新增
import androidx.compose.foundation.rememberScrollState // ← 新增
import androidx.compose.foundation.shape.RoundedCornerShape


data class UserProfile(
    val nick: String = "",
    val dept: String = "",
    val grade: String = "",
    val avatar: String = "",
    val interests: List<String> = emptyList(),
    val repScore: Long = 100,
    val bio: String ="",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeScreen(nav: NavController) {
    val uid = FirebaseAuth.getInstance().uid ?: return
    var profile by remember { mutableStateOf(UserProfile()) }

    /* 实时监听个人文档 */
    DisposableEffect(uid) {
        val reg = FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .addSnapshotListener { snap,_ ->
                profile = snap?.toObject(UserProfile::class.java) ?: UserProfile()
            }
        onDispose { reg.remove() }
    }

    Scaffold(topBar = { CenterAlignedTopAppBar({ Text("我的") }) },
        floatingActionButton = {
            FloatingActionButton({ nav.navigate(Routes.PROFILE_EDIT) }) {
                Icon(Icons.Default.Edit,null)
            }
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            /* 头像显示边框 */
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(112.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(profile.avatar),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(profile.nick.ifBlank { "未命名" },
                style = MaterialTheme.typography.titleLarge)
            Text("${profile.dept}  ${profile.grade}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            /* 个性签名 */
            if (profile.bio.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text("“${profile.bio}”",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 24.dp),
                    maxLines = 3)
            }

            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                (profile.repScore / 100f).coerceIn(0f, 1f),
                Modifier.fillMaxWidth(0.6f).height(8.dp)
            )
            Text("信誉 ${profile.repScore}",
                style = MaterialTheme.typography.labelSmall)

            Spacer(Modifier.height(24.dp))
            /* 兴趣标签 */
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                profile.interests.forEach {
                    AssistChip(
                        onClick = {},
                        label = { Text(it, style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(50),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor     = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}