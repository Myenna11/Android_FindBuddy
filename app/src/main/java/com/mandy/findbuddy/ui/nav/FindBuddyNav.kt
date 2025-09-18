package com.mandy.findbuddy.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.mandy.findbuddy.ui.*
import com.mandy.findbuddy.ui.nav.MainScaffold

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val PUBLISH = "publish"
    const val MATCH = "match"
    const val MAIN     = "main"      // ← 新增一级
    const val MESSAGES = "messages"
    const val ME       = "me"
    const val PROFILE_EDIT = "profile_edit"
    const val DETAIL = "detail/{actId}"
    fun detail(actId: String) = "detail/$actId"
    const val MANAGE  = "manage"        // ⬅ 新增一级
    const val JOINED   = "joined"       // 新增二级（列表内部用）
    const val CHAT = "chat/{chatId}"
    fun chat(chatId: String) = "chat/$chatId"

}

@Composable
fun FindBuddyNav() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) { LoginScreen(nav) }

        /* 登录成功 → nav.navigate(Routes.MAIN) { popUpTo(0) } */
        composable(Routes.MAIN) {
            /* 整套 BottomBar Scaffold */
            MainScaffold()
        }

        composable(Routes.CHAT,
            arguments = listOf(navArgument("chatId"){type= NavType.StringType})) {
            ChatScreen(nav = nav, chatId = it.arguments!!.getString("chatId")!!)
        }

    }
}
