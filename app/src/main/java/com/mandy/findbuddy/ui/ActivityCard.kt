package com.mandy.findbuddy.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mandy.findbuddy.data.ActivityRepo
import java.text.SimpleDateFormat
import java.util.*

private val fmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

@Composable
fun ActivityCard(
    act: ActivityRepo.Activity,
    onClick: () -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { onClick() }
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    act.title,
                    style = MaterialTheme.typography.titleMedium
                )
                trailing()
            }
            Spacer(Modifier.height(4.dp))
            Text(
                act.desc,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(6.dp))

            /* 标签 Chip Row */
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                act.tags.take(3).forEach {
                    AssistChip(
                        onClick = { },
                        label = { Text(it, style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(50),
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor     = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                val timeStr = if (act.timeStart != null && act.timeEnd != null) {
                    "${fmt.format(act.timeStart.toDate())} - ${fmt.format(act.timeEnd.toDate())}"
                } else "时间待定"
                Text(timeStr, style = MaterialTheme.typography.labelSmall)
                Text("${act.joined.size}/${act.maxPeople}",
                    style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}