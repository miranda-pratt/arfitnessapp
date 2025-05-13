package com.activesphere.app.ui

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
import com.activesphere.app.healthConnect.ExerciseDataActivity
import com.activesphere.app.healthConnect.HomeActivity
import com.activesphere.app.R
import com.activesphere.app.achievements.AchievementActivity
import com.activesphere.app.ar.BalloonPoppingInstructionActivity
import com.activesphere.app.settings.SettingsActivity

class Navbar (val modifier: Modifier) {

    /**
     * Composable method to create the navbar shared across all the activities in the app
     */
    @Composable
    fun CreateNavbar() {
        val context = LocalContext.current

        // Set as a bottom navigation for the navbar
        BottomNavigation(
            backgroundColor = Color.Companion.White,
            contentColor = colorResource(R.color.Orange),
            modifier = Modifier.Companion
                .offset(y = (-50).dp)
        ) {
            // Each icon is a bottomNavigationItem
            // Home icon
            BottomNavigationItem(
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.home),
                        contentDescription = "Home",
                        modifier = Modifier.Companion
                            .height(30.dp)
                            .width(30.dp)
                    )
                },
                selected = false,
                // On click go to home page
                onClick = {
                    val intent = Intent(context, HomeActivity::class.java)
                    context.startActivity(intent)
                }
            )
            // AR Game icon
            BottomNavigationItem(
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ar),
                        contentDescription = "AR Fitness Games",
                        modifier = Modifier.Companion
                            .height(30.dp)
                            .width(30.dp)
                    )
                },
                selected = false,
                // On click start balloon popping instruction activity
                onClick = {
                    val intent = Intent(context, BalloonPoppingInstructionActivity::class.java)
                    context.startActivity(intent)
                }
            )
            // Exercise data icon
            BottomNavigationItem(
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.run),
                        contentDescription = "Exercise Data",
                        modifier = Modifier.Companion
                            .height(30.dp)
                            .width(30.dp)
                    )
                },
                selected = false,
                // On click start exercise data page
                onClick = {
                    val intent = Intent(context, ExerciseDataActivity::class.java)
                    context.startActivity(intent)
                }
            )
            // Achievements icon
            BottomNavigationItem(
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.trophy),
                        contentDescription = "Achievements",
                        modifier = Modifier.Companion
                            .height(30.dp)
                            .width(30.dp)
                    )
                },
                selected = false,
                // On click open achievements page
                onClick = {
                    val intent = Intent(context, AchievementActivity::class.java)
                    context.startActivity(intent)
                }
            )
            // Settings icon
            BottomNavigationItem(
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.settings),
                        contentDescription = "Settings",
                        modifier = Modifier.Companion
                            .height(30.dp)
                            .width(30.dp)
                    )
                },
                selected = false,
                // On click open settings page
                onClick = {
                    val intent = Intent(context, SettingsActivity::class.java)
                    context.startActivity(intent)
                }
            )
        }
    }
}