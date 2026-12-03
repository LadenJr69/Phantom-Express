package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.Card
import com.example.game.model.CardSuit
import com.example.game.model.CardType
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan

@Composable
fun PlayingCardView(
  card: Card,
  modifier: Modifier = Modifier,
  isPlayable: Boolean = true,
  isCompact: Boolean = false,
  isSelected: Boolean = false,
  onClick: (() -> Unit)? = null
) {
  val suitColor = card.suit.getColor()
  val scale by animateFloatAsState(targetValue = if (isSelected) 1.08f else 1.0f, label = "cardScale")

  val cardWidth = if (isCompact) 86.dp else 120.dp
  val cardHeight = if (isCompact) 130.dp else 174.dp

  val borderColor = when {
    isSelected -> SpectralCyan
    isPlayable -> suitColor.copy(alpha = 0.9f)
    else -> Color.DarkGray.copy(alpha = 0.4f)
  }

  Card(
    modifier = modifier
      .width(cardWidth)
      .height(cardHeight)
      .scale(scale)
      .alpha(if (isPlayable) 1.0f else 0.55f)
      .testTag("card_${card.id}")
      .then(
        if (onClick != null && isPlayable) {
          Modifier.clickable { onClick() }
        } else Modifier
      ),
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(if (isSelected) 2.5.dp else 1.5.dp, borderColor),
    colors = CardDefaults.cardColors(
      containerColor = CharcoalCard
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 3.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              suitColor.copy(alpha = 0.22f),
              CharcoalDark,
              CharcoalCard
            )
          )
        )
        .padding(if (isCompact) 6.dp else 8.dp)
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        // Header: Suit icon and Symbol
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (card.suit != CardSuit.NONE) card.suit.icon else "✨",
            fontSize = if (isCompact) 13.sp else 16.sp
          )
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(suitColor.copy(alpha = 0.25f))
              .padding(horizontal = 4.dp, vertical = 1.dp)
          ) {
            Text(
              text = card.symbol,
              color = suitColor,
              fontWeight = FontWeight.Bold,
              fontSize = if (isCompact) 11.sp else 13.sp,
              fontFamily = FontFamily.Monospace
            )
          }
        }

        // Center Emblem / Icon
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(
            text = when (card.type) {
              CardType.RAIL -> card.symbol
              CardType.HAUNT -> "👻"
              CardType.CHAOS -> "🔀"
              CardType.RELIC -> "🗝️"
            },
            fontSize = if (isCompact) 26.sp else 34.sp,
            color = suitColor,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = card.name,
            fontSize = if (isCompact) 9.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            color = PaleMoonlight,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        // Footer: Type Badge & Short description
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(3.dp))
              .background(
                when (card.type) {
                  CardType.RAIL -> ForestGreenDark
                  CardType.HAUNT -> Color(0xFF4A148C)
                  CardType.CHAOS -> Color(0xFF880E4F)
                  CardType.RELIC -> Color(0xFFE65100)
                }
              )
              .padding(horizontal = 5.dp, vertical = 1.dp)
          ) {
            Text(
              text = card.type.displayName.uppercase(),
              color = Color.White,
              fontSize = if (isCompact) 7.sp else 9.sp,
              fontWeight = FontWeight.SemiBold
            )
          }

          if (!isCompact) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = card.description,
              fontSize = 8.sp,
              lineHeight = 10.sp,
              color = PaleMoonlight.copy(alpha = 0.75f),
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}
