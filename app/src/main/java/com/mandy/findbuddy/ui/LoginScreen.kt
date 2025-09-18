package com.mandy.findbuddy.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mandy.findbuddy.viewmodel.AuthViewModel
import com.mandy.findbuddy.ui.nav.Routes
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(nav: NavController, vm: AuthViewModel = viewModel()) {
    val state by vm.ui.collectAsState()
    val ctx = LocalContext.current
    var loading by remember { mutableStateOf(false) }

    Scaffold(topBar = {
        CenterAlignedTopAppBar({ Text("FindBuddy 登录") })
    }) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(state.email, vm::onEmail, label={Text("Email")}, singleLine=true,modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(state.pwd, vm::onPwd, label={Text("Password")},
                singleLine=true, visualTransformation = PasswordVisualTransformation(),modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    loading = true
                    vm.login(
                        onOk = {
                            nav.navigate(Routes.MAIN) {      // ← 改成 MAIN
                                popUpTo(0)               // 清空返回栈，避免回到登录
                            }
                        },
                        onErr = { msg -> loading=false; Toast.makeText(ctx,msg,Toast.LENGTH_SHORT).show() }
                    )
                },
                enabled = !loading, modifier = Modifier.fillMaxWidth()
            ) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp))
                else Text("登录 / 注册")
            }
        }
    }
}
