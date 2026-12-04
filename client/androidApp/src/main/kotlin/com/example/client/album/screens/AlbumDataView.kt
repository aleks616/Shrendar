package com.example.client.album.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.client.AppTheme
import com.example.client.LocalText
import com.example.client.album.AlbumClient
import com.example.client.album.AlbumWikiDto
import com.example.client.common.LoadImage
import com.example.client.common.TranslatedDescription
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.AlbumAddViewDestination
import com.ramcosta.composedestinations.generated.destinations.ArtistAddViewDestination
import com.ramcosta.composedestinations.generated.destinations.BandAddViewDestination
import com.ramcosta.composedestinations.generated.destinations.BandDataViewDestination
import com.ramcosta.composedestinations.generated.destinations.BandMembersAddViewDestination
import com.ramcosta.composedestinations.generated.destinations.EventAddViewDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dev.icerock.moko.resources.compose.stringResource
import kotlin.js.ExperimentalJsExport

@OptIn(ExperimentalJsExport::class)
@Destination<RootGraph>
@Composable
fun AlbumDataView(
    navigator:DestinationsNavigator,
    albumId:Long=255,
) {
    var album by remember(albumId) {mutableStateOf<AlbumWikiDto?>(null)}
    var isLoading by remember(albumId) {mutableStateOf(true)}

    LaunchedEffect(albumId) {
        isLoading=true
        album=try {
            AlbumClient.getAlbumWikiPageData(albumId)
        }
        catch(_:Exception) {
            null
        }
        finally {
            isLoading=false
        }
    }

    AppTheme {
        Surface(
            modifier=Modifier.fillMaxSize(),
            color=MaterialTheme.colorScheme.background,
        ) {
            Column(modifier=Modifier.fillMaxSize()) {


                if(isLoading) {
                    Box(
                        modifier=Modifier.fillMaxSize(),
                        contentAlignment=Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                if(album!=null) {
                    val albumData=album!!

                    Column(
                        modifier=Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start=12.dp,end=12.dp,top=16.dp,bottom=8.dp),
                        verticalArrangement=Arrangement.spacedBy(16.dp),
                    ) {
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text(
                                text=albumData.albumName.orEmpty(),
                                modifier=Modifier.weight(1f,fill=false),
                                style=MaterialTheme.typography.headlineLarge,
                                fontWeight=FontWeight.Bold,
                            )
                            //todo: remove
                           /* IconButton(onClick={navigator.navigate(AlbumAddViewDestination)}) {
                                Icon(Icons.Default.Edit,contentDescription=null)
                            }
                            IconButton(onClick={navigator.navigate(ArtistAddViewDestination)}) {
                                Icon(Icons.Default.Edit,contentDescription=null)
                            }
                            IconButton(onClick={navigator.navigate(BandAddViewDestination)}) {
                                Icon(Icons.Default.Edit,contentDescription=null)
                            }
                            IconButton(onClick={navigator.navigate(EventAddViewDestination)}) {
                                Icon(Icons.Default.Edit,contentDescription=null)
                            }
                            IconButton(onClick={navigator.navigate(BandMembersAddViewDestination(1032))}) {
                                Icon(Icons.Default.Edit,contentDescription=null)
                            }*/
                        }
                        Row(
                            modifier=Modifier.fillMaxWidth(),
                            horizontalArrangement=Arrangement.spacedBy(16.dp),
                            verticalAlignment=Alignment.Top,
                        ) {
                            Column(
                                modifier=Modifier.fillMaxWidth(),
                                verticalArrangement=Arrangement.spacedBy(8.dp),
                            ) {
                                Row {
                                    TextButton(
                                        modifier=Modifier.padding(0.dp),
                                        onClick={navigator.navigate(BandDataViewDestination(album?.band?.id!!))},
                                    ) {
                                        Text(
                                            text="${stringResource(LocalText().getStringResource("band"))}: ",
                                            color=MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text=albumData.band?.name?:"-",
                                        )
                                    }
                                }
                                Row {
                                    Text(
                                        text="${stringResource(LocalText().getStringResource("release_date"))}: ",
                                        color=MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text=albumData.releaseDate?.toString()?:"-",
                                    )
                                    Text(
                                        text=" "+stringResource(
                                            LocalText().getStringResource("anniversary_in")
                                        ),
                                        color=MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text=albumData.daysTillAnniversary?.toString()?:"-",
                                    )
                                    Text(
                                        text=" "+stringResource(LocalText().getStringResource("days")),
                                    )
                                }
                                Row {
                                    Text(
                                        text="${stringResource(LocalText().getStringResource("years_since"))}: ",
                                        color=MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text=albumData.albumAge?.toString()?:"-",
                                    )
                                }
                                Row {
                                    Text(
                                        text="${stringResource(LocalText().getStringResource("album_type"))}: ",
                                        color=MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text=albumData.type?:"-",
                                    )
                                }
                                Row {
                                    Text(
                                        text="${stringResource(LocalText().getStringResource("genre"))}: ",
                                        color=MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text=albumData.genre?.name?:"-",
                                    )
                                }
                            }
                        }

                        LoadImage(
                            imageUrl=albumData.artworkUrl,
                            contentDescription=albumData.albumName.orEmpty(),
                        )

                        TranslatedDescription(description=albumData.description.orEmpty())
                    }
                }
            }
        }
    }
}
