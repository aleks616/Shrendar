package com.example.client.album

import kotlinx.serialization.Serializable
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@ExperimentalJsExport
@JsExport
@Serializable
data class Genre(
    val id:Int=0,
    val name:String?=null,
    val properties:String?=null
)