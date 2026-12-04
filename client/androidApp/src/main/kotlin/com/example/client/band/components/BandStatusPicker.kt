package com.example.client.band.components

import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.client.LocalText
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun BandStatusPicker(
    status:String,
    onStatusChange:(String)->Unit
) {
    var expanded by remember {mutableStateOf(false)}

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("status")))
        Box {
            Box(
                modifier=Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
                    .clickable(interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,onClick={expanded=true})
                    .padding(12.dp)
            ) {
                Text(text=stringResource(LocalText().getStringResource(status)))
            }
            DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
                listOf("active","disbanded","on_hold","unknown").forEach {value->
                    DropdownMenuItem(
                        text={Text(stringResource(LocalText().getStringResource(value)))},
                        onClick={
                            onStatusChange(value)
                            expanded=false
                        }
                    )
                }
            }
        }
    }
}
