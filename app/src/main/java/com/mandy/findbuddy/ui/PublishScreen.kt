package com.mandy.findbuddy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.Timestamp
import com.mandy.findbuddy.data.ActivityRepo
import com.mandy.findbuddy.ui.nav.Routes
import java.util.*

private val tagOptions = listOf(
    "自习","午饭","晚饭","夜宵","篮球","羽毛球",
    "乒乓","健身","跑步","拼车","旅行拍照"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishScreen(nav: NavController) {
    val ctx = LocalContext.current
    var title by remember { mutableStateOf("") }
    var desc  by remember { mutableStateOf("") }
    var maxStr by remember { mutableStateOf("2") }
    var checkedTags by remember { mutableStateOf(setOf<String>()) }

    /* 时间区间：默认+2h */
    val cal = Calendar.getInstance()
    var start by remember { mutableStateOf(cal.time) }
    cal.add(Calendar.HOUR, 2)
    var end   by remember { mutableStateOf(cal.time) }

    var loading by remember { mutableStateOf(false) }

    Scaffold(topBar = { CenterAlignedTopAppBar(title={Text("发布活动")}) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {

            OutlinedTextField(title, { title = it }, label={Text("标题")},modifier = Modifier.fillMaxWidth())
            OutlinedTextField(desc,  { desc  = it }, label={Text("描述")},modifier = Modifier.fillMaxWidth())

            /* 标签选择 */
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tagOptions.forEach { tag ->
                    FilterChip(
                        selected = checkedTags.contains(tag),
                        onClick = {
                            checkedTags =
                                if (checkedTags.contains(tag)) checkedTags - tag
                                else checkedTags + tag
                        },
                        label = { Text(tag) },
                        leadingIcon = if (checkedTags.contains(tag))
                        { { Icon(Icons.Default.Check,null,Modifier.size(18.dp)) } }
                        else null
                    )
                }
            }

            /* 时间起止简易选择：点击图标弹系统 date/time picker */
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({
                    MaterialDatePicker.Builder.datePicker().build()
                        .apply { addOnPositiveButtonClickListener { start = Date(it) } }
                        .show((ctx as androidx.fragment.app.FragmentActivity).supportFragmentManager,"start")
                }) { Icon(Icons.Default.CalendarToday,null) }
                Text("开始: ${start}")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({
                    MaterialDatePicker.Builder.datePicker().build()
                        .apply { addOnPositiveButtonClickListener { end = Date(it) } }
                        .show((ctx as androidx.fragment.app.FragmentActivity).supportFragmentManager,"end")
                }) { Icon(Icons.Default.CalendarToday,null) }
                Text("结束: ${end}")
            }

            OutlinedTextField(
                value = maxStr,
                onValueChange = { maxStr = it.filter(Char::isDigit) },
                label = { Text("人数上限") },modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            Button(modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                onClick = {
                    loading = true
                    ActivityRepo.create(
                        title, desc, "general",
                        checkedTags.toList(),
                        maxStr.toIntOrNull() ?: 2,
                        Timestamp(start), Timestamp(end)
                    ) { nav.popBackStack(Routes.HOME,false) }
                }) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp))
                else Text("发布")
            }
        }
    }
}
