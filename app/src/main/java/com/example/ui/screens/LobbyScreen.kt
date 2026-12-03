package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.SoundEffects
import com.example.game.model.PassengerAvatar
import com.example.game.model.Player
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.MutedViolet
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitEmber
import com.example.ui.theme.SuitRelicGold

@Composable
fun LobbyScreen(
  players: List<Player>,
  onAddPlayer: (String, PassengerAvatar, Boolean) -> Unit,
  onRemovePlayer: (Int) -> Unit,
  onTogglePlayerType: (Int) -> Unit,
  onStartMatch: () -> Unit,
  onBack: () -> Unit
) {
  var showAddDialog by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CharcoalDark)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = {
            SoundEffects.play(SoundEffects.SoundType.CARD_PLAY)
            onBack()
          },
          modifier = Modifier.testTag("lobby_back_button")
        ) {
          Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            tint = SpectralCyan
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "PASSENGER MANIFEST",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SpectralCyan
          )
          Text(
            text = "${players.size}/8 Passengers Trapped on Board",
            fontSize = 12.sp,
            color = PaleMoonlight.copy(alpha = 0.7f)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Players List
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        itemsIndexed(players) { index, player ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(CharcoalCard)
              .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
              .padding(12.dp)
              .testTag("lobby_player_card_$index")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar badge
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ForestGreenDeep)
                    .border(1.5.dp, SpectralCyan, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = player.avatar.emoji, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = player.name,
                      fontSize = 15.sp,
                      fontWeight = FontWeight.Bold,
                      color = PaleMoonlight
                    )
                  }
                  Text(
                    text = player.avatar.title,
                    fontSize = 11.sp,
                    color = SpectralCyan
                  )
                }
              }

              // Controls: Bot toggle & Remove
              Row(verticalAlignment = Alignment.CenterVertically) {
                // Bot / Human badge button
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (player.isBot) MutedViolet else ForestGreenDark)
                    .clickable { onTogglePlayerType(index) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("toggle_bot_btn_$index")
                ) {
                  Text(
                    text = if (player.isBot) "🤖 BOT" else "👤 PASSENGER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                  )
                }

                if (players.size > 2) {
                  Spacer(modifier = Modifier.width(8.dp))
                  IconButton(
                    onClick = { onRemovePlayer(index) },
                    modifier = Modifier.testTag("remove_player_btn_$index")
                  ) {
                    Icon(
                      imageVector = Icons.Default.Delete,
                      contentDescription = "Remove",
                      tint = SuitEmber.copy(alpha = 0.8f),
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              }
            }
          }
        }

        // Add Passenger slot if < 8
        if (players.size < 8) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ForestGreenDeep.copy(alpha = 0.5f))
                .border(
                  width = 1.dp,
                  color = SpectralCyan.copy(alpha = 0.4f),
                  shape = RoundedCornerShape(12.dp)
                )
                .clickable {
                  val avatar = PassengerAvatar.entries[players.size % PassengerAvatar.entries.size]
                  onAddPlayer("Passenger ${players.size + 1}", avatar, true)
                }
                .padding(14.dp)
                .testTag("add_passenger_button"),
              contentAlignment = Alignment.Center
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = "Add",
                  tint = SpectralCyan,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Add Passenger / Bot (${players.size}/8)",
                  color = SpectralCyan,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Bottom Start Match Button
      Button(
        onClick = onStartMatch,
        colors = ButtonDefaults.buttonColors(containerColor = SpectralCyan),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("start_expedition_button")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Start",
            tint = ForestGreenDeep,
            modifier = Modifier.size(24.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "DEPART EXPEDITION",
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ForestGreenDeep
          )
        }
      }
    }
  }
}
