package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.SoundEffects
import com.example.game.model.Player
import com.example.game.model.TrainMap
import com.example.ui.components.TrainMapView
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.MutedViolet
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitRelicGold

@Composable
fun PrivacyScreen(
  nextPlayer: Player,
  trainMap: TrainMap,
  recentLog: String?,
  onConfirmReady: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            CharcoalDark,
            ForestGreenDeep,
            CharcoalDark
          )
        )
      )
      .padding(20.dp)
      .testTag("privacy_handover_screen")
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Public railway map on top
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Confidential",
            tint = MutedViolet,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "PASSENGER PRIVACY HANDOVER",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MutedViolet,
            letterSpacing = 1.sp
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Public train map
        TrainMapView(trainMap = trainMap)

        if (recentLog != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Recent action: $recentLog",
            fontSize = 11.sp,
            color = PaleMoonlight.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
          )
        }
      }

      // Center Passenger Handover Notice
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(CharcoalCard)
          .border(2.dp, SpectralCyan.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape)
              .background(ForestGreenDark)
              .border(2.dp, SpectralCyan, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(text = nextPlayer.avatar.emoji, fontSize = 36.sp)
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "PASS DEVICE TO",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = SuitRelicGold,
            letterSpacing = 2.sp
          )

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = nextPlayer.name,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PaleMoonlight
          )

          Text(
            text = nextPlayer.avatar.title,
            fontSize = 13.sp,
            color = SpectralCyan
          )

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Keep your secret mission and hand shielded from fellow passengers.",
            fontSize = 11.sp,
            color = PaleMoonlight.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
          )
        }
      }

      // Bottom Confirm Ready Button
      Button(
        onClick = {
          SoundEffects.play(SoundEffects.SoundType.CARD_PLAY)
          onConfirmReady()
        },
        colors = ButtonDefaults.buttonColors(containerColor = SpectralCyan),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("reveal_hand_button")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Visibility,
            contentDescription = "Reveal",
            tint = ForestGreenDeep,
            modifier = Modifier.size(24.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "I AM ${nextPlayer.name.uppercase()} — REVEAL HAND",
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreenDeep
          )
        }
      }
    }
  }
}
