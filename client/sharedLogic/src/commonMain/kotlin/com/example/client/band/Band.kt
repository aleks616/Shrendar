package com.example.client.band

import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlinx.serialization.Serializable

@ExperimentalJsExport
@JsExport
@Serializable
data class Band(
    val id:Int=0,
    val name:String?=null,
    val formedYear:Int?=null,
    val disbandedYear:Int?=null,
    val status:String?=null,
    val country:Int?=null,
    val description:String?=null,
    val imageUrl:String?=null,
    val averageGenre:String?=null,
)