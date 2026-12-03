package com.example.game.engine

import com.example.game.model.Card
import com.example.game.model.CardSuit
import com.example.game.model.CardType
import java.util.UUID

object DeckFactory {

  fun createStandardDeck(): List<Card> {
    val deck = mutableListOf<Card>()

    // 1. Rail Cards: 4 suits x numbers 1 through 7, plus advance/re-route cards
    val suits = listOf(CardSuit.EMBER, CardSuit.MIST, CardSuit.THORN, CardSuit.MOON)
    val romanNumerals = listOf("I", "II", "III", "IV", "V", "VI", "VII")

    for (suit in suits) {
      for ((idx, numeral) in romanNumerals.withIndex()) {
        // 2 copies of low numbers, 1 copy of high
        val copies = if (idx < 4) 2 else 1
        for (c in 0 until copies) {
          deck.add(
            Card(
              id = "rail_${suit.name.lowercase()}_$numeral" + "_$c",
              name = "${suit.displayName} $numeral",
              type = CardType.RAIL,
              suit = suit,
              symbol = numeral,
              description = "Match $numeral or ${suit.displayName}. Advances steam pressure."
            )
          )
        }
      }

      // Special Rail Action per suit
      deck.add(
        Card(
          id = "rail_${suit.name.lowercase()}_advance",
          name = "${suit.displayName} Throttle",
          type = CardType.RAIL,
          suit = suit,
          symbol = "⏩",
          description = "Match ${suit.displayName} or ⏩. Advance the train by 1 track unit immediately."
        )
      )
      deck.add(
        Card(
          id = "rail_${suit.name.lowercase()}_spark",
          name = "${suit.displayName} Spark",
          type = CardType.RAIL,
          suit = suit,
          symbol = "⚡",
          description = "Match ${suit.displayName} or ⚡. Grants +1 Resolve to your passenger."
        )
      )
    }

    // 2. Haunt Cards
    // GHOST WHISTLE (4 copies - 1 per suit or wild)
    for (suit in suits) {
      deck.add(
        Card(
          id = "haunt_whistle_${suit.name.lowercase()}",
          name = "Ghost Whistle",
          type = CardType.HAUNT,
          suit = suit,
          symbol = "📢",
          description = "An eerie wail forces the next passenger to draw 1 card."
        )
      )
    }

    // BLACKOUT (2 copies)
    for (i in 1..2) {
      deck.add(
        Card(
          id = "haunt_blackout_$i",
          name = "Blackout",
          type = CardType.HAUNT,
          suit = CardSuit.NONE,
          symbol = "🌑",
          description = "Extinguish the coach lamps! Choose an opponent to disable their powers for 1 round.",
          requiresTarget = true
        )
      )
    }

    // POSSESSION (3 copies)
    for (i in 1..3) {
      deck.add(
        Card(
          id = "haunt_possession_$i",
          name = "Possession",
          type = CardType.HAUNT,
          suit = CardSuit.NONE,
          symbol = "👻",
          description = "A ghostly presence seizes an opponent's mind! Steal 1 random card from a chosen passenger.",
          requiresTarget = true
        )
      )
    }

    // WRONG PLATFORM (2 copies)
    for (i in 1..2) {
      deck.add(
        Card(
          id = "haunt_wrong_platform_$i",
          name = "Wrong Platform",
          type = CardType.HAUNT,
          suit = CardSuit.NONE,
          symbol = "⛔",
          description = "Displace a targeted passenger to the haunted baggage car. Costs them 1 Resolve.",
          requiresTarget = true
        )
      )
    }

    // 3. Chaos Cards
    // PHANTOM SWITCH (4 copies) - Signature mechanic!
    for (i in 1..4) {
      deck.add(
        Card(
          id = "chaos_phantom_switch_$i",
          name = "Phantom Switch",
          type = CardType.CHAOS,
          suit = CardSuit.NONE,
          symbol = "🔀",
          description = "Signature: Flip the track switch branch or toggle carriage haunted state! Wild match."
        )
      )
    }

    // DERAILMENT (2 copies)
    for (i in 1..2) {
      deck.add(
        Card(
          id = "chaos_derailment_$i",
          name = "Derailment",
          type = CardType.CHAOS,
          suit = CardSuit.NONE,
          symbol = "💥",
          description = "Halt railway progress! Halts the train and changes the active suit to your choice."
        )
      )
    }

    // TIME LOOP (3 copies)
    for (i in 1..3) {
      deck.add(
        Card(
          id = "chaos_time_loop_$i",
          name = "Time Loop",
          type = CardType.CHAOS,
          suit = CardSuit.NONE,
          symbol = "⏳",
          description = "The railway clock runs backward! Reverses turn order immediately."
        )
      )
    }

    // TICKET EXCHANGE (2 copies)
    for (i in 1..2) {
      deck.add(
        Card(
          id = "chaos_ticket_exchange_$i",
          name = "Ticket Exchange",
          type = CardType.CHAOS,
          suit = CardSuit.NONE,
          symbol = "🤝",
          description = "Swap 1 card with a targeted opponent of your choice.",
          requiresTarget = true
        )
      )
    }

    // FINAL WHISTLE (2 copies)
    for (i in 1..2) {
      deck.add(
        Card(
          id = "chaos_final_whistle_$i",
          name = "Final Whistle",
          type = CardType.CHAOS,
          suit = CardSuit.NONE,
          symbol = "🚂",
          description = "Steam valve bursts! Advances the train to the next Station Event immediately."
        )
      )
    }

    // 4. Relic Cards
    // SILVER TICKET (2 copies)
    for (i in 1..2) {
      deck.add(
        Card(
          id = "relic_silver_ticket_$i",
          name = "Silver Ticket",
          type = CardType.RELIC,
          suit = CardSuit.NONE,
          symbol = "🎫",
          description = "A shimmering spectral pass. Grants immunity to station hazards and +1 Relic point."
        )
      )
    }

    // GHOST LANTERN (3 copies)
    for (i in 1..3) {
      deck.add(
        Card(
          id = "relic_ghost_lantern_$i",
          name = "Ghost Lantern",
          type = CardType.RELIC,
          suit = CardSuit.NONE,
          symbol = "🏮",
          description = "Banishes darkness. Can be played to negate an incoming sabotage or station penalty."
        )
      )
    }

    // LOST KEY (2 copies)
    for (i in 1..2) {
      deck.add(
        Card(
          id = "relic_lost_key_$i",
          name = "Lost Key",
          type = CardType.RELIC,
          suit = CardSuit.NONE,
          symbol = "🗝️",
          description = "Unlocks the mysterious iron compartment. Draw 2 bonus cards and gain +1 Relic."
        )
      )
    }

    // SOUL COIN (3 copies)
    for (i in 1..3) {
      deck.add(
        Card(
          id = "relic_soul_coin_$i",
          name = "Soul Coin",
          type = CardType.RELIC,
          suit = CardSuit.NONE,
          symbol = "🪙",
          description = "Forged in the spectral locomotive firebox. Immediately gain +2 Resolve."
        )
      )
    }

    return deck.shuffled()
  }
}
