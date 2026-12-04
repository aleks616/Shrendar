package com.example.client.artist.components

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
fun GenderPicker(
    gender:String,
    onGenderChange:(String)->Unit
) {
    var expanded by remember {mutableStateOf(false)}

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("gender")))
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
                            when(gender) {
                                "M"->"male"
                                "F"->"female"
                                else->"gender_x"
                            }
                        )
                    )
                )
            }
            DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) {
                DropdownMenuItem(
                    text={Text(stringResource(LocalText().getStringResource("male")))},
                    onClick={
                        onGenderChange("M")
                        expanded=false
                    }
                )
                DropdownMenuItem(
                    text={Text(stringResource(LocalText().getStringResource("female")))},
                    onClick={
                        onGenderChange("F")
                        expanded=false
                    }
                )
                DropdownMenuItem(
                    text={Text(stringResource(LocalText().getStringResource("gender_x")))},
                    onClick={
                        onGenderChange("X")
                        expanded=false
                    }
                )
            }
        }
    }
}
