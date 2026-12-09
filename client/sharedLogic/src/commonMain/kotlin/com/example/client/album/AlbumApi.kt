package com.example.client.album

import com.example.client.BASE_URL
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

@OptIn(ExperimentalJsExport::class)
class AlbumApi private constructor(
    private val baseUrl:String,
    private val client:HttpClient
) {
    constructor():this(BASE_URL,createHttpClient())
    internal constructor(testClient:HttpClient):this(BASE_URL,testClient)


    suspend fun getAlbum(id:Long):Album{
        try {
            val response:Album=client.get("$BASE_URL/album/id/$id") {
            }.body()
            return response
        }
        catch(e:ClientRequestException) {
            if(e.response.status.value==404) throw Exception("not_found")
            else throw Exception(e.response.bodyAsText())
        }
    }
    suspend fun getAlbumWikiPageData(id:Long):AlbumWikiDto {
        try {
            val response:AlbumWikiDto=client.get("$BASE_URL/album/wiki/$id") {
            }.body()
            return response
        }
        catch(e:ClientRequestException) {
            if(e.response.status.value==404) throw Exception("not_found")
            else throw Exception(e.response.bodyAsText())
        }
    }

    suspend fun addAlbum(album:AlbumAddDto,token:String):String {
        return try {
            client.post("$BASE_URL/album/add") {
                contentType(ContentType.Application.Json)
                header("Authorization","Bearer $token")
                setBody(album)
            }.body()
        }
        catch(e:ClientRequestException) {
            e.response.bodyAsText()
        }
    }

    suspend fun editAlbum(album:AlbumAddDto,token:String):String {
        return try {
            client.put("$BASE_URL/album/edit") {
                contentType(ContentType.Application.Json)
                header("Authorization","Bearer $token")
                setBody(album)
            }.body()
        }
        catch(e:ClientRequestException) {
            e.response.bodyAsText()
        }
    }

    companion object {
        private fun createHttpClient()=HttpClient {
            expectSuccess=true
            install(DefaultRequest) {
                header("skip_zrok_interstitial","1")
            }
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys=true
                })
            }
        }
    }
}

@OptIn(ExperimentalJsExport::class)
@JsExport
object AlbumClient {
    suspend fun getAlbum(id:Long):Album=AlbumApi().getAlbum(id)
    suspend fun getAlbumWikiPageData(id:Long):AlbumWikiDto=AlbumApi().getAlbumWikiPageData(id)
    suspend fun addAlbum(album:AlbumAddDto,token:String):String=AlbumApi().addAlbum(album,token)
    suspend fun editAlbum(album:AlbumAddDto,token:String):String=AlbumApi().editAlbum(album,token)
}