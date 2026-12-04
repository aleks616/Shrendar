package com.example.client.common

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
import com.example.client.band.BandAlbumAddDto
import com.example.client.band.BandClient
import com.ramcosta.composedestinations.generated.destinations.BandDataViewDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dev.icerock.moko.resources.compose.stringResource
import kotlin.js.ExperimentalJsExport

@OptIn(ExperimentalJsExport::class)
@Composable
fun BandPicker(
    navigator:DestinationsNavigator,
    selectedBand:BandAlbumAddDto?,
    onSelectedBandChange:(BandAlbumAddDto?)->Unit
) {
    var searchText by remember {mutableStateOf("")}
    var results by remember {mutableStateOf<List<BandAlbumAddDto>>(emptyList())}

    LaunchedEffect(searchText) {
        if(searchText==selectedBand?.name) {
            return@LaunchedEffect
        }
        if(searchText.length>=2) {
            try {
                results=BandClient.getBandDataForAlbumAdding(searchText)
            }
            catch(_:Exception) {
                coroutineContext.ensureActive()
            }
        }
        else {
            results=emptyList()
        }
    }

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("band")))
        Column(
            modifier=Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
        ) {
            TextField(
                value=searchText,
                onValueChange={searchText=it},
                placeholder={Text(stringResource(LocalText().getStringResource("search_band_dots")))},
                modifier=Modifier.fillMaxWidth(),
                keyboardOptions=KeyboardOptions(autoCorrectEnabled=false)
            )
            results.forEach {band->
                Divider()
                Row(
                    modifier=Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment=Alignment.CenterVertically
                ) {
                    Text(
                        text=band.country?.let {
                            "${band.name?:""} (${stringResource(LocalText().getStringResource(it))})"
                        }?:band.name?:"",
                        modifier=Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,
                                onClick={
                                    onSelectedBandChange(band)
                                    searchText=band.name?:""
                                    results=emptyList()
                                }
                            )
                    )
                    IconButton(onClick={navigator.navigate(BandDataViewDestination(band.id))}) {
                        Icon(imageVector=Icons.Default.ArrowForward,contentDescription=null)
                    }
                }
            }
        }
        Text(
            text=stringResource(LocalText().getStringResource("enter_2_plus_characters")),
            fontSize=16.sp,
            color=MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
