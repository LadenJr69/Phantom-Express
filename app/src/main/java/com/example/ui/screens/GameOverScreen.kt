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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.Player
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitRelicGold

@Composable
fun GameOverScreen(
  winner: Player?,
  ranking: List<Player>,
  onRematch: () -> Unit,
  onMainMenu: () -> Unit
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(CharcoalDark)
      .padding(16.dp)
      .testTag("game_over_screen")
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Header: Winner Showcase
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "🏁 THE LAST STOP REACHED",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 2.sp,
          color = SuitRelicGold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
              Brush.verticalGradient(
                colors = listOf(ForestGreenDark, CharcoalCard)
              )
            )
            .border(2.dp, SpectralCyan, RoundedCornerShape(16.dp))
            .padding(16.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(ForestGreenDeep)
                .border(2.dp, SpectralCyan, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(text = winner?.avatar?.emoji ?: "🏆", fontSize = 36.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = "VICTORIOUS PASSENGER",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SuitRelicGold,
              letterSpacing = 1.sp
            )

            Text(
              text = winner?.name ?: "Unknown Traveler",
              fontSize = 22.sp,
              fontWeight = FontWeight.ExtraBold,
              color = PaleMoonlight
            )

            Text(
              text = "${winner?.score ?: 0} Total Victory Points",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = SpectralCyan
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Complete Scoreboard Ranking
      Text(
        text = "EXPEDITION SCOREBOARD & MISSIONS",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = PaleMoonlight,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(6.dp))

      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        itemsIndexed(ranking) { index, player ->
          val isWinner = index == 0
          val mission = player.secretMission
          val isMissionDone = mission.isCompleted

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(if (isWinner) ForestGreenDark.copy(alpha = 0.6f) else CharcoalCard)
              .border(
                1.dp,
                if (isWinner) SpectralCyan else CharcoalCardBorder,
                RoundedCornerShape(10.dp)
              )
              .padding(10.dp)
              .testTag("result_row_$index")
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "#${index + 1}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isWinner) SuitRelicGold else PaleMoonlight
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(text = player.avatar.emoji, fontSize = 18.sp)
                  Spacer(modifier = Modifier.width(6.dp))
                  Column {
                    Text(
                      text = player.name,
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                      color = PaleMoonlight
                    )
                    Text(
                      text = if (player.hasEscaped) "🚪 Escaped Train" else "Trapped on Board",
                      fontSize = 10.sp,
                      color = if (player.hasEscaped) SpectralCyan else Color.Gray
                    )
                  }
                }

                Text(
                  text = "${player.score} pts",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = SpectralCyan
                )
              }

              Spacer(modifier = Modifier.height(6.dp))

              // Secret mission reveal
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(6.dp))
                  .background(ForestGreenDeep)
                  .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = mission.type.icon, fontSize = 12.sp)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${mission.type.title}: ${mission.currentProgress}/${mission.type.targetProgress}",
                    fontSize = 10.sp,
                    color = PaleMoonlight
                  )
                }
                Text(
                  text = if (isMissionDone) "COMPLETED (+${mission.type.rewardPoints} pts)" else "FAILED",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isMissionDone) SpectralCyan else Color.Gray
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Bottom Action Buttons
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = onRematch,
          colors = ButtonDefaults.buttonColors(containerColor = SpectralCyan),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("rematch_button")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Rematch",
              tint = ForestGreenDeep,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "REPLAY EXPEDITION",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = ForestGreenDeep
            )
          }
        }

        OutlinedButton(
          onClick = onMainMenu,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = PaleMoonlight),
          border = androidx.compose.foundation.BorderStroke(1.dp, CharcoalCardBorder),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("return_menu_button")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Home,
              contentDescription = "Main Menu",
              tint = PaleMoonlight,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "RETURN TO DEPOT",
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              color = PaleMoonlight
            )
          }
        }
      }
    }
  }
}
