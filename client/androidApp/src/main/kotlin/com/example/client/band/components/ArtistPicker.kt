package com.example.client.band.components

import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.LocalText
import com.example.client.artist.ArtistClient
import com.example.client.artist.ArtistMemberAddDto
import com.ramcosta.composedestinations.generated.destinations.ArtistDataViewDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dev.icerock.moko.resources.compose.stringResource
import kotlin.js.ExperimentalJsExport

@OptIn(ExperimentalJsExport::class)
@Composable
fun ArtistPicker(
    navigator:DestinationsNavigator,
    selectedArtist:ArtistMemberAddDto?,
    onSelectedArtistChange:(ArtistMemberAddDto?)->Unit
) {
    var searchText by remember {mutableStateOf("")}
    var results by remember {mutableStateOf<List<ArtistMemberAddDto>>(emptyList())}

    LaunchedEffect(searchText) {
        if(searchText==selectedArtist?.name) {
            return@LaunchedEffect
        }
        results=if(searchText.length>=3) {
            try {
                ArtistClient.getArtistDataForMemberAdd(searchText)
            }
            catch(_:Exception) {
                coroutineContext.ensureActive()
                emptyList()
            }
        }
        else {
            emptyList()
        }
    }

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("artist_name")))
        Column(
            modifier=Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
        ) {
            TextField(
                value=searchText,
                onValueChange={searchText=it},
                placeholder={Text(stringResource(LocalText().getStringResource("search_artist_dots")))},
                modifier=Modifier.fillMaxWidth(),
                keyboardOptions=KeyboardOptions(autoCorrectEnabled=false)
            )
            results.forEach {artist->
                Divider()
                Row(
                    modifier=Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment=Alignment.CenterVertically
                ) {
                    Text(
                        text=artist.country?.let {
                            "${artist.name?:""} (${stringResource(LocalText().getStringResource(it))})"
                        }?:artist.name?:"",
                        modifier=Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,
                                onClick={
                                    onSelectedArtistChange(artist)
                                    searchText=artist.name?:""
                                    results=emptyList()
                                }
                            )
                    )
                    IconButton(onClick={navigator.navigate(ArtistDataViewDestination(artist.id))}) {
                        Icon(imageVector=Icons.Default.ArrowForward,contentDescription=null)
                    }
                }
            }
        }
        Text(
            text=stringResource(LocalText().getStringResource("enter_3_plus_characters")),
            fontSize=16.sp,
            color=MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
