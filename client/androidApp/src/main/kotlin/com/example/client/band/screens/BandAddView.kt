package com.example.client.band.screens

import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.AppTheme
import com.example.client.LocalText
import com.example.client.band.BandAddDto
import com.example.client.band.BandClient
import com.example.client.band.components.BandStatusPicker
import com.example.client.common.CountryPicker
import com.example.client.common.ImageField
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.BandMembersAddViewDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.launch
import kotlin.js.ExperimentalJsExport

@OptIn(ExperimentalJsExport::class)
@Destination<RootGraph>
@Composable
fun BandAddView(
    navigator:DestinationsNavigator
) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var name by remember {mutableStateOf("")}
    var formedYear by remember {mutableStateOf<Int?>(null)}
    var status by remember {mutableStateOf("unknown")}
    var disbandedYear by remember {mutableStateOf<Int?>(null)}
    var countryId by remember {mutableStateOf<Int?>(null)}
    var description by remember {mutableStateOf("")}
    var imageUrl by remember {mutableStateOf("")}
    var resultText by remember {mutableStateOf("")}

    val disbandedYearPlaceholder=formedYear?.toString()?:""
    val isValid=name.isNotEmpty()&&formedYear!=null&&countryId!=null&&(status!="disbanded"||disbandedYear!=null)

    LaunchedEffect(status) {
        if(status!="disbanded") {
            disbandedYear=null
        }
    }

    fun submit() {
        val token=context.getSharedPreferences("authToken",Context.MODE_PRIVATE)
            .getString("authToken",null)?:""

        scope.launch {
            try {
                val band=BandAddDto(
                    id=null,
                    name=name,
                    formedYear=formedYear,
                    status=status.uppercase(),
                    disbandedYear=disbandedYear,
                    country=countryId,
                    description=description,
                    imageUrl=imageUrl
                )
                resultText=BandClient.addBand(
                    band=band,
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
                    text=stringResource(LocalText().getStringResource("enter_band_data")),
                    modifier=Modifier.fillMaxWidth(),
                    fontSize=28.sp,
                    fontWeight=FontWeight.Bold,
                    textAlign=TextAlign.Center
                )

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("band_name")))
                    TextField(
                        value=name,
                        onValueChange={name=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("band_name")))},
                        modifier=Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("formed_year")))
                    TextField(
                        value=formedYear?.toString()?:"",
                        onValueChange={value->formedYear=value.filter {it.isDigit()}.toIntOrNull()},
                        modifier=Modifier.fillMaxWidth(),
                        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number)
                    )
                }

                BandStatusPicker(
                    status=status,
                    onStatusChange={status=it}
                )

                if(status=="disbanded") {
                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                        Text(text=stringResource(LocalText().getStringResource("disbanded_year")))
                        TextField(
                            value=disbandedYear?.toString()?:"",
                            onValueChange={value->disbandedYear=value.filter {it.isDigit()}.toIntOrNull()},
                            placeholder={Text(disbandedYearPlaceholder)},
                            modifier=Modifier.fillMaxWidth(),
                            keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number)
                        )
                    }
                }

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
                        placeholder={Text(stringResource(LocalText().getStringResource("band_description")))},
                        modifier=Modifier.fillMaxWidth(),
                        minLines=4
                    )
                }

                ImageField(
                    placeholder=stringResource(LocalText().getStringResource("enter_photo_url")),
                    description=stringResource(LocalText().getStringResource("band_photo_url")),
                    imageUrl=imageUrl,
                    onImageUrlChange={imageUrl=it}
                )

                Column(
                    modifier=Modifier
                        .fillMaxWidth()
                        .padding(bottom=8.dp),
                    verticalArrangement=Arrangement.spacedBy(8.dp),
                    horizontalAlignment=Alignment.CenterHorizontally
                ) {
                    if(resultText.isNotEmpty()&&resultText.toIntOrNull()==null) {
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

                    if(resultText.toIntOrNull()!=null) {
                        Button(onClick={navigator.navigate(BandMembersAddViewDestination(resultText.toInt()))}) {
                            Text(
                                text=stringResource(LocalText().getStringResource("add_band_members")),
                                modifier=Modifier.width(140.dp),
                                textAlign=TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
