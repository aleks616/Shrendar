package com.example.client.event.screens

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
import com.example.client.band.BandAlbumAddDto
import com.example.client.common.BandPicker
import com.example.client.common.CalendarDateField
import com.example.client.common.defaultMinDate
import com.example.client.event.EventAddDto
import com.example.client.event.EventClient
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
fun EventAddView(
    navigator:DestinationsNavigator
) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var selectedBand by remember {mutableStateOf<BandAlbumAddDto?>(null)}
    var date by remember {mutableStateOf<LocalDate?>(null)}
    var name by remember {mutableStateOf("")}
    var description by remember {mutableStateOf("")}
    var resultText by remember {mutableStateOf("")}

    val minDate=selectedBand?.formedYear?.let {formedYear->LocalDate.of(formedYear,1,1)}?:defaultMinDate
    val maxDate=LocalDate.now().plusYears(1)
    val isValid=selectedBand!=null&&date!=null&&name.isNotEmpty()&&description.isNotEmpty()

    fun submit() {
        val bandId=selectedBand?.id?:return
        val date=date?:return

        val token=context.getSharedPreferences("authToken",Context.MODE_PRIVATE)
            .getString("authToken",null)?:""

        scope.launch {
            try {
                val event=EventAddDto(
                    id=null,
                    bandId=bandId,
                    date=date.toString(),
                    name=name,
                    description=description
                )
                resultText=EventClient.addEvent(
                    event=event,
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
                    text=stringResource(LocalText().getStringResource("enter_event_data")),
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

                CalendarDateField(
                    label=stringResource(LocalText().getStringResource("date")),
                    minDate=minDate,
                    maxDate=maxDate,
                    isDisabled=selectedBand==null,
                    fieldError=if(selectedBand==null) {
                        stringResource(LocalText().getStringResource("choose_band_first"))
                    }
                    else {
                        null
                    },
                    date=date,
                    onDateChange={date=it}
                )

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("event_name")))
                    TextField(
                        value=name,
                        onValueChange={name=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("event_name")))},
                        modifier=Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("description")))
                    TextField(
                        value=description,
                        onValueChange={description=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("enter_event_description")))},
                        modifier=Modifier.fillMaxWidth(),
                        minLines=4
                    )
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
