package com.qadrdevs.numbertilemerge_2048challenge

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // --- Matched Color Palette ---
    val backgroundColor = Color(0xFF1A1A2E) // --body-bg
    val titleColor = Color(0xFFFFFFFF)      // --text-dark
    val subtitleColor = Color(0xFF78E08F)   // Subtitle Green
    val playButtonColor = Color(0xFF0FBCF9) // New Game Blue
    val secondaryBtnColor = Color(0xFF576574) // Undo/Slate Gray

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Game Title
            Text(
                text = "2048",
                fontSize = 100.sp,
                fontWeight = FontWeight.Black,
                color = titleColor
            )

            Text(
                text = "CHALLENGE",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                color = subtitleColor // Updated to the green used in the game header
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Play Button (Primary Action)
            Button(
                onClick = {
                    context.startActivity(Intent(context, Game::class.java))
                },
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(64.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = playButtonColor)
            ) {
                Text(
                    text = "PLAY",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // How to Play Button (Secondary Action)
            Button(
                onClick = {
                    context.startActivity(Intent(context, HowToPlayActivity::class.java))
                },
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(64.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = secondaryBtnColor)
            ) {
                Text(
                    text = "HOW TO PLAY",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Minor footer text
            Text(
                text = "Merge the tiles to win!",
                fontSize = 14.sp,
                color = titleColor.copy(alpha = 0.5f)
            )
        }
    }
}