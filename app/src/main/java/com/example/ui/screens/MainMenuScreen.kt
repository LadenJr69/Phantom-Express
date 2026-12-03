package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.engine.SoundEffects
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.MoonlightDim
import com.example.ui.theme.MutedViolet
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitRelicGold

@Composable
fun MainMenuScreen(
  onQuickMatch: () -> Unit,
  onOpenLobby: () -> Unit,
  onOpenRules: () -> Unit
) {
  var isSoundOn by remember { mutableStateOf(SoundEffects.isSoundEnabled) }
  val scrollState = rememberScrollState()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CharcoalDark)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Hero Header Banner
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, CharcoalCardBorder, RoundedCornerShape(16.dp))
        ) {
          Image(
            painter = painterResource(id = R.drawable.phantom_express_banner_1792762118091),
            contentDescription = "Phantom Express Train",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )

          // Dark atmospheric vignette overlay
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    Color.Transparent,
                    CharcoalDark.copy(alpha = 0.85f)
                  )
                )
              )
          )

          // Overlay Title
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(12.dp)
          ) {
            Text(
              text = "LAST STOP",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 2.sp,
              color = SuitRelicGold
            )
            Text(
              text = "PHANTOM EXPRESS",
              fontSize = 24.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 1.sp,
              color = SpectralCyan
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "Every passenger has a secret.",
          fontSize = 13.sp,
          color = PaleMoonlight.copy(alpha = 0.8f),
          fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Main Navigation Action Buttons
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Quick Match (Solo vs 2 Bots)
        Button(
          onClick = {
            SoundEffects.play(SoundEffects.SoundType.WHISTLE)
            onQuickMatch()
          },
          colors = ButtonDefaults.buttonColors(containerColor = SpectralCyan),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("quick_match_button")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Quick Match",
              tint = ForestGreenDeep,
              modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "QUICK EXPEDITION",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ForestGreenDeep
              )
              Text(
                text = "Solo Passenger vs 2 Spectral Bots",
                fontSize = 10.sp,
                color = ForestGreenDark
              )
            }
          }
        }

        // Custom Lobby (2-8 Players: Pass-and-Play + AI)
        Button(
          onClick = {
            SoundEffects.play(SoundEffects.SoundType.CARD_PLAY)
            onOpenLobby()
          },
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark),
          border = androidx.compose.foundation.BorderStroke(1.dp, SpectralCyan.copy(alpha = 0.7f)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("custom_lobby_button")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "👥", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "PASSENGER LOBBY",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PaleMoonlight
              )
              Text(
                text = "2–8 Players • Pass-and-Play & Custom Bots",
                fontSize = 10.sp,
                color = SpectralCyan
              )
            }
          }
        }

        // Rules Guide & Card Encyclopedia
        OutlinedButton(
          onClick = {
            SoundEffects.play(SoundEffects.SoundType.CARD_PLAY)
            onOpenRules()
          },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = PaleMoonlight),
          border = androidx.compose.foundation.BorderStroke(1.dp, CharcoalCardBorder),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("rules_guide_button")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = "Rules",
              tint = MutedViolet,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "FIELD GUIDE & CARD ENCYCLOPEDIA",
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = PaleMoonlight
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Bottom Settings & Info Footer
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(CharcoalCard)
          .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
          .padding(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.VolumeUp,
              contentDescription = "Sound",
              tint = if (isSoundOn) SpectralCyan else MoonlightDim,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Spectral Sound Effects",
              fontSize = 12.sp,
              color = PaleMoonlight
            )
          }

          Switch(
            checked = isSoundOn,
            onCheckedChange = {
              isSoundOn = it
              SoundEffects.isSoundEnabled = it
              if (it) SoundEffects.play(SoundEffects.SoundType.CARD_PLAY)
            },
            colors = SwitchDefaults.colors(
              checkedThumbColor = ForestGreenDeep,
              checkedTrackColor = SpectralCyan,
              uncheckedThumbColor = Color.DarkGray,
              uncheckedTrackColor = CharcoalDark
            ),
            modifier = Modifier.testTag("sound_toggle")
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = "Phantom Express v1.0 • Original Supernatural 2D Board & Card Game",
        fontSize = 10.sp,
        color = MoonlightDim.copy(alpha = 0.6f),
        textAlign = TextAlign.Center
      )
    }
  }
}
