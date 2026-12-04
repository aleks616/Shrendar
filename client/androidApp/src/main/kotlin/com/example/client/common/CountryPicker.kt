package com.example.client.common

import androidx.compose.foundation.background
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.example.client.LocalText
import com.example.client.artist.ArtistClient
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun CountryPicker(
    label:String,
    countryId:Int?,
    onCountryIdChange:(Int?)->Unit
) {
    var countries by remember {mutableStateOf<List<CountryDto>>(emptyList())}
    var searchText by remember {mutableStateOf("")}
    var focused by remember {mutableStateOf(false)}
    val focusManager=LocalFocusManager.current

    val countryNames=countries.associate {country->
        country.id to stringResource(LocalText().getStringResource(country.name))
    }
    val selectedCountryName=countryNames[countryId]
    val filteredCountries=if(searchText.isEmpty()||searchText==selectedCountryName) {
        countries
    }
    else {
        countries.filter {countryNames[it.id].orEmpty().contains(searchText,ignoreCase=true)}
    }

    LaunchedEffect(Unit) {
        try {
            countries=ArtistClient.getCountries().toList()
        }
        catch(_:Exception) {
        }
    }

    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(text=label)
        Column(
            modifier=Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha=0.15f))
        ) {
            TextField(
                value=searchText,
                onValueChange={searchText=it},
                placeholder={Text(stringResource(LocalText().getStringResource("search_country")))},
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
                    filteredCountries.forEach {country->
                        Divider()
                        Text(
                            text=countryNames[country.id].orEmpty(),
                            modifier=Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource=remember {MutableInteractionSource()},indication=LocalIndication.current,
                                    onClick={
                                        onCountryIdChange(country.id)
                                        searchText=countryNames[country.id].orEmpty()
                                        focusManager.clearFocus()
                                    }
                                )
                                .padding(12.dp)
                        )
                    }
                    if(filteredCountries.isEmpty()) {
                        Divider()
                        Text(
                            text=stringResource(LocalText().getStringResource("no_results")),
                            modifier=Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
