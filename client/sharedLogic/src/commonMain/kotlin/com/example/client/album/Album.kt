package com.example.client.album

import com.example.client.band.Band
import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@ExperimentalJsExport
@JsExport
@Serializable
data class Album(
    val id:Long=0,
    val band:Band?=null,
    val title:String?=null,
    val releaseDate:String?=null,
    val type:String?=null,
    val importance:Byte?=null,
    val genre:Genre?=null,
    val artworkUrl:String?=null,
    val description:String?=null,
)