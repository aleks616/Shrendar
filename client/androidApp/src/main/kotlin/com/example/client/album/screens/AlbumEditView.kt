package com.example.client.album.screens

import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.AppTheme
import com.example.client.LocalText
import com.example.client.album.Album
import com.example.client.album.AlbumAddDto
import com.example.client.album.AlbumClient
import com.example.client.album.components.AlbumImportancePicker
import com.example.client.album.components.AlbumTypePicker
import com.example.client.album.components.GenrePicker
import com.example.client.band.Band
import com.example.client.band.BandAlbumAddDto
import com.example.client.common.BandPicker
import com.example.client.common.CalendarDateField
import com.example.client.common.ImageField
import com.example.client.common.defaultMinDate
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.js.ExperimentalJsExport

@OptIn(ExperimentalJsExport::class)
@Destination<RootGraph>
@Composable
fun AlbumEditView(
    navigator:DestinationsNavigator,
    albumId:Long,
) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()

    var currentAlbum by remember(albumId) {mutableStateOf<Album?>(null)}
    var isLoading by remember(albumId) {mutableStateOf(true)}

    var selectedBand by remember {mutableStateOf<Band?>(null)}
    var title by remember {mutableStateOf("")}
    var releaseDate by remember {mutableStateOf<LocalDate?>(null)}
    var albumType by remember {mutableStateOf<String?>(null)}
    var importance by remember {mutableIntStateOf(0)}
    var genreId by remember {mutableStateOf<Int?>(null)}
    var description by remember {mutableStateOf("")}
    var imageUrl by remember {mutableStateOf("")}
    var resultText by remember {mutableStateOf("")}

    fun parseReleaseDate(value:String?):LocalDate? {
        return value?.let {
            try {
                LocalDate.parse(it)
            }
            catch(_:Exception) {
                null
            }
        }
    }

    fun populateFromCurrent() {
        selectedBand=currentAlbum?.band
        title=currentAlbum?.title?:""
        releaseDate=parseReleaseDate(currentAlbum?.releaseDate)
        albumType=currentAlbum?.type?.lowercase()
        importance=currentAlbum?.importance?.toInt()?:0
        genreId=currentAlbum?.genre?.id
        description=currentAlbum?.description?:""
        imageUrl=currentAlbum?.artworkUrl?:""
    }

    LaunchedEffect(albumId) {
        isLoading=true
        currentAlbum=try {
            AlbumClient.getAlbum(albumId)
        }
        catch(_:Exception) {
            coroutineContext.ensureActive()
            null
        }
        populateFromCurrent()
        isLoading=false
    }

    val minReleaseDate=selectedBand?.formedYear?.let {year->LocalDate.of(year,1,1)}?:defaultMinDate
    val maxReleaseDate=LocalDate.now().plusYears(1)

    fun submit() {
        val token=context.getSharedPreferences("authToken",Context.MODE_PRIVATE)
            .getString("authToken",null)?:""

        scope.launch {
            try {
                val editedAlbum=AlbumAddDto(
                    id=albumId,
                    bandId=(selectedBand?:currentAlbum?.band)?.id,
                    title=title,
                    releaseDate=releaseDate?.toString()?:currentAlbum?.releaseDate,
                    type=(albumType?:currentAlbum?.type)?.uppercase(),
                    description=description,
                    mainSubgenre=genreId?:currentAlbum?.genre?.id,
                    importance=importance,
                    artworkUrl=imageUrl
                )
                resultText=AlbumClient.editAlbum(album=editedAlbum,token=token)
            }
            catch(_:Exception) {
                coroutineContext.ensureActive()
            }
        }
    }

    AppTheme {
        Surface(
            modifier=Modifier.fillMaxSize(),
            color=MaterialTheme.colorScheme.background,
        ) {
            if(isLoading) {
                Box(
                    modifier=Modifier.fillMaxSize(),
                    contentAlignment=Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            else {
                Column(
                    modifier=Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement=Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text="Edit album data",
                        modifier=Modifier.fillMaxWidth(),
                        fontSize=28.sp,
                        fontWeight=FontWeight.Bold,
                        textAlign=TextAlign.Center
                    )

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(text="Album id")
                        TextField(
                            value=currentAlbum?.id?.toString()?:"",
                            onValueChange={},
                            readOnly=true,
                            enabled=false,
                            modifier=Modifier.fillMaxWidth()
                        )
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        BandPicker(
                            navigator=navigator,
                            selectedBand=selectedBand?.let {
                                BandAlbumAddDto(id=it.id,name=it.name,formedYear=it.formedYear,disbandedYear=it.disbandedYear,country=null)
                            },
                            onSelectedBandChange={picked->
                                selectedBand=if(picked!=null&&picked.id==currentAlbum?.band?.id) {
                                    currentAlbum?.band
                                }
                                else {
                                    picked?.let {
                                        Band(id=it.id,name=it.name,formedYear=it.formedYear,disbandedYear=it.disbandedYear,status=null,country=null,description=null,imageUrl=null,averageGenre=null)
                                    }
                                }
                            }
                        )
                        if(selectedBand?.id!=currentAlbum?.band?.id) {
                            TextButton(onClick={selectedBand=currentAlbum?.band}) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(text=stringResource(LocalText().getStringResource("album_title")))
                        TextField(
                            value=title,
                            onValueChange={title=it},
                            placeholder={Text(stringResource(LocalText().getStringResource("album_title")))},
                            modifier=Modifier.fillMaxWidth()
                        )
                        if(title!=(currentAlbum?.title?:"")) {
                            TextButton(onClick={title=currentAlbum?.title?:""}) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        CalendarDateField(
                            label=stringResource(LocalText().getStringResource("release_date")),
                            minDate=minReleaseDate,
                            maxDate=maxReleaseDate,
                            isDisabled=selectedBand==null,
                            fieldError=if(selectedBand==null) {
                                stringResource(LocalText().getStringResource("choose_band_first"))
                            }
                            else {
                                null
                            },
                            date=releaseDate,
                            onDateChange={releaseDate=it}
                        )
                        if(releaseDate?.toString()!=currentAlbum?.releaseDate) {
                            TextButton(onClick={releaseDate=parseReleaseDate(currentAlbum?.releaseDate)}) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        AlbumTypePicker(
                            albumType=albumType,
                            onAlbumTypeChange={albumType=it},
                            importance=importance,
                            onImportanceChange={importance=it}
                        )
                        if(albumType!=currentAlbum?.type?.lowercase()) {
                            TextButton(onClick={albumType=currentAlbum?.type?.lowercase()}) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        AlbumImportancePicker(
                            albumType=albumType,
                            importance=importance,
                            onImportanceChange={importance=it}
                        )
                        if(importance!=(currentAlbum?.importance?.toInt()?:0)) {
                            TextButton(onClick={
                                importance=if(albumType=="ep") {
                                    minOf(currentAlbum?.importance?.toInt()?:0,3)
                                }
                                else {
                                    currentAlbum?.importance?.toInt()?:0
                                }
                            }) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        GenrePicker(
                            genreId=genreId,
                            onGenreIdChange={genreId=it}
                        )
                        if(genreId!=currentAlbum?.genre?.id) {
                            TextButton(onClick={genreId=currentAlbum?.genre?.id}) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(text=stringResource(LocalText().getStringResource("description")))
                        TextField(
                            value=description,
                            onValueChange={description=it},
                            placeholder={Text(stringResource(LocalText().getStringResource("enter_album_description")))},
                            modifier=Modifier.fillMaxWidth(),
                            minLines=4
                        )
                        if(description!=(currentAlbum?.description?:"")) {
                            TextButton(onClick={description=currentAlbum?.description?:""}) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        ImageField(
                            placeholder=stringResource(LocalText().getStringResource("enter_image_url")),
                            description=stringResource(LocalText().getStringResource("album_artwork_url_info")),
                            imageUrl=imageUrl,
                            onImageUrlChange={imageUrl=it}
                        )
                        if(imageUrl!=(currentAlbum?.artworkUrl?:"")) {
                            TextButton(onClick={imageUrl=currentAlbum?.artworkUrl?:""}) {
                                Text("Revert")
                            }
                        }
                    }

                    Column(
                        modifier=Modifier
                            .fillMaxWidth()
                            .padding(bottom=8.dp),
                        horizontalAlignment=Alignment.CenterHorizontally
                    ) {
                        if(resultText.isNotEmpty()) {
                            Text(text=stringResource(LocalText().getStringResource(resultText)))
                        }

                        Button(onClick={submit()}) {
                            Text(
                                text="Confirm changes",
                                modifier=Modifier.width(180.dp),
                                textAlign=TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
