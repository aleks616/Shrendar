package com.example.client.album.components

import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.Genre
import com.example.client.GenreClient
import com.example.client.LocalText
import dev.icerock.moko.resources.compose.stringResource
import kotlin.js.ExperimentalJsExport

@OptIn(ExperimentalJsExport::class)
@Composable
fun GenrePicker(
    genreId:Int?,
    onGenreIdChange:(Int?)->Unit
) {
    var genres by remember {mutableStateOf<List<Genre>>(emptyList())}
    var searchText by remember {mutableStateOf("")}
    var focused by remember {mutableStateOf(false)}
    val focusManager=LocalFocusManager.current

    val selectedGenreName=genres.firstOrNull {it.id==genreId}?.name
    val filteredGenres=if(searchText.isEmpty()||searchText==selectedGenreName) {
        genres
    }
    else {
        genres.filter {it.name.contains(searchText,ignoreCase=true)}
    }

    LaunchedEffect(Unit) {
        genres=try {
            GenreClient.getAll().toList()
        }
        catch(_:Exception) {
            coroutineContext.ensureActive()
            emptyList()
        }
    }

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=stringResource(LocalText().getStringResource("main_subgenre")))
        Column(
            modifier=Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
        ) {
            TextField(
                value=searchText,
                onValueChange={searchText=it},
                placeholder={Text(stringResource(LocalText().getStringResource("search_genre_dots")))},
                modifier=Modifier
                    .fillMaxWidth()
                    .onFocusChanged {focused=it.isFocused},
                keyboardOptions=KeyboardOptions(autoCorrectEnabled=false)
            )
            if(focused) {
                Column(
                    modifier=Modifier
                        .heightIn(max=250.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    filteredGenres.forEach {genre->
                        Divider()
                        Text(
                            text=genre.name,
                            modifier=Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,
                                    onClick={
                                        onGenreIdChange(genre.id)
                                        searchText=genre.name
                                        focusManager.clearFocus()
                                    }
                                )
                                .padding(12.dp)
                        )
                    }
                }
            }
        }
        Text(
            text=stringResource(LocalText().getStringResource("select_main_subgenre")),
            fontSize=16.sp,
            color=MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
