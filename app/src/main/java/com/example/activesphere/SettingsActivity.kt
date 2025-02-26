package com.example.activesphere

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.activesphere.ExerciseDataActivity.Companion.healthConnectSettings
import com.example.activesphere.ui.theme.ActiveSphereTheme

const val DEFAULT_MINIMUM_TEXT_LINE = 3

class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                Scaffold (
                    content = { padding ->
                        Column (
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 20.dp)
                        ) {
                            Text(
                                text = "Settings",
                                textAlign = TextAlign.Center,
                                color = Color.Red,
                                fontSize = 45.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 30.dp, horizontal = 40.dp)
                            )

                            val context = LocalContext.current

                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                                onClick = {
                                    healthConnectSettings(context)
                                }) {
                                Text(
                                    text = "Open Health Connect to manage data and permissions",
                                    color = Color.Black
                                )
                            }

                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                                onClick = {
                                    val intent = Intent(context, PrivacyActivity::class.java)
                                    intent.putExtra("displaySettingsPage",true)
                                    startActivity(intent)
                                }) {
                                Text(
                                    text = "View privacy policy",
                                    color = Color.Black
                                )
                            }

                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
                                onClick = {
                                    val intent = Intent(context, HealthAndSafetyActivity::class.java)
                                    intent.putExtra("displaySettingsPage",true)
                                    startActivity(intent)
                                }) {
                                Text(
                                    text = "View health and safety notice",
                                    color = Color.Black
                                )
                            }

                            AboutTheAppText(
                                fontSize = 12.sp,
                                text = getString(R.string.about_the_app),
                                modifier = Modifier.padding(padding)
                            )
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

    @Composable
    fun AboutTheAppText(
        modifier: Modifier = Modifier,
        textModifier: Modifier = Modifier,
        style: TextStyle = LocalTextStyle.current,
        fontStyle: FontStyle? = null,
        text: String,
        collapsedMaxLine: Int = DEFAULT_MINIMUM_TEXT_LINE,
        showMoreText: String = "... Show More",
        showMoreStyle: SpanStyle = SpanStyle(fontWeight = FontWeight.W500),
        showLessText: String = " Show Less",
        showLessStyle: SpanStyle = showMoreStyle,
        textAlign: TextAlign? = null,
        fontSize: TextUnit
    )
    {
        // State variables to track the expanded state, clickable state, and last character index.
        var isExpanded by remember { mutableStateOf(false) }
        var clickable by remember { mutableStateOf(false) }
        var lastCharIndex by remember { mutableStateOf(0) }

        // Box composable containing the Text composable.
        Box(modifier = Modifier
            .clickable(clickable) {
                isExpanded = !isExpanded
            }
            .then(modifier)
        ) {
            // Text composable with buildAnnotatedString to handle "Show More" and "Show Less" buttons.
            Text(
                modifier = textModifier
                    .fillMaxWidth()
                    .animateContentSize(),
                text = buildAnnotatedString {
                    if (clickable) {
                        if (isExpanded) {
                            // Display the full text and "Show Less" button when expanded.
                            append(text)
                            withStyle(style = showLessStyle) { append(showLessText) }
                        } else {
                            // Display truncated text and "Show More" button when collapsed.
                            val adjustText = text.substring(startIndex = 0, endIndex = lastCharIndex)
                                .dropLast(showMoreText.length)
                                .dropLastWhile { Character.isWhitespace(it) || it == '.' }
                            append(adjustText)
                            withStyle(style = showMoreStyle) { append(showMoreText) }
                        }
                    } else {
                        // Display the full text when not clickable.
                        append(text)
                    }
                },
                // Set max lines based on the expanded state.
                maxLines = if (isExpanded) Int.MAX_VALUE else collapsedMaxLine,
                fontStyle = fontStyle,
                // Callback to determine visual overflow and enable click ability.
                onTextLayout = { textLayoutResult ->
                    if (!isExpanded && textLayoutResult.hasVisualOverflow) {
                        clickable = true
                        lastCharIndex = textLayoutResult.getLineEnd(collapsedMaxLine - 1)
                    }
                },
                style = style,
                textAlign = textAlign,
                fontSize = fontSize
            )
        }
    }
}