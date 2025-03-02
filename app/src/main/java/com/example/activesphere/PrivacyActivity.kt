package com.example.activesphere

import android.content.Intent
import android.content.Intent.getIntent
import android.content.Intent.parseUri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.activesphere.ui.theme.ActiveSphereTheme
import com.google.android.material.internal.ContextUtils.getActivity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TargetViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val displaySettingsPage = savedStateHandle.get<Boolean>("displaySettingsPage") ?: false
}

class PrivacyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveSphereTheme {
                PrivacyScreen()
            }
        }
    }
}

@Composable
fun PrivacyScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    )
    {
        Text (
            text = "Privacy",
            textAlign = TextAlign.Center,
            color = Color.Red,
            fontSize = 45.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 30.dp)
        )
        Text (
            text = context.getString(R.string.privacy_policy)
        )
        PrivacyTable()
        Text (
            text = context.getString(R.string.privacy_policy_2)
        )
        PrivacyButton(modifier = modifier)
    }
}

@Composable
fun PrivacyButton(modifier: Modifier, viewModel: TargetViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val displaySettingsPage = viewModel.displaySettingsPage

    Button(
        onClick = {
            val intent: Intent = if (displaySettingsPage) {
                Intent(context, SettingsActivity::class.java)

            } else {
                Intent(context, HealthAndSafetyActivity::class.java)
            }
            context.startActivity(intent)
        },
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.Orange)),
        modifier = Modifier
            .padding(vertical = 50.dp)
    )
    {
        Text(
            text = "I have read and understood the above",
            color = Color.Black,
        )
    }
}

@Composable
fun PrivacyTable()
{
    // Each cell of a column must have the same weight.
    val column1Weight = .35f 
    val column2Weight = .65f
    Column(
        Modifier
            .padding(10.dp, bottom = 30.dp)
            .fillMaxHeight()) {
        Row(
            Modifier
                .background(colorResource(R.color.Orange))
                .height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_table_header_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_table_header_2), weight = column2Weight)
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_row1_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_row1_2), weight = column2Weight)
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_row2_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_row2_2), weight = column2Weight)
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_row3_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_row3_2), weight = column2Weight)
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_row4_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_row4_2), weight = column2Weight)
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_row5_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_row5_2), weight = column2Weight)
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_row6_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_row6_2), weight = column2Weight)
        }
        Row(Modifier.height(IntrinsicSize.Min)) {
            TableCell(text = LocalContext.current.getString(R.string.privacy_row7_1), weight = column1Weight)
            TableCell(text = LocalContext.current.getString(R.string.privacy_row7_2), weight = column2Weight)
        }
    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    weight: Float
) {
    Text(
        text = text,
        Modifier
            .border(1.dp, Color.Black)
            .weight(weight)
            .padding(8.dp)
            .fillMaxHeight()
    )
}