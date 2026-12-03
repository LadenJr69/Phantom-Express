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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.CardSuit
import com.example.game.model.MissionType
import com.example.game.model.StationId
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
fun RulesGuideScreen(
  onBack: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CharcoalDark)
      .padding(14.dp)
      .testTag("rules_guide_screen")
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("rules_back_button")
        ) {
          Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            tint = SpectralCyan
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column {
          Text(
            text = "CONDUCTOR'S FIELD GUIDE",
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = SpectralCyan
          )
          Text(
            text = "Official Rules, Cards, Missions & Mechanics",
            fontSize = 11.sp,
            color = PaleMoonlight.copy(alpha = 0.7f)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Section 1: Objective & How to Play
        item {
          RuleCard(
            title = "🚂 1. Match Overview & Objective",
            content = "You are trapped passengers aboard a supernatural train speeding toward The Last Stop. " +
              "Each turn, play a card matching either the active Suit or Symbol, or play a wild card. " +
              "If you have no playable card, draw one card. Maintain control of your hand, trigger the Phantom Switch, " +
              "and complete your secret mission before reaching the final destination!"
          )
        }

        // Section 2: Card Suits
        item {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(CharcoalCard)
              .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
              .padding(12.dp)
          ) {
            Text(
              text = "🎴 2. The Four Supernatural Suits",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = SpectralCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            val suits = listOf(CardSuit.EMBER, CardSuit.MIST, CardSuit.THORN, CardSuit.MOON)
            suits.forEach { suit ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = suit.icon, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = suit.displayName,
                  color = suit.getColor(),
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = when (suit) {
                    CardSuit.EMBER -> "— Fiery steam, aggressive locomotive speed"
                    CardSuit.MIST -> "— Cold vapor, shrouds vision and actions"
                    CardSuit.THORN -> "— Tangled briars along forgotten tracks"
                    CardSuit.MOON -> "— Lunar radiance illuminating secret corridors"
                    else -> ""
                  },
                  fontSize = 11.sp,
                  color = PaleMoonlight.copy(alpha = 0.8f)
                )
              }
            }
          }
        }

        // Section 3: Special Cards
        item {
          RuleCard(
            title = "👻 3. Haunt, Chaos & Relic Cards",
            content = "• GHOST WHISTLE: The next passenger must draw 1 card.\n" +
              "• BLACKOUT: Choose an opponent to disable their special abilities for 1 round.\n" +
              "• POSSESSION: Steal 1 random card from a targeted passenger.\n" +
              "• WRONG PLATFORM: Displace opponent to the baggage car; costs them 1 Resolve.\n" +
              "• PHANTOM SWITCH: Signature mechanic! Toggle the track branch or toggle carriage haunted state.\n" +
              "• DERAILMENT: Emergency brake! Change the active suit and slow train progress.\n" +
              "• TIME LOOP: Reverse the turn order immediately.\n" +
              "• TICKET EXCHANGE: Swap a card with a targeted opponent.\n" +
              "• SILVER TICKET: Grants safe transit and +1 Relic score.\n" +
              "• GHOST LANTERN: Banishes hazards and defends the carriage.\n" +
              "• LOST KEY: Draw 2 bonus cards and gain +2 Relic score.\n" +
              "• SOUL COIN: Immediately gain +2 Resolve points."
          )
        }

        // Section 4: Secret Missions
        item {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(CharcoalCard)
              .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
              .padding(12.dp)
          ) {
            Text(
              text = "🔒 4. The Six Secret Missions",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = SpectralCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            MissionType.entries.forEach { mission ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Top
              ) {
                Text(text = mission.icon, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                  Row {
                    Text(
                      text = mission.title,
                      color = SuitRelicGold,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "(+${mission.rewardPoints} pts)",
                      color = SpectralCyan,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold
                    )
                  }
                  Text(
                    text = mission.description,
                    fontSize = 10.sp,
                    color = PaleMoonlight.copy(alpha = 0.8f)
                  )
                }
              }
            }
          }
        }

        // Section 5: The 5 Stations & Phantom Switch
        item {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(CharcoalCard)
              .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
              .padding(12.dp)
          ) {
            Text(
              text = "🗺️ 5. Railway Journey & The 5 Stations",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = SpectralCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            StationId.entries.forEach { station ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top
              ) {
                Text(text = station.icon, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                  Text(
                    text = "${station.index + 1}. ${station.displayName}",
                    color = PaleMoonlight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                  )
                  Text(
                    text = station.eventDescription,
                    fontSize = 10.sp,
                    color = PaleMoonlight.copy(alpha = 0.75f)
                  )
                }
              }
            }
          }
        }

        // Section 6: Last Ticket & Scoring
        item {
          RuleCard(
            title = "📢 6. Last Ticket & Victory Scoring",
            content = "• LAST TICKET ANNOUNCEMENT: When holding only 1 card, you MUST announce 'LAST TICKET!' before ending your turn. If you fail to announce it, a -2 point penalty is deducted!\n\n" +
              "• FINAL SCORING:\n" +
              "  - Escape the train first: +8 points\n" +
              "  - Completed Secret Mission: +4 to +5 points\n" +
              "  - Relics collected: +1 point each\n" +
              "  - Sabotages executed: +1 point each\n" +
              "  - Defenses successful: +1 point each\n" +
              "  - Missed Last Ticket call: -2 points\n\n" +
              "• TIE-BREAKERS: 1. Missions completed; 2. Relics collected; 3. Shared victory."
          )
        }

        // Section 7: Online Multiplayer Architecture
        item {
          RuleCard(
            title = "🌐 7. Online Multiplayer Architecture",
            content = "Architectural design for authoritative online play:\n" +
              "• Authoritative Room Server: Room code matching, game loop, deterministic deck seed.\n" +
              "• State Isolation: Public state (discard top, player card counts, train map, active station) broadcast to all; private hand & secret mission sent strictly via private WebSocket frames.\n" +
              "• Turn Timeout: 45s turn timer with auto-draw to prevent stalling.\n" +
              "• Reconnection: Session token reconnection restores private player state seamlessly."
          )
        }
      }
    }
  }
}

@Composable
private fun RuleCard(title: String, content: String) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(CharcoalCard)
      .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
      .padding(12.dp)
  ) {
    Column {
      Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = SpectralCyan
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = content,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = PaleMoonlight.copy(alpha = 0.85f)
      )
    }
  }
}
