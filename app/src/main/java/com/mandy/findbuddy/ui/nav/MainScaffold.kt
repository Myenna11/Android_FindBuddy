package com.mandy.findbuddy.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.*
import androidx.navigation.compose.*
import com.mandy.findbuddy.ui.ActivityDetailScreen
import com.mandy.findbuddy.ui.ChatScreen
import com.mandy.findbuddy.ui.HomeScreen
import com.mandy.findbuddy.ui.ManageScreen
import com.mandy.findbuddy.ui.MatchScreen
import com.mandy.findbuddy.ui.MeScreen
import com.mandy.findbuddy.ui.MessagesScreen
import com.mandy.findbuddy.ui.ProfileEditScreen
import com.mandy.findbuddy.ui.PublishScreen

private val bottomItems = listOf(
    Routes.HOME   to Icons.Default.Home,
    Routes.MANAGE to Icons.Default.ListAlt,   // ⬅ 替换原 PUBLISH
    Routes.MESSAGES to Icons.Default.Chat,
    Routes.ME     to Icons.Default.Person,
)

@Composable
fun MainScaffold() {
    val nav = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val back by nav.currentBackStackEntryAsState()
                val current = back?.destination?.route
                bottomItems.forEach { (route, icon) ->
                    NavigationBarItem(
                        selected = current == route,
                        onClick  = {
                            /* 避免多重堆栈：跳转前 pop 到 MAIN */
                            nav.navigate(route) {
                                popUpTo(Routes.MAIN) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(icon, null) },
                        label = { Text(route.substring(0,1).uppercase() + route.substring(1)) }
                    )
                }
            }
        }
    ) { pad ->
        // MainScaffold.kt 里的 NavHost（与 HOME / MANAGE 同级）
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(pad)
        ) {
            composable(Routes.HOME)    { HomeScreen(nav) }
            composable(Routes.MANAGE)  { ManageScreen(nav) }
            composable(Routes.MESSAGES){ MessagesScreen(nav) }
            composable(Routes.ME)      { MeScreen(nav) }
            composable(Routes.MATCH)   { MatchScreen(nav) }
            composable(Routes.PROFILE_EDIT){ ProfileEditScreen(nav)}
            composable(Routes.PUBLISH){ PublishScreen(nav)}
            composable(Routes.DETAIL,
                arguments = listOf(navArgument("actId"){type=NavType.StringType})
            ){ back ->
                ActivityDetailScreen(
                    actId = back.arguments!!.getString("actId")!!,
                    nav = nav
                )
            }

            /* ★ 把 chat/{chatId} 放这里 */
            composable(Routes.CHAT,
                arguments = listOf(navArgument("chatId"){type=NavType.StringType})
            ){ back ->
                ChatScreen(
                    nav = nav,
                    chatId = back.arguments!!.getString("chatId")!!
                )
            }
        }

    }
}
