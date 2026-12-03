package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.Player
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.MutedViolet
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitEmber
import com.example.ui.theme.SuitRelicGold

@Composable
fun PlayerAvatarView(
  player: Player,
  isActive: Boolean,
  modifier: Modifier = Modifier,
  isSelectable: Boolean = false,
  onClick: (() -> Unit)? = null
) {
  val borderColor by animateColorAsState(
    targetValue = when {
      isActive -> SpectralCyan
      player.lastTicketAnnounced -> SuitEmber
      else -> CharcoalCardBorder
    },
    label = "avatarBorder"
  )

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(if (isActive) ForestGreenDark.copy(alpha = 0.5f) else CharcoalCard)
      .border(if (isActive) 2.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
      .testTag("player_avatar_${player.id}")
      .then(
        if (onClick != null) Modifier.clickable { onClick() } else Modifier
      )
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      // Avatar Emoji + Name + Badges
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (isActive) SpectralCyan.copy(alpha = 0.25f) else Color.DarkGray)
            .border(1.dp, borderColor, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text(text = player.avatar.emoji, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.width(6.dp))

        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = player.name,
              color = if (isActive) SpectralCyan else PaleMoonlight,
              fontSize = 12.sp,
              fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.width(90.dp)
            )
            if (player.isBot) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(3.dp))
                  .background(MutedViolet.copy(alpha = 0.4f))
                  .padding(horizontal = 3.dp, vertical = 1.dp)
              ) {
                Text(text = "BOT", fontSize = 8.sp, color = PaleMoonlight)
              }
            }
          }

          // Stats: Hand Count + Resolve
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "🎴 ${player.handSize} cards",
              fontSize = 10.sp,
              color = if (player.handSize == 1) SuitEmber else PaleMoonlight.copy(alpha = 0.7f),
              fontWeight = if (player.handSize == 1) FontWeight.Bold else FontWeight.Normal
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "⚡ ${player.resolve}",
              fontSize = 10.sp,
              color = SuitRelicGold
            )
          }
        }
      }

      // Score pill
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(CharcoalCardBorder)
          .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = "${player.score} pts",
          color = PaleMoonlight,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}
