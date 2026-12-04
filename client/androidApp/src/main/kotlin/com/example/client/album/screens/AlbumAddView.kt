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
import com.example.client.album.AlbumAddDto
import com.example.client.album.AlbumClient
import com.example.client.album.components.AlbumImportancePicker
import com.example.client.album.components.AlbumTypePicker
import com.example.client.album.components.GenrePicker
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
fun AlbumAddView(
    navigator:DestinationsNavigator
) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var selectedBand by remember {mutableStateOf<BandAlbumAddDto?>(null)}
    var title by remember {mutableStateOf("")}
    var releaseDate by remember {mutableStateOf<LocalDate?>(null)}
    var albumType by remember {mutableStateOf<String?>(null)}
    var importance by remember {mutableIntStateOf(0)}
    var genreId by remember {mutableStateOf<Int?>(null)}
    var description by remember {mutableStateOf("")}
    var imageUrl by remember {mutableStateOf("")}
    var resultText by remember {mutableStateOf("")}

    val minReleaseDate=selectedBand?.formedYear?.let {year->LocalDate.of(year,1,1)}?:defaultMinDate
    val maxReleaseDate=LocalDate.now().plusYears(1)
    val isValid=selectedBand!=null&&title.isNotEmpty()&&releaseDate!=null&&albumType!=null&&genreId!=null

    fun submit() {
        val token=context.getSharedPreferences("authToken",Context.MODE_PRIVATE)
            .getString("authToken",null)?:""

        scope.launch {
            try {
                val album=AlbumAddDto(
                    id=null,
                    bandId=selectedBand?.id,
                    title=title,
                    releaseDate=releaseDate?.toString(),
                    type=albumType?.uppercase(),
                    description=description,
                    mainSubgenre=genreId,
                    importance=importance,
                    artworkUrl=imageUrl
                )
                resultText=AlbumClient.addAlbum(album=album,token=token)
            }
            catch(_:Exception) {
                coroutineContext.ensureActive()
                resultText="something_wrong"
            }
        }
    }

    AppTheme {
        Surface(
            modifier=Modifier.fillMaxSize(),
            color=MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier=Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement=Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text=stringResource(LocalText().getStringResource("enter_album_data")),
                    modifier=Modifier.fillMaxWidth(),
                    fontSize=28.sp,
                    fontWeight=FontWeight.Bold,
                    textAlign=TextAlign.Center
                )

                BandPicker(
                    navigator=navigator,
                    selectedBand=selectedBand,
                    onSelectedBandChange={selectedBand=it}
                )

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("album_title")))
                    TextField(
                        value=title,
                        onValueChange={title=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("album_title")))},
                        modifier=Modifier.fillMaxWidth()
                    )
                }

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

                AlbumTypePicker(
                    albumType=albumType,
                    onAlbumTypeChange={albumType=it},
                    importance=importance,
                    onImportanceChange={importance=it}
                )

                AlbumImportancePicker(
                    albumType=albumType,
                    importance=importance,
                    onImportanceChange={importance=it}
                )

                GenrePicker(
                    genreId=genreId,
                    onGenreIdChange={genreId=it}
                )

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("description")))
                    TextField(
                        value=description,
                        onValueChange={description=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("enter_album_description")))},
                        modifier=Modifier.fillMaxWidth(),
                        minLines=4
                    )
                }

                ImageField(
                    placeholder=stringResource(LocalText().getStringResource("enter_image_url")),
                    description=stringResource(LocalText().getStringResource("album_artwork_url_info")),
                    imageUrl=imageUrl,
                    onImageUrlChange={imageUrl=it}
                )

                Column(
                    modifier=Modifier
                        .fillMaxWidth()
                        .padding(bottom=8.dp),
                    horizontalAlignment=Alignment.CenterHorizontally
                ) {
                    if(resultText.isNotEmpty()) {
                        Text(text=stringResource(LocalText().getStringResource(resultText)))
                    }

                    Button(
                        onClick={submit()},
                        enabled=isValid
                    ) {
                        Text(
                            text=stringResource(LocalText().getStringResource("add")),
                            modifier=Modifier.width(140.dp),
                            textAlign=TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
