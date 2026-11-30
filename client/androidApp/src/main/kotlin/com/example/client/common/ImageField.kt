package com.example.client.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.LocalText
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun ImageField(
    placeholder:String,
    description:String,
    imageUrl:String,
    onImageUrlChange:(String)->Unit
) {
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("image_url")))
        TextField(
            value=imageUrl,
            onValueChange={onImageUrlChange(it.take(255))},
            placeholder={Text(placeholder)},
            modifier=Modifier.fillMaxWidth(),
            keyboardOptions=KeyboardOptions(
                autoCorrectEnabled=false,
                capitalization=KeyboardCapitalization.None,
                keyboardType=KeyboardType.Uri
            )
        )
        Text(text=description,fontSize=16.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
        if(imageUrl.isNotEmpty()) {
            LoadImage(
                imageUrl=imageUrl,
                contentDescription=stringResource(LocalText().getStringResource("image_url")),
                width=200.dp
            )
        }
        else {
            Box(
                modifier=Modifier
                    .size(200.dp)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
                    .border(2.dp,MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
    }
}
