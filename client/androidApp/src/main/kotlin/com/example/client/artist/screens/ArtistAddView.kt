package com.example.client.artist.screens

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
import com.example.client.artist.ArtistAddDto
import com.example.client.artist.ArtistClient
import com.example.client.artist.components.GenderPicker
import com.example.client.common.CalendarDateField
import com.example.client.common.CountryPicker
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
fun ArtistAddView(
    navigator:DestinationsNavigator
) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var name by remember {mutableStateOf("")}
    var birthdate by remember {mutableStateOf<LocalDate?>(null)}
    var isDead by remember {mutableStateOf(false)}
    var deathdate by remember {mutableStateOf<LocalDate?>(null)}
    var gender by remember {mutableStateOf("M")}
    var countryId by remember {mutableStateOf<Int?>(null)}
    var description by remember {mutableStateOf("")}
    var imageUrl by remember {mutableStateOf("")}
    var resultText by remember {mutableStateOf("")}

    val maxBirthDate=LocalDate.now().minusYears(10)
    val minDeathDate=birthdate?.plusYears(10)?:defaultMinDate
    val isValid=name.isNotEmpty()&&birthdate!=null&&(!isDead||deathdate!=null)

    fun submit() {
        val token=context.getSharedPreferences("authToken",Context.MODE_PRIVATE)
            .getString("authToken",null)?:""

        scope.launch {
            try {
                val artist=ArtistAddDto(
                    id=null,
                    name=name,
                    birthDate=birthdate?.toString(),
                    deathDate=if(isDead) deathdate?.toString() else null,
                    gender=gender,
                    country=countryId,
                    description=description,
                    artistImageUrl=imageUrl
                )
                resultText=ArtistClient.addArtist(
                    artist=artist,
                    token=token
                )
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
                    text=stringResource(LocalText().getStringResource("enter_artist_data")),
                    modifier=Modifier.fillMaxWidth(),
                    fontSize=28.sp,
                    fontWeight=FontWeight.Bold,
                    textAlign=TextAlign.Center
                )

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("artist_name")))
                    TextField(
                        value=name,
                        onValueChange={name=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("artist_name")))},
                        modifier=Modifier.fillMaxWidth()
                    )
                }

                CalendarDateField(
                    label=stringResource(LocalText().getStringResource("birthdate")),
                    minDate=defaultMinDate,
                    maxDate=maxBirthDate,
                    isDisabled=false,
                    fieldError=null,
                    date=birthdate,
                    onDateChange={birthdate=it}
                )

                Row(
                    modifier=Modifier.fillMaxWidth(),
                    horizontalArrangement=Arrangement.SpaceBetween,
                    verticalAlignment=Alignment.CenterVertically
                ) {
                    Text(text=stringResource(LocalText().getStringResource("is_dead")))
                    Switch(checked=isDead,onCheckedChange={isDead=it})
                }

                if(isDead) {
                    CalendarDateField(
                        label=stringResource(LocalText().getStringResource("death_date")),
                        minDate=minDeathDate,
                        maxDate=LocalDate.now(),
                        isDisabled=false,
                        fieldError=null,
                        date=deathdate,
                        onDateChange={deathdate=it}
                    )
                }

                GenderPicker(
                    gender=gender,
                    onGenderChange={gender=it}
                )

                CountryPicker(
                    label=stringResource(LocalText().getStringResource("country")),
                    countryId=countryId,
                    onCountryIdChange={countryId=it}
                )

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("description")))
                    TextField(
                        value=description,
                        onValueChange={description=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("artist_description")))},
                        modifier=Modifier.fillMaxWidth(),
                        minLines=4
                    )
                }

                ImageField(
                    placeholder=stringResource(LocalText().getStringResource("enter_photo_url")),
                    description=stringResource(LocalText().getStringResource("artist_photo_url")),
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
