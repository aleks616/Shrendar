package com.example.client.band.screens

import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.client.AppTheme
import com.example.client.LocalText
import com.example.client.artist.ArtistMemberAddDto
import com.example.client.band.ArtistBandAddDto
import com.example.client.band.BandClient
import com.example.client.band.BandWikiDto
import com.example.client.band.components.ArtistPicker
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.js.ExperimentalJsExport

data class MemberPreview(
    val artistId:Long,
    val name:String,
    val nickname:String,
    val joinedYear:Int,
    val leftYear:Int?,
    val role:String
)

@OptIn(ExperimentalJsExport::class)
@Destination<RootGraph>
@Composable
fun BandMembersAddView(
    navigator:DestinationsNavigator,
    bandId:Int
) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var band by remember {mutableStateOf<BandWikiDto?>(null)}
    var selectedArtist by remember {mutableStateOf<ArtistMemberAddDto?>(null)}
    var nickname by remember {mutableStateOf("")}
    var joinedYear by remember {mutableStateOf<Int?>(null)}
    var leftYear by remember {mutableStateOf<Int?>(null)}
    var role by remember {mutableStateOf("")}
    var members by remember {mutableStateOf<List<MemberPreview>>(emptyList())}
    var isDuplicate by remember {mutableStateOf(false)}
    var resultText by remember {mutableStateOf("")}

    val currentYear=LocalDate.now().year

    val joinedYearPlaceholder=band?.formedYear?.toString()?:""

    val leftYearPlaceholder=joinedYear?.toString()?:""

    val memberColumns=listOf("name","nickname","joined","left","role","")

    val joinedYearError:String?=joinedYear?.let {joinedYear->
        if(joinedYear>currentYear) {
            return@let stringResource(LocalText().getStringResource("joined_future"))
        }
        val formedYear=band?.formedYear
        if(formedYear!=null&&joinedYear<formedYear) {
            return@let "Band can't be joined before it was formed"
        }
        val disbandedYear=band?.disbandedYear
        if(disbandedYear!=null&&joinedYear>disbandedYear) {
            return@let "Band can't be joined after it was disbanded"
        }
        val birthYear=selectedArtist?.birthYear
        if(birthYear!=null&&joinedYear-birthYear<10) {
            return@let stringResource(LocalText().getStringResource("artist_too_young_joining"))
        }
        val deathYear=selectedArtist?.deathYear
        if(deathYear!=null&&joinedYear>deathYear) {
            return@let stringResource(LocalText().getStringResource("artist_dead_joining"))
        }
        null
    }

    val leftYearError:String?=leftYear?.let {leftYear->
        if(leftYear>currentYear) {
            return@let stringResource(LocalText().getStringResource("left_future"))
        }
        val joinedYear=joinedYear
        if(joinedYear!=null&&leftYear<joinedYear) {
            return@let stringResource(LocalText().getStringResource("left_before_joined"))
        }
        val deathYear=selectedArtist?.deathYear
        if(deathYear!=null&&leftYear>deathYear) {
            return@let stringResource(LocalText().getStringResource("artist_leave_when_dead"))
        }
        null
    }

    val canAddToPreview=selectedArtist!=null&&
            joinedYear!=null&&
            joinedYearError==null&&
            leftYearError==null&&
            role.trim().isNotEmpty()&&
            role.length<=20

    LaunchedEffect(bandId) {
        val token=context.getSharedPreferences("authToken",Context.MODE_PRIVATE)
            .getString("authToken",null)
        try {
            band=BandClient.getBandWikiPageDataById(bandId,token)
        }
        catch(_:Exception) {
            coroutineContext.ensureActive()
        }
    }

    fun addMemberToPreview() {
        val selectedArtist=selectedArtist?:return
        val joinedYear=joinedYear?:return

        val member=MemberPreview(
            artistId=selectedArtist.id,
            name=selectedArtist.name?:"",
            nickname=nickname,
            joinedYear=joinedYear,
            leftYear=leftYear,
            role=role
        )

        isDuplicate=members.any {
            it.artistId==member.artistId&&
                    it.role==member.role&&
                    (it.joinedYear==member.joinedYear||it.leftYear==member.leftYear)
        }
        if(isDuplicate) return

        members=members+member
    }

    fun removeMember(member:MemberPreview) {
        members=members.filter {it!=member}
    }

    fun submit() {
        val token=context.getSharedPreferences("authToken",Context.MODE_PRIVATE)
            .getString("authToken",null)?:""

        scope.launch {
            try {
                val data:List<ArtistBandAddDto> =members.map {member->
                    ArtistBandAddDto(
                        id=null,
                        bandId=bandId,
                        artistId=member.artistId,
                        nickname=member.nickname,
                        role=member.role,
                        joinedYear=member.joinedYear,
                        leftYear=member.leftYear
                    )
                }
                resultText=BandClient.addBandMembers(members=data,token=token)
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
                Column(
                    modifier=Modifier.fillMaxWidth(),
                    horizontalAlignment=Alignment.CenterHorizontally,
                    verticalArrangement=Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text=stringResource(LocalText().getStringResource("add_members")),
                        fontSize=28.sp,
                        fontWeight=FontWeight.Bold,
                        textAlign=TextAlign.Center
                    )

                    band?.country?.let {country->
                        Text(
                            text="${stringResource(LocalText().getStringResource("adding_to"))} ${band?.name?:""} (${
                                stringResource(LocalText().getStringResource(country))
                            })",
                            fontSize=16.sp,
                            color=MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                ArtistPicker(
                    navigator=navigator,
                    selectedArtist=selectedArtist,
                    onSelectedArtistChange={selectedArtist=it}
                )

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("nickname")))
                    TextField(
                        value=nickname,
                        onValueChange={nickname=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("nickname")))},
                        modifier=Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("joined_year")))
                    TextField(
                        value=joinedYear?.toString()?:"",
                        onValueChange={value->joinedYear=value.filter {it.isDigit()}.toIntOrNull()},
                        placeholder={Text(joinedYearPlaceholder)},
                        modifier=Modifier.fillMaxWidth(),
                        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number)
                    )
                    if(joinedYearError!=null) {
                        Text(
                            text=joinedYearError,
                            fontSize=16.sp,
                            color=MaterialTheme.colorScheme.error
                        )
                    }
                }

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("left_year")))
                    TextField(
                        value=leftYear?.toString()?:"",
                        onValueChange={value->leftYear=value.filter {it.isDigit()}.toIntOrNull()},
                        placeholder={Text(leftYearPlaceholder)},
                        modifier=Modifier.fillMaxWidth(),
                        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number)
                    )
                    if(leftYearError!=null) {
                        Text(
                            text=leftYearError,
                            fontSize=16.sp,
                            color=MaterialTheme.colorScheme.error
                        )
                    }
                }

                Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Text(text=stringResource(LocalText().getStringResource("role")))
                    TextField(
                        value=role,
                        onValueChange={role=it},
                        placeholder={Text(stringResource(LocalText().getStringResource("role")))},
                        modifier=Modifier.fillMaxWidth()
                    )
                    if(role.length>20) {
                        Text(
                            text=stringResource(LocalText().getStringResource("role_too_long")),
                            fontSize=16.sp,
                            color=MaterialTheme.colorScheme.error
                        )
                    }
                }

                Column(
                    modifier=Modifier.fillMaxWidth(),
                    horizontalAlignment=Alignment.CenterHorizontally
                ) {
                    if(isDuplicate) {
                        Text(
                            text="duplicate error, entry not added",
                            fontSize=16.sp,
                            color=MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick={addMemberToPreview()},
                        enabled=canAddToPreview
                    ) {
                        Text(
                            text=stringResource(LocalText().getStringResource("add_to_preview")),
                            modifier=Modifier.width(140.dp),
                            textAlign=TextAlign.Center
                        )
                    }
                }

                if(members.isNotEmpty()) {
                    Surface(
                        modifier=Modifier.fillMaxWidth(),
                        shape=RoundedCornerShape(16.dp),
                        color=MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier=Modifier.horizontalScroll(rememberScrollState())) {
                            Row(
                                modifier=Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                memberColumns.forEachIndexed {index,title->
                                    Text(
                                        modifier=Modifier
                                            .width(if(index==memberColumns.lastIndex) 56.dp else 100.dp)
                                            .padding(horizontal=8.dp,vertical=12.dp),
                                        text=title,
                                        color=MaterialTheme.colorScheme.onSurfaceVariant,
                                        style=MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            members.forEach {member->
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    memberColumns.forEachIndexed {index,_->
                                        Box(
                                            modifier=Modifier
                                                .width(if(index==memberColumns.lastIndex) 56.dp else 100.dp)
                                                .padding(horizontal=8.dp,vertical=12.dp)
                                        ) {
                                            if(index==memberColumns.lastIndex) {
                                                IconButton(onClick={removeMember(member)}) {
                                                    Icon(
                                                        imageVector=Icons.Default.Delete,
                                                        contentDescription="delete"
                                                    )
                                                }
                                            }
                                            else {
                                                Text(
                                                    text=when(index) {
                                                        0->member.name
                                                        1->member.nickname
                                                        2->member.joinedYear.toString()
                                                        3->member.leftYear?.toString()?:"-"
                                                        else->member.role
                                                    },
                                                    fontSize=18.sp
                                                )
                                            }
                                        }
                                    }
                                }
                                Divider()
                            }
                        }
                    }
                }

                Column(
                    modifier=Modifier
                        .fillMaxWidth()
                        .padding(bottom=8.dp),
                    verticalArrangement=Arrangement.spacedBy(4.dp),
                    horizontalAlignment=Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick={submit()},
                        enabled=members.isNotEmpty()
                    ) {
                        Text(
                            text=stringResource(LocalText().getStringResource("add_all")),
                            modifier=Modifier.width(140.dp),
                            textAlign=TextAlign.Center
                        )
                    }

                    if(resultText.isNotEmpty()) {
                        Text(text=stringResource(LocalText().getStringResource(resultText)))
                    }
                }
            }
        }
    }
}
