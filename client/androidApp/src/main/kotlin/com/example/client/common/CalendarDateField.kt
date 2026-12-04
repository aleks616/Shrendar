package com.example.client.common

import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.LocalText
import dev.icerock.moko.resources.compose.stringResource
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

val defaultMinDate:LocalDate=LocalDate.of(1900,1,1)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDateField(
    label:String,
    minDate:LocalDate,
    maxDate:LocalDate,
    isDisabled:Boolean,
    fieldError:String?,
    date:LocalDate?,
    onDateChange:(LocalDate?)->Unit
) {
    var modalOpen by remember {mutableStateOf(false)}
    var pickedDate by remember {mutableStateOf(LocalDate.now())}

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=label)
        Box(
            modifier=Modifier
                .fillMaxWidth()
                .alpha(if(isDisabled) 0.4f else 1f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
                .clickable(
                    interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,
                    enabled=!isDisabled,
                    onClick={
                        pickedDate=date?:LocalDate.now().coerceIn(minDate,maxDate)
                        modalOpen=true
                    }
                )
                .padding(12.dp)
        ) {
            Text(
                text=date?.toString()?:"YYYY-MM-DD",
                color=if(date==null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
        }
        if(fieldError!=null) {
            Text(text=fieldError,fontSize=16.sp,color=MaterialTheme.colorScheme.error)
        }
    }

    if(modalOpen) {
        val datePickerState=rememberDatePickerState(
            initialSelectedDateMillis=pickedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            yearRange=minDate.year..maxDate.year
        )
        DatePickerDialog(
            onDismissRequest={modalOpen=false},
            confirmButton={
                TextButton(
                    onClick={
                            datePickerState.selectedDateMillis?.let {millis->
                                onDateChange(
                                    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().coerceIn(minDate,maxDate)
                                )
                            }
                            modalOpen=false
                    }
                ) {
                    Text(text=stringResource(LocalText().getStringResource("done")))
                }
            },
            dismissButton={
                TextButton(onClick={modalOpen=false}) {
                    Text(text=stringResource(LocalText().getStringResource("cancel")))
                }
            }
        ) {
            DatePicker(state=datePickerState)
        }
    }
}

private fun LocalDate.coerceIn(minDate:LocalDate,maxDate:LocalDate):LocalDate {
    return minOf(maxOf(this,minDate),maxDate)
}
