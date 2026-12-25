package com.example.remotedummy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NeonGreen = Color(0xFF39FF14)
private val LogGreen = Color(0xFFB6FF9E)
private val LogBackground = Color(0xFF010601)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color.Black,
                    surface = Color.Black,
                    primary = Color.White
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
                    RemoteScreen()
                }
            }
        }
    }
}

@Composable
fun RemoteScreen() {
    var p1On by remember { mutableStateOf(false) }
    val log = remember { mutableStateListOf<String>() }
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    val logScroll = rememberScrollState()

    fun stamp(message: String) {
        log.add("[${timeFormat.format(Date())}] $message")
    }

    fun press(n: Int) {
        if (n == 1) {
            p1On = !p1On
            stamp("INFO  Button 1 pressed: ${if (p1On) "ON" else "OFF"}")
        } else {
            stamp("INFO  Button $n pressed")
        }
    }

    LaunchedEffect(Unit) {
        stamp("INFO  Session started")
    }

    LaunchedEffect(log.size) {
        logScroll.animateScrollTo(logScroll.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Log activity
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .border(2.dp, NeonGreen, RoundedCornerShape(0.dp))
                .background(LogBackground)
                .padding(12.dp)
                .verticalScroll(logScroll)
        ) {
            Text(
                text = log.joinToString("\n"),
                color = LogGreen,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        // Grid tombol 2 x 5
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            (1..10).chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { n ->
                        NeonButton(
                            label = n.toString(),
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        ) {
                            press(n)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NeonButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .border(3.dp, NeonGreen, shape)
            .background(if (pressed) NeonGreen else Color.Black)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (pressed) Color.Black else NeonGreen,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp
        )
    }
}
