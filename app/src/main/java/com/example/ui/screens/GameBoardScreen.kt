package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.GameState
import com.example.game.model.Card
import com.example.game.model.CardSuit
import com.example.ui.components.PlayerAvatarView
import com.example.ui.components.PlayingCardView
import com.example.ui.components.TrainMapView
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitEmber
import com.example.ui.theme.SuitRelicGold

@Composable
fun GameBoardScreen(
  state: GameState,
  onPlayCard: (String) -> Unit,
  onDrawCard: () -> Unit,
  onPassTurn: () -> Unit,
  onAnnounceLastTicket: () -> Unit
) {
  val activePlayer = state.activePlayer ?: return
  var showMissionDetails by remember { mutableStateOf(false) }

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseColor by infiniteTransition.animateColor(
    initialValue = SuitEmber,
    targetValue = SuitRelicGold,
    animationSpec = infiniteRepeatable(
      animation = tween(600),
      repeatMode = RepeatMode.Reverse
    ),
    label = "lastTicketPulse"
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CharcoalDark)
      .testTag("game_board_screen")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(10.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // 1. TOP HEADER: Train Map & Turn Indicator
      Column(modifier = Modifier.fillMaxWidth()) {
        TrainMapView(trainMap = state.trainMap)

        Spacer(modifier = Modifier.height(6.dp))

        // Opponents Bar (Horizontal scroll of other passengers)
        LazyRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          items(state.players) { player ->
            val isActive = player.id == activePlayer.id
            PlayerAvatarView(
              player = player,
              isActive = isActive,
              modifier = Modifier.width(170.dp)
            )
          }
        }
      }

      // 2. CENTER PLAY TABLE: Active Suit, Discard Pile, Draw Pile
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(ForestGreenDeep)
          .border(1.dp, CharcoalCardBorder, RoundedCornerShape(16.dp))
          .padding(12.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // Active Suit & Symbol Ribbon
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(20.dp))
              .background(state.activeSuit.getColor().copy(alpha = 0.25f))
              .border(1.dp, state.activeSuit.getColor(), RoundedCornerShape(20.dp))
              .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "MATCH: ${state.activeSuit.displayName} ${state.activeSuit.icon}  or  Symbol '${state.activeSymbol}'",
              color = state.activeSuit.getColor(),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Draw Pile and Discard Pile side by side
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Draw Pile
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.clickable {
                if (!activePlayer.isBot) onDrawCard()
              }
            ) {
              Box(
                modifier = Modifier
                  .size(width = 86.dp, height = 126.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(ForestGreenDark, CharcoalCard, CharcoalDark)
                    )
                  )
                  .border(1.5.dp, SpectralCyan.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                  .testTag("draw_pile_button"),
                contentAlignment = Alignment.Center
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = "🚂", fontSize = 28.sp)
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "DRAW",
                    color = SpectralCyan,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                  )
                  Text(
                    text = "${state.drawPile.size} cards",
                    color = PaleMoonlight.copy(alpha = 0.7f),
                    fontSize = 9.sp
                  )
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = if (state.currentTurnHasDrawn) "Already Drew" else "Tap to Draw",
                fontSize = 10.sp,
                color = if (state.currentTurnHasDrawn) Color.Gray else SpectralCyan
              )
            }

            // Top Discard Pile Card
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              val topCard = state.topDiscardCard
              if (topCard != null) {
                PlayingCardView(
                  card = topCard,
                  isPlayable = false,
                  isCompact = true
                )
              } else {
                Box(
                  modifier = Modifier
                    .size(width = 86.dp, height = 126.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.Gray, RoundedCornerShape(10.dp)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = "Empty", color = Color.Gray, fontSize = 11.sp)
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Discard Pile",
                fontSize = 10.sp,
                color = PaleMoonlight.copy(alpha = 0.7f)
              )
            }
          }

          // Bot thinking or Turn Log
          Spacer(modifier = Modifier.height(8.dp))
          if (state.isBotThinking) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                color = SpectralCyan,
                strokeWidth = 2.dp
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "${activePlayer.name} is plotting their move...",
                fontSize = 11.sp,
                color = SpectralCyan,
                fontWeight = FontWeight.Medium
              )
            }
          } else if (state.recentLogs.isNotEmpty()) {
            Text(
              text = state.recentLogs.first(),
              fontSize = 11.sp,
              color = PaleMoonlight.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      // 3. ACTIVE PASSENGER CONTROLS & HAND
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(CharcoalCard)
          .border(1.dp, CharcoalCardBorder, RoundedCornerShape(14.dp))
          .padding(8.dp)
      ) {
        // Player header: Name + Secret Mission preview toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = activePlayer.avatar.emoji, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Column {
              Text(
                text = "${activePlayer.name}'s Hand",
                color = SpectralCyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "⚡ ${activePlayer.resolve} Resolve | 🏆 ${activePlayer.score} pts",
                fontSize = 10.sp,
                color = SuitRelicGold
              )
            }
          }

          // Secret Mission pill button
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(ForestGreenDeep)
              .border(1.dp, SpectralCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
              .clickable { showMissionDetails = !showMissionDetails }
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("secret_mission_toggle")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(text = activePlayer.secretMission.type.icon, fontSize = 12.sp)
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Mission: ${activePlayer.secretMission.currentProgress}/${activePlayer.secretMission.type.targetProgress}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (activePlayer.secretMission.isCompleted) SpectralCyan else PaleMoonlight
              )
            }
          }
        }

        // Expanded Secret Mission Card
        AnimatedVisibility(visible = showMissionDetails) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 6.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(ForestGreenDark)
              .padding(8.dp)
          ) {
            Column {
              Text(
                text = "🔒 SECRET MISSION: ${activePlayer.secretMission.type.title.uppercase()} (+${activePlayer.secretMission.type.rewardPoints} pts)",
                color = SuitRelicGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
              )
              Text(
                text = activePlayer.secretMission.type.description,
                color = PaleMoonlight,
                fontSize = 10.sp
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Hand cards carousel
        LazyRow(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("player_hand_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
        ) {
          items(activePlayer.hand) { card ->
            val isPlayable = !activePlayer.isBot && card.canPlayOn(state.activeSuit, state.activeSymbol)
            PlayingCardView(
              card = card,
              isPlayable = isPlayable,
              isCompact = false,
              onClick = {
                if (isPlayable) onPlayCard(card.id)
              }
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Action Buttons Row: LAST TICKET & PASS TURN
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          // LAST TICKET Announcement Button
          val isNearLastTicket = activePlayer.handSize <= 2
          Button(
            onClick = onAnnounceLastTicket,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (activePlayer.lastTicketAnnounced) ForestGreenDark else if (isNearLastTicket) pulseColor else CharcoalCardBorder
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .weight(1f)
              .height(44.dp)
              .testTag("announce_last_ticket_button")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = "Last Ticket",
                tint = if (activePlayer.lastTicketAnnounced) SpectralCyan else ForestGreenDeep,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (activePlayer.lastTicketAnnounced) "LAST TICKET CALLED! ✓" else "📢 LAST TICKET!",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (activePlayer.lastTicketAnnounced) SpectralCyan else ForestGreenDeep
              )
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          // Pass Turn button (available if already drew card or player wants to pass)
          Button(
            onClick = onPassTurn,
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreenDark),
            border = androidx.compose.foundation.BorderStroke(1.dp, CharcoalCardBorder),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .weight(0.7f)
              .height(44.dp)
              .testTag("pass_turn_button")
          ) {
            Text(
              text = if (state.currentTurnHasDrawn) "PASS TURN" else "PASS",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = PaleMoonlight
            )
          }
        }
      }
    }
  }
}
