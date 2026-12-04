package com.example.client.album.components

import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.LocalText
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun AlbumImportancePicker(
    albumType:String?,
    importance:Int,
    onImportanceChange:(Int)->Unit
) {
    val maxImportance=if(albumType=="studio") 5 else 3
    val enabled=albumType=="studio"||albumType=="ep"
    var expanded by remember {mutableStateOf(false)}

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("album_importance")))
        Box {
            Box(
                modifier=Modifier
                    .fillMaxWidth()
                    .alpha(if(enabled) 1f else 0.4f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
                    .clickable(interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,enabled=enabled,onClick={expanded=true})
                    .padding(12.dp)
            ) {
                Text(text="$importance")
            }
            DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
                (1..maxImportance).forEach {value->
                    DropdownMenuItem(
                        text={Text("$value")},
                        onClick={
                            onImportanceChange(value)
                            expanded=false
                        }
                    )
                }
            }
        }
        Text(
            text=stringResource(LocalText().getStringResource("album_importance_info")),
            fontSize=16.sp,
            color=MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
