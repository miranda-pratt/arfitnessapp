package com.activesphere.app.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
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
import com.activesphere.app.healthConnect.ExerciseDataActivity.Companion.healthConnectSettings
import com.activesphere.app.welcomeSequence.HealthAndSafetyActivity
import com.activesphere.app.ui.Navbar
import com.activesphere.app.welcomeSequence.PrivacyActivity
import com.activesphere.app.R
import com.activesphere.app.ui.theme.ActiveSphereTheme

// Constant value of minimum lines of expandable text
const val DEFAULT_MINIMUM_TEXT_LINE = 4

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
                                .verticalScroll(rememberScrollState())
                        ) {
                            // Title text
                            Text(
                                text = "Settings",
                                textAlign = TextAlign.Center,
                                color = Color.Red,
                                fontSize = 45.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 20.dp)
                                    .align(Alignment.CenterHorizontally)
                            )

                            val context = LocalContext.current

                            // Button to open Health Connect in settings
                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(
                                    R.color.Orange)),
                                // On click call method for code to open Health Connect
                                onClick = {
                                    healthConnectSettings(context)
                                }) {
                                // Button text
                                Text(
                                    text = "Open Health Connect to manage data and permissions",
                                    color = Color.Black
                                )
                            }

                            // Display settings page button
                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(
                                    R.color.Orange)),
                                // Onclick create intent to display privacy notice
                                // Use put extra to set displaySettingsPage to true to return back to settings instead of the welcome sequence [101]
                                onClick = {
                                    val intent = Intent(context, PrivacyActivity::class.java)
                                    intent.putExtra("displaySettingsPage",true)
                                    startActivity(intent)
                                }) {
                                // Button text
                                Text(
                                    text = "View privacy notice",
                                    color = Color.Black
                                )
                            }

                            // Button to display health and safety notice
                            Button(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 5.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colorResource(
                                    R.color.Orange)),
                                // Onclick create intent to display health and safety notice
                                // Use put extra to set displaySettingsPage to true to return back to settings instead of the welcome sequence [101]
                                onClick = {
                                    val intent = Intent(context, HealthAndSafetyActivity::class.java)
                                    intent.putExtra("displaySettingsPage",true)
                                    startActivity(intent)
                                }) {
                                // Button text
                                Text(
                                    text = "View health and safety notice",
                                    color = Color.Black
                                )
                            }

                            // Use expandable Text composable to display about the app info
                            ExpandableText(
                                fontSize = 14.sp,
                                headerText = "About the app",
                                bodyText = getString(R.string.about_the_app),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 25.dp)
                            )

                            // Use expandable Text composable to display about app acknowledgements
                            ExpandableText(
                                fontSize = 14.sp,
                                headerText = "Acknowledgements",
                                bodyText = getString(R.string.acknowledgements),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 25.dp)
                            )
                        }
                    },
                    bottomBar = {
                        val navbar = Navbar(modifier = Modifier)
                        navbar.CreateNavbar()
                    }
                )
            }
        }
    }

    /**
     * Expandable text to use a dropdown arrow to toggle between showing less and more text
     * Inspired by [110]
     *
     * Most parameters are optional except headerText, bodyText and fontSize - rest are initialised here
     * @param modifier (optional)
     * @param textModifier (optional)
     * @param style (optional)
     * @param fontStyle (optional)
     * @param headerText (compulsory)
     * @param bodyText (compulsory)
     * @param collapsedMaxLine (optional)
     * @param showMoreText (optional)
     * @param showMoreStyle (optional)
     * @param showLessStyle (optional)
     * @param textAlign (optional)
     * @param fontSize (compulsory)
     */
    @Composable
    fun ExpandableText(
        modifier: Modifier = Modifier,
        textModifier: Modifier = Modifier,
        style: TextStyle = LocalTextStyle.current,
        fontStyle: FontStyle? = null,
        headerText: String,
        bodyText: String,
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
        var lastCharIndex by remember { mutableIntStateOf(0) }
        var angle by remember { mutableFloatStateOf(0f) }

        // Box composable containing the Text composable.
        Box(modifier = Modifier
            .padding(horizontal = 10.dp, vertical =  5.dp)
            .border(color = colorResource(R.color.Orange), width = 3.dp)
            .offset(y = (-5).dp)
            .clickable(clickable) {
                isExpanded = !isExpanded
                angle = (angle + 180) % 360f // [111]
            }
            .then(modifier)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            )
            {
                // Display header text
                Text(
                    text = headerText,
                    modifier = Modifier
                        .offset(y = (-20).dp)
                )

                // Dropdown arrow icon by [63]
                Image(
                    painter = painterResource(id = R.drawable.down_arrow),
                    contentDescription = "Down arrow",
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .height(20.dp)
                        .width(20.dp)
                        .offset(y= (-20).dp)
                        .rotate(angle)
                )
            }

            // Text composable with buildAnnotatedString to handle "Show More" and "Show Less" buttons.
            Text(
                modifier = textModifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .offset(y = 6.dp)
                    .padding(horizontal = 5.dp),
                text = buildAnnotatedString {
                    if (clickable) {
                        // When expanding text display full text and "Show Less" button when expanded.
                        if (isExpanded) {
                            append(bodyText)
                            withStyle(style = showLessStyle) { append(showLessText) }
                        } else {
                            // Display truncated text and "Show More" button when collapsed.
                            val adjustText = bodyText.substring(startIndex = 0, endIndex = lastCharIndex)
                                .dropLast(showMoreText.length)
                                .dropLastWhile { Character.isWhitespace(it) || it == '.' }
                            append(adjustText)
                            withStyle(style = showMoreStyle) { append(showMoreText) }
                        }
                    } else {
                        // Display the full text when not clickable.
                        append(bodyText)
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