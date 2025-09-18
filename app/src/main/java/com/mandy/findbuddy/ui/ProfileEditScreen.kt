package com.mandy.findbuddy.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.mandy.findbuddy.data.tagOptions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(nav: NavController) {
    val uid = FirebaseAuth.getInstance().uid ?: run {
        println("User not logged in")
        return
    }
    val db = FirebaseFirestore.getInstance()
    val store = FirebaseStorage.getInstance()
    val scope = rememberCoroutineScope()

    var profile by remember { mutableStateOf(UserProfile()) }
    var avatarUri by remember { mutableStateOf<Uri?>(null) }
    var loading by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    /* 拉当前资料 */
    LaunchedEffect(uid) {
        try {
            val snap = db.collection("users").document(uid).get().await()
            profile = snap.toObject(UserProfile::class.java) ?: UserProfile()
        } catch (e: Exception) {
            println("Failed to load profile: ${e.message}")
            snackbarHostState.showSnackbar("加载资料失败: ${e.message}")
        }
    }

    /* 选择图片 Launcher */
    val pickImg = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        println("Selected URI: $uri")
        avatarUri = uri
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar({ Text("编辑资料") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            /* Avatar */
            Image(
                painter = rememberAsyncImagePainter(
                    model = avatarUri ?: profile.avatar,
                    onError = { println("Image load failed: ${it.result.throwable}") }
                ),
                contentDescription = null,
                modifier = Modifier.size(96.dp).clip(MaterialTheme.shapes.large)
            )
            TextButton({
                pickImg.launch(
                    PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        .build()
                )
            }) { Text("更换头像") }

            Spacer(Modifier.height(8.dp))

            /* Text Fields */
            OutlinedTextField(
                value = profile.nick,
                onValueChange = { profile = profile.copy(nick = it) },
                label = { Text("昵称") },
                singleLine = true
            )
            OutlinedTextField(
                value = profile.dept,
                onValueChange = { profile = profile.copy(dept = it) },
                label = { Text("院系") },
                singleLine = true
            )
            OutlinedTextField(
                value = profile.grade,
                onValueChange = { profile = profile.copy(grade = it) },
                label = { Text("年级") },
                singleLine = true
            )
            OutlinedTextField(
                value = profile.bio,
                onValueChange = { profile = profile.copy(bio = it.take(50)) },
                label = { Text("个性签名 (≤50字)") }
            )

            Spacer(Modifier.height(12.dp))

            /* Interests Chip */
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tagOptions.forEach { tag ->
                    val selected = profile.interests.contains(tag)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            profile = if (selected)
                                profile.copy(interests = profile.interests - tag)
                            else
                                profile.copy(interests = profile.interests + tag)
                        },
                        label = { Text(tag) },
                        leadingIcon = if (selected)
                        { { Icon(Icons.Default.Check, null, Modifier.size(18.dp)) } }
                        else null
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    loading = true
                    scope.launch {
                        try {
                            println("Starting upload for UID: $uid, avatarUri: $avatarUri")
                            var avatarUrl = profile.avatar
                            if (avatarUri != null) {
                                val ref = store.reference.child("avatars/$uid.jpg")
                                println("Uploading to: gs://findbuddy-d4ec4.firebasestorage.app/avatars/$uid.jpg")
                                ref.putFile(avatarUri!!).await()
                                avatarUrl = ref.downloadUrl.await().toString()
                                println("Upload successful, download URL: $avatarUrl")
                            } else {
                                println("No new avatar selected, keeping existing: $avatarUrl")
                            }
                            db.collection("users").document(uid)
                                .set(profile.copy(avatar = avatarUrl), SetOptions.merge())
                                .await()
                            println("Firestore updated successfully")
                            nav.popBackStack()
                            loading = false
                        } catch (e: Exception) {
                            println("Error: ${e.message}")
                            snackbarHostState.showSnackbar("操作失败: ${e.message}")
                            loading = false
                        }
                    }
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(18.dp))
                else Text("保存")
            }
        }
    }
}