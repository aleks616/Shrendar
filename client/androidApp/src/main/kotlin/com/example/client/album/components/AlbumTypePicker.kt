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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.client.LocalText
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun AlbumTypePicker(
    albumType:String?,
    onAlbumTypeChange:(String?)->Unit,
    importance:Int,
    onImportanceChange:(Int)->Unit
) {
    val types:List<String> =listOf("studio","ep","compilation","concert","demo","single","other")
    var expanded by remember {mutableStateOf(false)}

    LaunchedEffect(albumType) {
        if(albumType=="ep"&&importance>3) {
            onImportanceChange(3)
        }
    }

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("album_type")))
        Box {
            Box(
                modifier=Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
                    .clickable(interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,onClick={expanded=true})
                    .padding(12.dp)
            ) {
                Text(
                    text=stringResource(
                        LocalText().getStringResource(
                            if(albumType==null) "choose_album_type" else "album_type_"+albumType
                        )
                    )
                )
            }
            DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
                DropdownMenuItem(
                    text={Text(stringResource(LocalText().getStringResource("choose_album_type")))},
                    onClick={
                        onAlbumTypeChange(null)
                        expanded=false
                    }
                )
                types.forEach {type->
                    DropdownMenuItem(
                        text={Text(stringResource(LocalText().getStringResource("album_type_"+type)))},
                        onClick={
                            onAlbumTypeChange(type)
                            expanded=false
                        }
                    )
                }
            }
        }
    }
}
