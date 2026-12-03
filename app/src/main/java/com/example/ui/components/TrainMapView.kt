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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.StationId
import com.example.game.model.SwitchBranch
import com.example.game.model.TrainMap
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalCardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitEmber
import com.example.ui.theme.SuitRelicGold

@Composable
fun TrainMapView(
  trainMap: TrainMap,
  modifier: Modifier = Modifier,
  onMapClick: (() -> Unit)? = null
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(CharcoalCard)
      .border(1.dp, CharcoalCardBorder, RoundedCornerShape(12.dp))
      .testTag("train_map_view")
      .then(
        if (onMapClick != null) Modifier.clickable { onMapClick() } else Modifier
      )
      .padding(10.dp)
  ) {
    Column {
      // Top status row: Active branch + Haunted indicator
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(text = "🚂", fontSize = 14.sp)
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Station ${trainMap.currentStation.index + 1}/5: ${trainMap.currentStation.displayName}",
            color = SpectralCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }

        // Branch status badge
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(4.dp))
              .background(
                if (trainMap.activeBranch == SwitchBranch.MAIN_LINE)
                  ForestGreenDark
                else Color(0xFF4A148C)
              )
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = if (trainMap.activeBranch == SwitchBranch.MAIN_LINE) "🛤️ Standard" else "🔀 Phantom Bypass",
              color = PaleMoonlight,
              fontSize = 10.sp,
              fontWeight = FontWeight.SemiBold
            )
          }

          if (trainMap.isCarriageHaunted) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(SuitEmber.copy(alpha = 0.3f))
                .border(1.dp, SuitEmber, RoundedCornerShape(4.dp))
                .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Warning,
                  contentDescription = "Haunted",
                  tint = SuitEmber,
                  modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                  text = "HAUNTED",
                  color = SuitEmber,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Visual Station Nodes and Progress Track
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        StationId.entries.forEachIndexed { idx, station ->
          val isCurrent = station == trainMap.currentStation
          val isPassed = station.index < trainMap.currentStation.index

          val nodeColor by animateColorAsState(
            targetValue = when {
              isCurrent -> SpectralCyan
              isPassed -> ForestGreenDark
              else -> Color.DarkGray
            },
            label = "nodeColor"
          )

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
          ) {
            // Node circle
            Box(
              modifier = Modifier
                .size(if (isCurrent) 24.dp else 18.dp)
                .clip(CircleShape)
                .background(nodeColor)
                .border(
                  width = if (isCurrent) 2.dp else 1.dp,
                  color = if (isCurrent) PaleMoonlight else CharcoalCardBorder,
                  shape = CircleShape
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = if (isCurrent) "🚂" else "${idx + 1}",
                fontSize = if (isCurrent) 10.sp else 8.sp,
                color = if (isPassed || isCurrent) PaleMoonlight else Color.LightGray,
                fontWeight = FontWeight.Bold
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = station.displayName.split(" ").first(),
              fontSize = 9.sp,
              color = if (isCurrent) SpectralCyan else PaleMoonlight.copy(alpha = 0.6f),
              fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
            )
          }

          // Connecting rail line between nodes
          if (idx < StationId.entries.size - 1) {
            val isTrackActive = isPassed || (isCurrent && trainMap.progressInStation > 0)
            Box(
              modifier = Modifier
                .weight(0.6f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (isTrackActive) SpectralCyan.copy(alpha = 0.8f) else Color.DarkGray)
            )
          }
        }
      }

      // Progress within station
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Text(
          text = "Steam Progress to Next Station: ",
          fontSize = 10.sp,
          color = PaleMoonlight.copy(alpha = 0.7f)
        )
        for (step in 1..trainMap.maxProgressPerStation) {
          val filled = step <= trainMap.progressInStation
          Box(
            modifier = Modifier
              .padding(horizontal = 2.dp)
              .size(width = 18.dp, height = 6.dp)
              .clip(RoundedCornerShape(3.dp))
              .background(if (filled) SpectralCyan else Color.DarkGray.copy(alpha = 0.5f))
          )
        }
      }
    }
  }
}
