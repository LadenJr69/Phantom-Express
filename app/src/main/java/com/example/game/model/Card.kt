package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SuitChaosPurple
import com.example.ui.theme.SuitEmber
import com.example.ui.theme.SuitMist
import com.example.ui.theme.SuitMoon
import com.example.ui.theme.SuitRelicGold
import com.example.ui.theme.SuitThorn

enum class CardSuit(val displayName: String, val icon: String) {
  EMBER("Ember", "🔥"),
  MIST("Mist", "🌫️"),
  THORN("Thorn", "🌿"),
  MOON("Moon", "🌙"),
  NONE("Universal", "✨");

  fun getColor(): Color = when (this) {
    EMBER -> SuitEmber
    MIST -> SuitMist
    THORN -> SuitThorn
    MOON -> SuitMoon
    NONE -> SuitRelicGold
  }
}

enum class CardType(val displayName: String) {
  RAIL("Rail"),
  HAUNT("Haunt"),
  CHAOS("Chaos"),
  RELIC("Relic")
}

data class Card(
  val id: String,
  val name: String,
  val type: CardType,
  val suit: CardSuit,
  val symbol: String, // e.g. "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", or action symbol
  val description: String,
  val requiresTarget: Boolean = false,
  val resolveCost: Int = 0
) {
  val isWild: Boolean
    get() = suit == CardSuit.NONE || type == CardType.CHAOS || type == CardType.RELIC

  fun canPlayOn(activeSuit: CardSuit, activeSymbol: String): Boolean {
    if (isWild) return true
    if (suit == activeSuit) return true
    if (symbol.isNotEmpty() && symbol == activeSymbol) return true
    return false
  }
}
