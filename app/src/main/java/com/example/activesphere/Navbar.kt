package com.example.activesphere

import android.content.Intent
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

class Navbar (val modifier: Modifier) {

    @Composable
    fun CreateNavbar() {
        val context = LocalContext.current
        BottomNavigation (
            backgroundColor = Color.White,
            contentColor = colorResource(R.color.Orange),
            modifier = Modifier
                .offset(y = (-50).dp)
        ) {
            BottomNavigationItem (
                icon = {
                    Icon (
                        painter = painterResource(id = R.drawable.home),
                        contentDescription = "Home",
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp)
                    ) },
                selected = false,
                onClick = {
                    val intent = Intent(context, HomeActivity::class.java)
                    context.startActivity(intent)
                }
            )
            BottomNavigationItem (
                icon = {
                    Icon (
                        painter = painterResource(id = R.drawable.ar),
                        contentDescription = "AR Fitness Games",
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp)
                    ) },
                selected = false,
                onClick = {
                    val intent = Intent(context, BalloonPoppingInstructionActivity::class.java)
                    context.startActivity(intent)
                }
            )
            BottomNavigationItem (
                icon = {
                    Icon (
                        painter = painterResource(id = R.drawable.run),
                        contentDescription = "Exercise Data",
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp)
                    ) },
                selected = false,
                onClick = {
                    val intent = Intent(context, ExerciseDataActivity::class.java)
                    context.startActivity(intent)
                }
            )
            BottomNavigationItem (
                icon = {
                    Icon (
                        painter = painterResource(id = R.drawable.trophy),
                        contentDescription = "Achievements",
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp)
                    ) },
                selected = false,
                onClick = {
                    val intent = Intent(context, AchievementActivity::class.java)
                    context.startActivity(intent)
                }
            )
            BottomNavigationItem (
                icon = {
                    Icon (
                        painter = painterResource(id = R.drawable.settings),
                        contentDescription = "Settings",
                        modifier = Modifier
                            .height(30.dp)
                            .width(30.dp)
                    ) },
                selected = false,
                onClick = {
                    val intent = Intent(context, SettingsActivity::class.java)
                    context.startActivity(intent)
                }
            )
        }
    }
}