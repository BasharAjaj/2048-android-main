package com.qadrdevs.numbertilemerge_2048challenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class HowToPlayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                HowToPlayContent(onBack = { finish() })
            }
        }
    }
}

@Composable
fun HowToPlayContent(onBack: () -> Unit) {
    // Matched to CSS --body-bg (#1a1a2e)
    val bgColor = Color(0xFF1A1A2E)
    // Matched to CSS --text-dark (#FFFFFF)
    val textColor = Color(0xFFFFFFFF)
    // Matched to CSS --subtitle color (#78E08F) for emphasis
    val accentGreen = Color(0xFF78E08F)

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // --- Pinned Header ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onBack() },
                tint = textColor
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Instructions",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }

        // --- Scrollable Body ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState)
        ) {
            InstructionItem("1", "Swipe to Move", "Swipe up, down, left, or right to move all tiles.", accentGreen, textColor)
            InstructionItem("2", "Merge Numbers", "When two tiles with the same number touch, they merge into one!", accentGreen, textColor)
            InstructionItem("3", "Win the Game", "Keep merging until you create a tile with 2048!", accentGreen, textColor)

            Spacer(modifier = Modifier.height(32.dp))

            // Tip Box - Matched to CSS Score Box/Indigo color (#3D3D5C)
            Surface(
                color = Color(0xFF3D3D5C),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4B4B75)) // Matching score-box border
            ) {
                Text(
                    text = "Pro Tip: Try to keep your largest tile in one of the corners!",
                    modifier = Modifier.padding(16.dp),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun InstructionItem(number: String, title: String, description: String, numberColor: Color, textColor: Color) {
    Row(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            text = "$number.",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = numberColor // Using the vibrant green for numbers
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = description,
                fontSize = 15.sp,
                color = textColor.copy(alpha = 0.7f) // Slightly faded for description
            )
        }
    }
}