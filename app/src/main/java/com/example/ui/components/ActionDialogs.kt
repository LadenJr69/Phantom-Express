package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.engine.StationEventData
import com.example.game.model.CardSuit
import com.example.game.model.Player
import com.example.game.model.SwitchBranch
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitEmber
import com.example.ui.theme.SuitMist
import com.example.ui.theme.SuitMoon
import com.example.ui.theme.SuitRelicGold
import com.example.ui.theme.SuitThorn

@Composable
fun TargetSelectionDialog(
  players: List<Player>,
  activePlayerIndex: Int,
  cardName: String,
  onSelectTarget: (Int) -> Unit
) {
  Dialog(onDismissRequest = { /* Modal: require selection */ }) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = CharcoalCard),
      border = androidx.compose.foundation.BorderStroke(1.5.dp, SpectralCyan),
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .testTag("target_selection_dialog")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "🎯 Select Target Passenger",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = SpectralCyan
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Choose an opponent to target with $cardName:",
          fontSize = 12.sp,
          color = PaleMoonlight.copy(alpha = 0.8f),
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        players.forEachIndexed { idx, player ->
          if (idx != activePlayerIndex) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ForestGreenDeep)
                .border(1.dp, CharcoalCardBorder, RoundedCornerShape(8.dp))
                .clickable { onSelectTarget(idx) }
                .padding(12.dp)
                .testTag("target_player_$idx")
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = player.avatar.emoji, fontSize = 20.sp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(text = player.name, color = PaleMoonlight, fontWeight = FontWeight.Bold)
                    Text(
                      text = "${player.handSize} cards | ⚡ ${player.resolve} resolve",
                      fontSize = 10.sp,
                      color = PaleMoonlight.copy(alpha = 0.6f)
                    )
                  }
                }
                Text(text = "SELECT", color = SpectralCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PhantomSwitchDialog(
  currentBranch: SwitchBranch,
  isHaunted: Boolean,
  onConfirm: (SwitchBranch, Boolean) -> Unit
) {
  var selectedBranch by remember { mutableStateOf(currentBranch) }
  var toggleHaunt by remember { mutableStateOf(isHaunted) }

  Dialog(onDismissRequest = { /* Must select */ }) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = CharcoalCard),
      border = androidx.compose.foundation.BorderStroke(2.dp, SpectralCyan),
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .testTag("phantom_switch_dialog")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "🔀 THE PHANTOM SWITCH",
          fontSize = 18.sp,
          fontWeight = FontWeight.ExtraBold,
          color = SpectralCyan
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Alter the supernatural route and carriage state:",
          fontSize = 12.sp,
          color = PaleMoonlight.copy(alpha = 0.8f),
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Branch options
        Text(
          text = "Select Railway Route Branch:",
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          color = PaleMoonlight,
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))

        SwitchBranch.entries.forEach { branch ->
          val isSelected = branch == selectedBranch
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(if (isSelected) ForestGreenDark else ForestGreenDeep)
              .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) SpectralCyan else CharcoalCardBorder,
                RoundedCornerShape(8.dp)
              )
              .clickable { selectedBranch = branch }
              .padding(10.dp)
              .testTag("switch_branch_${branch.name}")
          ) {
            Column {
              Text(
                text = branch.label,
                color = if (isSelected) SpectralCyan else PaleMoonlight,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
              )
              Text(
                text = branch.effectText,
                color = PaleMoonlight.copy(alpha = 0.7f),
                fontSize = 10.sp
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Toggle Carriage Haunted State
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ForestGreenDeep)
            .clickable { toggleHaunt = !toggleHaunt }
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Ghostly Inhabitation",
              color = PaleMoonlight,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp
            )
            Text(
              text = if (toggleHaunt) "Haunted: +1 card draw on pass" else "Purified: Carriage is safe",
              color = if (toggleHaunt) SuitEmber else SpectralCyan,
              fontSize = 10.sp
            )
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (toggleHaunt) SuitEmber else SpectralCyan)
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = if (toggleHaunt) "HAUNTED" else "SAFE",
              color = ForestGreenDeep,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = { onConfirm(selectedBranch, toggleHaunt) },
          colors = ButtonDefaults.buttonColors(containerColor = SpectralCyan),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("confirm_switch_button")
        ) {
          Text(
            text = "THROW THE SWITCH",
            color = ForestGreenDeep,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}

@Composable
fun SuitSelectionDialog(
  onSelectSuit: (CardSuit) -> Unit
) {
  val selectableSuits = listOf(CardSuit.EMBER, CardSuit.MIST, CardSuit.THORN, CardSuit.MOON)

  Dialog(onDismissRequest = { /* Must select */ }) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = CharcoalCard),
      border = androidx.compose.foundation.BorderStroke(1.5.dp, SpectralCyan),
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .testTag("suit_selection_dialog")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "💥 Derailment: Choose New Suit",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = SpectralCyan
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "The tracks realign. Select the new active suit:",
          fontSize = 12.sp,
          color = PaleMoonlight.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly
        ) {
          selectableSuits.forEach { suit ->
            Box(
              modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(suit.getColor().copy(alpha = 0.2f))
                .border(2.dp, suit.getColor(), RoundedCornerShape(10.dp))
                .clickable { onSelectSuit(suit) }
                .padding(6.dp)
                .testTag("suit_btn_${suit.name}"),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = suit.icon, fontSize = 20.sp)
                Text(
                  text = suit.displayName,
                  color = suit.getColor(),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun StationEventDialog(
  event: StationEventData,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = CharcoalCard),
      border = androidx.compose.foundation.BorderStroke(2.dp, SpectralCyan),
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .testTag("station_event_dialog")
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(ForestGreenDark)
            .border(2.dp, SpectralCyan, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text(text = event.station.icon, fontSize = 28.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "ARRIVING AT: ${event.title.uppercase()}",
          fontSize = 17.sp,
          fontWeight = FontWeight.ExtraBold,
          color = SpectralCyan,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = event.description,
          fontSize = 12.sp,
          lineHeight = 16.sp,
          color = PaleMoonlight,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ForestGreenDeep)
            .padding(10.dp)
        ) {
          Text(
            text = "Station Effect: ${event.rewardText}",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = SuitRelicGold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(containerColor = SpectralCyan),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dismiss_station_event_btn")
        ) {
          Text(
            text = "CONTINUE EXPEDITION",
            color = ForestGreenDeep,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}
