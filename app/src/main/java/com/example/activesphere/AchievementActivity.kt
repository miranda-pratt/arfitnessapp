package com.example.activesphere

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.getString
import com.example.activesphere.ui.theme.ActiveSphereTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private var achievement1: Achievement? = null
private var achievement2: Achievement? = null
private var achievement3: Achievement? = null
private var achievement4: Achievement? = null
private var achievement5: Achievement? = null
private var achievement6: Achievement? = null

private var achievementsByUnlockStatus : Map<Int, Boolean> = emptyMap()

class AchievementActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold (
                    content = { padding ->
                        Column (
                            modifier = Modifier
                                .padding(padding)
                                .verticalScroll(rememberScrollState())
                        ) {

                            val firebase = Firebase()
                            var loading by remember { mutableStateOf(true)}
                            LaunchedEffect (Unit) {
                                val achievementsMap = firebase.readAchievements()
                                achievementsMap.toSortedMap()

                                achievementsByUnlockStatus = achievementsMap

                                for (key in achievementsByUnlockStatus.keys){
                                    println("Achievement" + key + " : " + achievementsByUnlockStatus[key])
                                }
                                loading = false
                            }

                            if (!loading)
                            {
                                InitialiseAchievements()

                                AchievementScreen()
                            }
                        }
                    },
                    bottomBar = {
                        val navbar = Navbar(modifier = Modifier)
                        navbar.Navbar()
                    }
                )
            }
        }
    }
}

@Composable
fun InitialiseAchievements()
{
    val context = LocalContext.current

    achievement1 = achievementsByUnlockStatus[1]?.let {
        Achievement(
        R.drawable.grey_rocket,
        getString(context, R.string.achievement1AltText),
        getString(context, R.string.achievement1Name),
        getString(context, R.string.achievement1Description),
            it
        )
    }

    achievement2 = achievementsByUnlockStatus[2]?.let {
        Achievement(
        R.drawable.grey_compass,
        getString(context, R.string.achievement2AltText),
        getString(context, R.string.achievement2Name),
        getString(context, R.string.achievement2Description),
            it
        )
    }

    achievement3 = achievementsByUnlockStatus[3]?.let {
        Achievement(
        R.drawable.grey_hiker,
        getString(context, R.string.achievement3AltText),
        getString(context, R.string.achievement3Name),
        getString(context, R.string.achievement3Description),
            it
        )
    }

    achievement4 = achievementsByUnlockStatus[4]?.let {
        Achievement(
        R.drawable.grey_binoculars,
        getString(context, R.string.achievement4AltText),
        getString(context, R.string.achievement4Name),
        getString(context, R.string.achievement4Description),
            it
        )
    }

    achievement5 = achievementsByUnlockStatus[5]?.let {
        Achievement(
        R.drawable.grey_cyclist,
        getString(context, R.string.achievement5AltText),
        getString(context, R.string.achievement5Name),
        getString(context, R.string.achievement5Description),
            it
        )
    }

    achievement6 = achievementsByUnlockStatus[6]?.let {
        Achievement(
        R.drawable.grey_runner,
        getString(context, R.string.achievement6AltText),
        getString(context, R.string.achievement6Name),
        getString(context, R.string.achievement6Description),
            it
        )
    }

    if (achievement1?.getAchieved() == true) {
        achievement1?.setImageID(R.drawable.orange_rocket)
    }

    if (achievement2?.getAchieved() == true) {
        achievement2?.setImageID(R.drawable.orange_compass)
    }

    if (achievement3?.getAchieved() == true) {
        achievement3?.setImageID(R.drawable.orange_hiker)
    }

    if (achievement4?.getAchieved() == true) {
        achievement4?.setImageID(R.drawable.orange_binoculars)
    }

    if (achievement5?.getAchieved() == true) {
        achievement5?.setImageID(R.drawable.orange_cyclist)
    }

    if (achievement6?.getAchieved() == true) {
        achievement6?.setImageID(R.drawable.orange_runner)
    }
}

@Composable
fun AchievementScreen(modifier: Modifier = Modifier) {
    Text(
        text = "Achievements",
        textAlign = TextAlign.Center,
        color = Color.Red,
        fontSize = 45.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(vertical = 20.dp, horizontal = 40.dp)
    )

    Row (
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            achievement1?.let { AchievementImage(modifier = modifier, it.getImageId(), it.getImageAltText()) }
            achievement1?.let { Text (text = it.getTitle()) }
            achievement1?.let { Text (text = it.getDescription()) }
        }
        Spacer(modifier = Modifier.weight(1f))
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            achievement2?.let { AchievementImage(modifier = modifier, it.getImageId(), it.getImageAltText()) }
            achievement2?.let { Text (text = it.getTitle()) }
            achievement2?.let { Text (text = it.getDescription()) }
        }
    }


    Row (
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            achievement3?.let { AchievementImage(modifier = modifier, it.getImageId(), it.getImageAltText()) }
            achievement3?.let { Text (text = it.getTitle()) }
            achievement3?.let { Text (text = it.getDescription()) }
        }
        Spacer(modifier = Modifier.weight(1f))
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            achievement4?.let { AchievementImage(modifier = modifier.offset(x= -(20).dp), it.getImageId(), it.getImageAltText()) }
            achievement4?.let { Text (text = it.getTitle(), modifier = modifier.offset(x = (-20).dp)) }
            achievement4?.let { Text (text = it.getDescription(), modifier = modifier.offset(x = (-20).dp)) }
        }
    }

    Row (
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            achievement5?.let { AchievementImage(modifier = modifier, it.getImageId(), it.getImageAltText()) }
            achievement5?.let { Text (text = it.getTitle()) }
            achievement5?.let { Text (text = it.getDescription()) }
        }
        Spacer(modifier = Modifier.weight(1f))
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            achievement6?.let { AchievementImage(modifier = modifier.offset(x= -(35).dp), it.getImageId(), it.getImageAltText()) }
            achievement6?.let { Text (text = it.getTitle(), modifier = modifier.offset(x = (-35).dp)) }
            achievement6?.let { Text (text = it.getDescription(), modifier = modifier.offset(x = (-35).dp)) }
        }
    }
}

@Composable
fun AchievementImage(modifier: Modifier, image : Int, altText: String) {
    Image (
        painter = painterResource(id = image),
        contentDescription = altText,
        modifier = modifier
            .height(100.dp)
            .width(100.dp)
    )
}