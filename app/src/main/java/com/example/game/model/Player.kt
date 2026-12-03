package com.example.game.model

enum class PassengerAvatar(val title: String, val emoji: String, val trait: String) {
  CONDUCTOR("The Conductor", "🚂", "Knows every rivet and switch of the phantom train"),
  DETECTIVE("The Detective", "🕵️", "Suspects everyone and monitors hidden missions"),
  MEDIUM("The Medium", "🔮", "Speaks with wandering spirits in the carriages"),
  VAGABOND("The Vagabond", "🎒", "Quick on their feet with uncanny luck"),
  HEIRESS("The Heiress", "💎", "Commands ancient relics and family secrets"),
  STOKER("The Stoker", "🔥", "Feeds the spectral boiler with raw resolve"),
  SCHOLAR("The Scholar", "📜", "Deciphers the cursed railway timetables"),
  GAMBLER("The Gambler", "🎲", "Willing to risk everything on a switch")
}

data class Player(
  val id: String,
  val name: String,
  val avatar: PassengerAvatar,
  val isBot: Boolean = false,
  val hand: List<Card> = emptyList(),
  val resolve: Int = 2,
  val secretMission: SecretMission,
  val relicsCollected: Int = 0,
  val sabotagesDone: Int = 0,
  val defensesSuccessful: Int = 0,
  val hauntedSurvivals: Int = 0,
  val lastTicketAnnounced: Boolean = false,
  val score: Int = 0,
  val isBlackedOut: Boolean = false,
  val hasEscaped: Boolean = false
) {
  val handSize: Int
    get() = hand.size

  fun hasPlayableCard(activeSuit: CardSuit, activeSymbol: String): Boolean {
    return hand.any { it.canPlayOn(activeSuit, activeSymbol) }
  }

  fun removeCard(cardId: String): Pair<Player, Card?> {
    val card = hand.find { it.id == cardId } ?: return Pair(this, null)
    val idx = hand.indexOf(card)
    val newHand = hand.toMutableList().also { it.removeAt(idx) }
    return Pair(copy(hand = newHand), card)
  }

  fun addCard(card: Card): Player {
    return copy(hand = hand + card)
  }

  fun addCards(cards: List<Card>): Player {
    return copy(hand = hand + cards)
  }
}
