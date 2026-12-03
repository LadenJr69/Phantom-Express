package com.example.game.engine

import com.example.game.model.Card
import com.example.game.model.CardSuit
import com.example.game.model.CardType
import com.example.game.model.MissionType
import com.example.game.model.PassengerAvatar
import com.example.game.model.Player
import com.example.game.model.SecretMission
import com.example.game.model.StationId
import com.example.game.model.SwitchBranch
import com.example.game.model.TrainMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class GamePhase {
  MAIN_MENU,
  LOBBY,
  PRIVACY_HANDOVER,
  PLAYING,
  TARGET_SELECTION,
  SWITCH_SELECTION,
  SUIT_SELECTION,
  STATION_EVENT_DIALOG,
  GAME_OVER,
  RULES_GUIDE
}

data class PendingCardAction(
  val card: Card,
  val playerIndex: Int
)

data class StationEventData(
  val station: StationId,
  val title: String,
  val description: String,
  val rewardText: String
)

data class GameState(
  val phase: GamePhase = GamePhase.MAIN_MENU,
  val players: List<Player> = emptyList(),
  val activePlayerIndex: Int = 0,
  val turnDirection: Int = 1, // 1 for clockwise, -1 for counter-clockwise
  val drawPile: List<Card> = emptyList(),
  val discardPile: List<Card> = emptyList(),
  val activeSuit: CardSuit = CardSuit.EMBER,
  val activeSymbol: String = "I",
  val trainMap: TrainMap = TrainMap(),
  val pendingAction: PendingCardAction? = null,
  val activeStationEvent: StationEventData? = null,
  val recentLogs: List<String> = emptyList(),
  val currentTurnHasDrawn: Boolean = false,
  val isBotThinking: Boolean = false,
  val winner: Player? = null,
  val finalScoreRanking: List<Player> = emptyList()
) {
  val activePlayer: Player?
    get() = players.getOrNull(activePlayerIndex)

  val topDiscardCard: Card?
    get() = discardPile.lastOrNull()
}

class GameEngine {

  private val _state = MutableStateFlow(GameState())
  val state: StateFlow<GameState> = _state.asStateFlow()

  private val scope = CoroutineScope(Dispatchers.Default)

  fun openMainMenu() {
    _state.update { it.copy(phase = GamePhase.MAIN_MENU) }
  }

  fun openRulesGuide() {
    _state.update { it.copy(phase = GamePhase.RULES_GUIDE) }
  }

  fun openLobby() {
    val defaultPlayers = listOf(
      Player(
        id = "p1",
        name = "Passenger",
        avatar = PassengerAvatar.DETECTIVE,
        isBot = false,
        secretMission = SecretMission(MissionType.THE_ESCAPIST)
      ),
      Player(
        id = "p2",
        name = "Shadow Conductor",
        avatar = PassengerAvatar.CONDUCTOR,
        isBot = true,
        secretMission = SecretMission(MissionType.THE_TRICKSTER)
      ),
      Player(
        id = "p3",
        name = "Ghostly Heiress",
        avatar = PassengerAvatar.HEIRESS,
        isBot = true,
        secretMission = SecretMission(MissionType.THE_COLLECTOR)
      )
    )
    _state.update {
      it.copy(
        phase = GamePhase.LOBBY,
        players = defaultPlayers
      )
    }
  }

  fun addPlayer(name: String, avatar: PassengerAvatar, isBot: Boolean) {
    if (_state.value.players.size >= 8) return
    val newId = "p${_state.value.players.size + 1}"
    val randomMissionType = MissionType.entries.random()
    val newPlayer = Player(
      id = newId,
      name = name.ifBlank { "Passenger ${newId.takeLast(1)}" },
      avatar = avatar,
      isBot = isBot,
      secretMission = SecretMission(randomMissionType)
    )
    _state.update { it.copy(players = it.players + newPlayer) }
  }

  fun removePlayer(index: Int) {
    if (_state.value.players.size <= 2) return
    _state.update {
      val mutable = it.players.toMutableList()
      mutable.removeAt(index)
      it.copy(players = mutable)
    }
  }

  fun togglePlayerType(index: Int) {
    _state.update {
      val mutable = it.players.toMutableList()
      val p = mutable[index]
      mutable[index] = p.copy(isBot = !p.isBot)
      it.copy(players = mutable)
    }
  }

  fun startMatch() {
    val currentPlayers = _state.value.players
    if (currentPlayers.size < 2) return

    val deck = DeckFactory.createStandardDeck().toMutableList()
    val availableMissions = MissionType.entries.shuffled()

    // Deal 5 cards to each player and assign secret mission
    val setupPlayers = currentPlayers.mapIndexed { idx, p ->
      val hand = mutableListOf<Card>()
      repeat(5) {
        if (deck.isNotEmpty()) hand.add(deck.removeAt(0))
      }
      val assignedMission = availableMissions[idx % availableMissions.size]
      p.copy(
        hand = hand,
        resolve = 2,
        secretMission = SecretMission(assignedMission),
        relicsCollected = 0,
        sabotagesDone = 0,
        defensesSuccessful = 0,
        hauntedSurvivals = 0,
        lastTicketAnnounced = false,
        score = 0,
        isBlackedOut = false,
        hasEscaped = false
      )
    }

    // Top card for discard pile must be a Rail card if possible
    val railIndex = deck.indexOfFirst { it.type == CardType.RAIL }
    val initialCard = if (railIndex != -1) deck.removeAt(railIndex) else deck.removeAt(0)

    SoundEffects.play(SoundEffects.SoundType.WHISTLE)

    val firstPlayerIndex = Random.nextInt(setupPlayers.size)
    val firstPlayer = setupPlayers[firstPlayerIndex]

    _state.update {
      it.copy(
        phase = if (firstPlayer.isBot) GamePhase.PLAYING else GamePhase.PRIVACY_HANDOVER,
        players = setupPlayers,
        activePlayerIndex = firstPlayerIndex,
        turnDirection = 1,
        drawPile = deck,
        discardPile = listOf(initialCard),
        activeSuit = if (initialCard.suit != CardSuit.NONE) initialCard.suit else CardSuit.EMBER,
        activeSymbol = initialCard.symbol,
        trainMap = TrainMap(),
        pendingAction = null,
        activeStationEvent = null,
        recentLogs = listOf("The Phantom Express departs into the supernatural fog! First passenger: ${firstPlayer.name}"),
        currentTurnHasDrawn = false,
        isBotThinking = false,
        winner = null,
        finalScoreRanking = emptyList()
      )
    }

    if (firstPlayer.isBot) {
      triggerBotTurn()
    }
  }

  fun confirmPrivacyHandover() {
    _state.update { it.copy(phase = GamePhase.PLAYING) }
  }

  fun announceLastTicket() {
    val current = _state.value
    val player = current.activePlayer ?: return
    if (player.handSize <= 2) {
      SoundEffects.play(SoundEffects.SoundType.LAST_TICKET)
      val updatedPlayers = current.players.toMutableList()
      updatedPlayers[current.activePlayerIndex] = player.copy(lastTicketAnnounced = true)
      _state.update {
        it.copy(
          players = updatedPlayers,
          recentLogs = listOf("${player.name} announces: LAST TICKET! 📢") + it.recentLogs.take(8)
        )
      }
    }
  }

  fun playCard(cardId: String) {
    val current = _state.value
    if (current.phase != GamePhase.PLAYING) return
    val player = current.activePlayer ?: return
    val card = player.hand.find { it.id == cardId } ?: return

    if (!card.canPlayOn(current.activeSuit, current.activeSymbol)) {
      SoundEffects.play(SoundEffects.SoundType.HAZARD)
      return
    }

    SoundEffects.play(SoundEffects.SoundType.CARD_PLAY)

    // Check if card requires target selection
    if (card.requiresTarget && current.players.size > 1) {
      _state.update {
        it.copy(
          phase = GamePhase.TARGET_SELECTION,
          pendingAction = PendingCardAction(card, current.activePlayerIndex)
        )
      }
      return
    }

    // Check if card is Phantom Switch
    if (card.id.startsWith("chaos_phantom_switch")) {
      _state.update {
        it.copy(
          phase = GamePhase.SWITCH_SELECTION,
          pendingAction = PendingCardAction(card, current.activePlayerIndex)
        )
      }
      return
    }

    // Check if card is Derailment (requires suit selection)
    if (card.id.startsWith("chaos_derailment")) {
      _state.update {
        it.copy(
          phase = GamePhase.SUIT_SELECTION,
          pendingAction = PendingCardAction(card, current.activePlayerIndex)
        )
      }
      return
    }

    // Resolve immediately
    resolveCardPlay(card, targetPlayerIndex = null, chosenSuit = null, switchChoice = null)
  }

  fun selectTarget(targetPlayerIndex: Int) {
    val current = _state.value
    val pending = current.pendingAction ?: return
    resolveCardPlay(pending.card, targetPlayerIndex = targetPlayerIndex, chosenSuit = null, switchChoice = null)
  }

  fun selectSwitch(branch: SwitchBranch, toggleHaunt: Boolean) {
    val current = _state.value
    val pending = current.pendingAction ?: return
    resolveCardPlay(
      card = pending.card,
      targetPlayerIndex = null,
      chosenSuit = null,
      switchChoice = Pair(branch, toggleHaunt)
    )
  }

  fun selectSuit(suit: CardSuit) {
    val current = _state.value
    val pending = current.pendingAction ?: return
    resolveCardPlay(pending.card, targetPlayerIndex = null, chosenSuit = suit, switchChoice = null)
  }

  private fun resolveCardPlay(
    card: Card,
    targetPlayerIndex: Int?,
    chosenSuit: CardSuit?,
    switchChoice: Pair<SwitchBranch, Boolean>?
  ) {
    val current = _state.value
    val activeIdx = current.activePlayerIndex
    var player = current.players[activeIdx]

    // Remove card from player hand
    val (playerAfterRemoval, _) = player.removeCard(card.id)
    player = playerAfterRemoval

    val updatedPlayers = current.players.toMutableList()
    updatedPlayers[activeIdx] = player

    var newDiscard = current.discardPile + card
    var newActiveSuit = if (chosenSuit != null) {
      chosenSuit
    } else if (card.suit != CardSuit.NONE) {
      card.suit
    } else {
      current.activeSuit
    }
    var newActiveSymbol = card.symbol
    var newTrainMap = current.trainMap
    var newTurnDirection = current.turnDirection
    val logList = mutableListOf("${player.name} played ${card.name} (${card.symbol})")

    // Check Last Ticket penalty:
    // If player now has 1 card remaining and did not announce Last Ticket, apply -2 points penalty
    if (player.handSize == 1 && !player.lastTicketAnnounced) {
      player = player.copy(score = player.score - 2)
      updatedPlayers[activeIdx] = player
      logList.add("⚠️ ${player.name} failed to announce LAST TICKET! (-2 penalty)")
    }

    // Check Secret Mission triggers for active player
    if (card.type == CardType.RELIC) {
      val newRelics = player.relicsCollected + 1
      player = player.copy(
        relicsCollected = newRelics,
        score = player.score + 1
      )
      if (player.secretMission.type == MissionType.THE_COLLECTOR) {
        player = player.copy(secretMission = player.secretMission.addProgress(1))
      }
      updatedPlayers[activeIdx] = player
      logList.add("✨ ${player.name} secured a Relic! (+1 score)")
    }

    // Effect resolution
    when {
      // 1. GHOST WHISTLE: Next eligible player draws 1 card
      card.id.startsWith("haunt_whistle") -> {
        SoundEffects.play(SoundEffects.SoundType.WHISTLE)
        val nextIdx = getNextPlayerIndex(activeIdx, newTurnDirection, updatedPlayers.size)
        val victim = updatedPlayers[nextIdx]
        val (drawn, newDeck) = drawCardsFromDeck(current.drawPile, newDiscard, 1)
        val updatedVictim = victim.addCards(drawn).let {
          if (it.secretMission.type == MissionType.THE_GHOST_HUNTER) {
            it.copy(
              hauntedSurvivals = it.hauntedSurvivals + 1,
              secretMission = it.secretMission.addProgress(1)
            )
          } else it
        }
        updatedPlayers[nextIdx] = updatedVictim
        logList.add("📢 Ghost Whistle shrieks! ${victim.name} drew 1 card.")
      }

      // 2. BLACKOUT: Disable target player for 1 round
      card.id.startsWith("haunt_blackout") -> {
        val targetIdx = targetPlayerIndex ?: getNextPlayerIndex(activeIdx, newTurnDirection, updatedPlayers.size)
        val target = updatedPlayers[targetIdx]
        updatedPlayers[targetIdx] = target.copy(isBlackedOut = true)
        player = player.copy(
          sabotagesDone = player.sabotagesDone + 1,
          score = player.score + 1
        )
        if (player.secretMission.type == MissionType.THE_TRICKSTER) {
          player = player.copy(secretMission = player.secretMission.addProgress(1))
        }
        updatedPlayers[activeIdx] = player
        logList.add("🌑 Blackout! ${target.name}'s abilities were shrouded in darkness.")
      }

      // 3. POSSESSION: Steal 1 random card from target
      card.id.startsWith("haunt_possession") -> {
        val targetIdx = targetPlayerIndex ?: getNextPlayerIndex(activeIdx, newTurnDirection, updatedPlayers.size)
        val target = updatedPlayers[targetIdx]
        if (target.hand.isNotEmpty()) {
          val stolenCard = target.hand.random()
          val (targetAfter, _) = target.removeCard(stolenCard.id)
          updatedPlayers[targetIdx] = targetAfter
          player = player.addCard(stolenCard).copy(
            sabotagesDone = player.sabotagesDone + 1,
            score = player.score + 1
          )
          if (player.secretMission.type == MissionType.THE_TRICKSTER) {
            player = player.copy(secretMission = player.secretMission.addProgress(1))
          }
          updatedPlayers[activeIdx] = player
          logList.add("👻 Possession! ${player.name} stole a card from ${target.name}!")
        }
      }

      // 4. WRONG PLATFORM: Displace target, costs them 1 resolve
      card.id.startsWith("haunt_wrong_platform") -> {
        val targetIdx = targetPlayerIndex ?: getNextPlayerIndex(activeIdx, newTurnDirection, updatedPlayers.size)
        val target = updatedPlayers[targetIdx]
        val newResolve = (target.resolve - 1).coerceAtLeast(0)
        updatedPlayers[targetIdx] = target.copy(resolve = newResolve)
        player = player.copy(
          sabotagesDone = player.sabotagesDone + 1,
          score = player.score + 1
        )
        if (player.secretMission.type == MissionType.THE_TRICKSTER) {
          player = player.copy(secretMission = player.secretMission.addProgress(1))
        }
        updatedPlayers[activeIdx] = player
        logList.add("⛔ Wrong Platform! ${target.name} lost 1 Resolve!")
      }

      // 5. PHANTOM SWITCH: signature mechanic
      card.id.startsWith("chaos_phantom_switch") -> {
        SoundEffects.play(SoundEffects.SoundType.PHANTOM_SWITCH)
        val chosenBranch = switchChoice?.first ?: SwitchBranch.SPECTRAL_BYPASS
        val toggleHaunt = switchChoice?.second ?: !newTrainMap.isCarriageHaunted
        newTrainMap = newTrainMap.copy(
          activeBranch = chosenBranch,
          isCarriageHaunted = toggleHaunt,
          progressInStation = (newTrainMap.progressInStation + 1).coerceAtMost(newTrainMap.maxProgressPerStation)
        )
        logList.add("🔀 PHANTOM SWITCH engaged! Train shifted to ${chosenBranch.label}. Haunted: $toggleHaunt")
      }

      // 6. DERAILMENT: Halt progress & change suit
      card.id.startsWith("chaos_derailment") -> {
        SoundEffects.play(SoundEffects.SoundType.HAZARD)
        newTrainMap = newTrainMap.copy(
          progressInStation = (newTrainMap.progressInStation - 1).coerceAtLeast(0)
        )
        logList.add("💥 DERAILMENT! Train emergency brake pulled. Active suit set to ${newActiveSuit.displayName}")
      }

      // 7. TIME LOOP: Reverse turn direction
      card.id.startsWith("chaos_time_loop") -> {
        newTurnDirection *= -1
        logList.add("⏳ TIME LOOP! Turn sequence reversed (${if (newTurnDirection == 1) "Clockwise" else "Counter-Clockwise"})")
      }

      // 8. TICKET EXCHANGE: Swap random card with target
      card.id.startsWith("chaos_ticket_exchange") -> {
        val targetIdx = targetPlayerIndex ?: getNextPlayerIndex(activeIdx, newTurnDirection, updatedPlayers.size)
        val target = updatedPlayers[targetIdx]
        if (player.hand.isNotEmpty() && target.hand.isNotEmpty()) {
          val myCard = player.hand.random()
          val targetCard = target.hand.random()
          val (pAfter, _) = player.removeCard(myCard.id)
          val (tAfter, _) = target.removeCard(targetCard.id)
          updatedPlayers[activeIdx] = pAfter.addCard(targetCard)
          updatedPlayers[targetIdx] = tAfter.addCard(myCard)
          logList.add("🤝 Ticket Exchange! ${player.name} and ${target.name} swapped cards.")
        }
      }

      // 9. FINAL WHISTLE: Instant advance to next station
      card.id.startsWith("chaos_final_whistle") -> {
        SoundEffects.play(SoundEffects.SoundType.WHISTLE)
        newTrainMap = newTrainMap.copy(progressInStation = newTrainMap.maxProgressPerStation)
        logList.add("🚂 FINAL WHISTLE! Train surges ahead to the next Station!")
      }

      // 10. RELIC: SILVER TICKET
      card.id.startsWith("relic_silver_ticket") -> {
        newTrainMap = newTrainMap.copy(
          progressInStation = (newTrainMap.progressInStation + 1).coerceAtMost(newTrainMap.maxProgressPerStation)
        )
        logList.add("🎫 Silver Ticket granted smooth transit through the tracks.")
      }

      // 11. RELIC: GHOST LANTERN
      card.id.startsWith("relic_ghost_lantern") -> {
        newTrainMap = newTrainMap.copy(isCarriageHaunted = false)
        player = player.copy(
          defensesSuccessful = player.defensesSuccessful + 1,
          score = player.score + 1
        )
        if (player.secretMission.type == MissionType.THE_GUARDIAN) {
          player = player.copy(secretMission = player.secretMission.addProgress(1))
        }
        updatedPlayers[activeIdx] = player
        logList.add("🏮 Ghost Lantern banishes all haunts and protects the carriage!")
      }

      // 12. RELIC: LOST KEY
      card.id.startsWith("relic_lost_key") -> {
        val (drawn, _) = drawCardsFromDeck(current.drawPile, newDiscard, 2)
        player = player.addCards(drawn).copy(score = player.score + 2)
        updatedPlayers[activeIdx] = player
        logList.add("🗝️ Lost Key opened a secret compartment! Drew 2 cards & +2 score.")
      }

      // 13. RELIC: SOUL COIN
      card.id.startsWith("relic_soul_coin") -> {
        player = player.copy(resolve = player.resolve + 2)
        if (player.secretMission.type == MissionType.THE_LAST_PASSENGER && player.resolve >= 4) {
          player = player.copy(secretMission = player.secretMission.addProgress(1))
        }
        updatedPlayers[activeIdx] = player
        logList.add("🪙 Soul Coin enriched ${player.name} with +2 Resolve!")
      }

      // 14. Rail Throttle (Advance)
      card.symbol == "⏩" -> {
        newTrainMap = newTrainMap.copy(
          progressInStation = newTrainMap.progressInStation + 1
        )
        logList.add("⏩ Train throttled forward (+1 track progress)!")
      }

      // 15. Rail Spark (Resolve)
      card.symbol == "⚡" -> {
        player = player.copy(resolve = player.resolve + 1)
        updatedPlayers[activeIdx] = player
        logList.add("⚡ Firebox sparks! ${player.name} gained +1 Resolve.")
      }
    }

    // Check if player has emptied their hand
    if (player.hand.isEmpty()) {
      player = player.copy(hasEscaped = true, score = player.score + 8)
      if (player.secretMission.type == MissionType.THE_ESCAPIST) {
        player = player.copy(secretMission = player.secretMission.addProgress(1))
      }
      updatedPlayers[activeIdx] = player
      logList.add("🚪 ${player.name} played all cards and ESCAPED! (+8 points)")
      finishMatch(updatedPlayers, newTrainMap, logList)
      return
    }

    // Check Train Map Station Advance
    if (newTrainMap.progressInStation >= newTrainMap.maxProgressPerStation) {
      val nextStation = newTrainMap.currentStation.nextStation()
      if (nextStation != null) {
        newTrainMap = newTrainMap.copy(
          currentStation = nextStation,
          progressInStation = 0,
          historyEvents = newTrainMap.historyEvents + "Arrived at ${nextStation.displayName}"
        )
        // Station reached! Trigger station event modal
        val stationEvent = StationEventData(
          station = nextStation,
          title = nextStation.displayName,
          description = nextStation.eventDescription,
          rewardText = getStationRewardDescription(nextStation)
        )
        applyStationEventEffect(nextStation, updatedPlayers)
        _state.update {
          it.copy(
            players = updatedPlayers,
            discardPile = newDiscard,
            activeSuit = newActiveSuit,
            activeSymbol = newActiveSymbol,
            trainMap = newTrainMap,
            activeStationEvent = stationEvent,
            phase = GamePhase.STATION_EVENT_DIALOG,
            pendingAction = null,
            recentLogs = logList + it.recentLogs.take(6)
          )
        }
        return
      } else {
        // Reached THE LAST STOP! Game concludes
        logList.add("🏁 The Phantom Express pulls into THE LAST STOP!")
        finishMatch(updatedPlayers, newTrainMap, logList)
        return
      }
    }

    advanceToNextPlayer(updatedPlayers, newDiscard, newActiveSuit, newActiveSymbol, newTrainMap, newTurnDirection, logList)
  }

  fun drawCardForActivePlayer() {
    val current = _state.value
    if (current.phase != GamePhase.PLAYING) return
    if (current.currentTurnHasDrawn) {
      // Already drew this turn, pass turn
      passTurn()
      return
    }

    SoundEffects.play(SoundEffects.SoundType.CARD_DRAW)
    val activeIdx = current.activePlayerIndex
    val player = current.players[activeIdx]
    val (drawn, newDeck) = drawCardsFromDeck(current.drawPile, current.discardPile, 1)

    if (drawn.isEmpty()) {
      passTurn()
      return
    }

    val updatedPlayer = player.addCards(drawn)
    val updatedPlayers = current.players.toMutableList()
    updatedPlayers[activeIdx] = updatedPlayer

    val drawnCard = drawn.first()
    val canPlayDrawn = drawnCard.canPlayOn(current.activeSuit, current.activeSymbol)

    _state.update {
      it.copy(
        players = updatedPlayers,
        drawPile = newDeck,
        currentTurnHasDrawn = true,
        recentLogs = listOf("${player.name} drew a card from the spectral deck.") + it.recentLogs.take(8)
      )
    }

    // If bot and can play drawn, bot will handle in its loop
  }

  fun passTurn() {
    val current = _state.value
    advanceToNextPlayer(
      players = current.players,
      discard = current.discardPile,
      suit = current.activeSuit,
      symbol = current.activeSymbol,
      trainMap = current.trainMap,
      direction = current.turnDirection,
      logs = listOf("${current.activePlayer?.name ?: "Player"} passed their turn.")
    )
  }

  fun dismissStationEvent() {
    val current = _state.value
    val nextIdx = getNextPlayerIndex(current.activePlayerIndex, current.turnDirection, current.players.size)
    val nextPlayer = current.players[nextIdx]

    _state.update {
      it.copy(
        activePlayerIndex = nextIdx,
        activeStationEvent = null,
        currentTurnHasDrawn = false,
        phase = if (nextPlayer.isBot) GamePhase.PLAYING else GamePhase.PRIVACY_HANDOVER
      )
    }

    if (nextPlayer.isBot) {
      triggerBotTurn()
    }
  }

  private fun advanceToNextPlayer(
    players: List<Player>,
    discard: List<Card>,
    suit: CardSuit,
    symbol: String,
    trainMap: TrainMap,
    direction: Int,
    logs: List<String>
  ) {
    val nextIdx = getNextPlayerIndex(_state.value.activePlayerIndex, direction, players.size)
    val nextPlayer = players[nextIdx]

    // Clear blackout on next player if active
    val updatedPlayers = players.toMutableList()
    if (nextPlayer.isBlackedOut) {
      updatedPlayers[nextIdx] = nextPlayer.copy(isBlackedOut = false)
    }

    _state.update {
      it.copy(
        players = updatedPlayers,
        activePlayerIndex = nextIdx,
        discardPile = discard,
        activeSuit = suit,
        activeSymbol = symbol,
        trainMap = trainMap,
        turnDirection = direction,
        pendingAction = null,
        currentTurnHasDrawn = false,
        phase = if (nextPlayer.isBot) GamePhase.PLAYING else GamePhase.PRIVACY_HANDOVER,
        recentLogs = logs + it.recentLogs.take(6)
      )
    }

    if (nextPlayer.isBot) {
      triggerBotTurn()
    }
  }

  private fun triggerBotTurn() {
    scope.launch {
      _state.update { it.copy(isBotThinking = true) }
      delay(900) // Realistic pacing for bot turn observation

      val current = _state.value
      val bot = current.activePlayer
      if (bot == null || !bot.isBot || current.phase != GamePhase.PLAYING) {
        _state.update { it.copy(isBotThinking = false) }
        return@launch
      }

      // Check if bot should announce Last Ticket
      if (bot.handSize <= 2 && !bot.lastTicketAnnounced) {
        if (Random.nextFloat() < 0.9f) {
          announceLastTicket()
          delay(400)
        }
      }

      // Find playable cards
      val playableCards = bot.hand.filter { it.canPlayOn(current.activeSuit, current.activeSymbol) }
      if (playableCards.isNotEmpty()) {
        // Prefer Chaos or Relic if available, else highest matching
        val chosenCard = playableCards.sortedByDescending {
          when (it.type) {
            CardType.CHAOS -> 4
            CardType.RELIC -> 3
            CardType.HAUNT -> 2
            CardType.RAIL -> 1
          }
        }.first()

        // Handle target if needed
        val targetIdx = current.players.indices.filter { it != current.activePlayerIndex }.randomOrNull()

        if (chosenCard.id.startsWith("chaos_phantom_switch")) {
          resolveCardPlay(
            card = chosenCard,
            targetPlayerIndex = null,
            chosenSuit = null,
            switchChoice = Pair(SwitchBranch.SPECTRAL_BYPASS, !current.trainMap.isCarriageHaunted)
          )
        } else if (chosenCard.id.startsWith("chaos_derailment")) {
          val randomSuit = listOf(CardSuit.EMBER, CardSuit.MIST, CardSuit.THORN, CardSuit.MOON).random()
          resolveCardPlay(
            card = chosenCard,
            targetPlayerIndex = null,
            chosenSuit = randomSuit,
            switchChoice = null
          )
        } else {
          resolveCardPlay(
            card = chosenCard,
            targetPlayerIndex = targetIdx,
            chosenSuit = null,
            switchChoice = null
          )
        }
      } else {
        // Bot draws a card
        drawCardForActivePlayer()
        delay(600)
        // Check if drawn card is playable
        val afterDrawState = _state.value
        val afterDrawBot = afterDrawState.activePlayer
        val drawnPlayable = afterDrawBot?.hand?.filter { it.canPlayOn(afterDrawState.activeSuit, afterDrawState.activeSymbol) }
        if (!drawnPlayable.isNullOrEmpty()) {
          val cardToPlay = drawnPlayable.first()
          val targetIdx = afterDrawState.players.indices.filter { it != afterDrawState.activePlayerIndex }.randomOrNull()
          resolveCardPlay(cardToPlay, targetPlayerIndex = targetIdx, chosenSuit = null, switchChoice = null)
        } else {
          passTurn()
        }
      }

      _state.update { it.copy(isBotThinking = false) }
    }
  }

  private fun finishMatch(players: List<Player>, trainMap: TrainMap, logs: List<String>) {
    SoundEffects.play(SoundEffects.SoundType.VICTORY)

    // Calculate final scores and mission bonus points
    val scoredPlayers = players.map { p ->
      var total = p.score
      val mission = p.secretMission
      val isMissionSuccess = mission.currentProgress >= mission.type.targetProgress
      if (isMissionSuccess) {
        total += mission.type.rewardPoints
      }
      // If player reached final station with >= 4 resolve and has the mission:
      if (mission.type == MissionType.THE_LAST_PASSENGER && p.resolve >= 4) {
        total += mission.type.rewardPoints
      }
      p.copy(
        score = total,
        secretMission = mission.copy(isCompleted = isMissionSuccess)
      )
    }

    // Sort by score desc, then mission completed, then relics collected
    val ranking = scoredPlayers.sortedWith(
      compareByDescending<Player> { it.score }
        .thenByDescending { if (it.secretMission.isCompleted) 1 else 0 }
        .thenByDescending { it.relicsCollected }
    )

    val winner = ranking.firstOrNull()

    _state.update {
      it.copy(
        players = scoredPlayers,
        trainMap = trainMap,
        phase = GamePhase.GAME_OVER,
        winner = winner,
        finalScoreRanking = ranking,
        recentLogs = listOf("🏆 ${winner?.name ?: "Someone"} emerges victorious from the Phantom Express!") + logs
      )
    }
  }

  private fun getNextPlayerIndex(currentIndex: Int, direction: Int, totalPlayers: Int): Int {
    var next = (currentIndex + direction) % totalPlayers
    if (next < 0) next += totalPlayers
    return next
  }

  private fun drawCardsFromDeck(
    drawPile: List<Card>,
    discardPile: List<Card>,
    count: Int
  ): Pair<List<Card>, List<Card>> {
    var deck = drawPile.toMutableList()
    val drawn = mutableListOf<Card>()

    for (i in 0 until count) {
      if (deck.isEmpty()) {
        if (discardPile.size > 1) {
          // Reshuffle all except top card
          val top = discardPile.last()
          deck = discardPile.dropLast(1).shuffled().toMutableList()
        } else {
          // Deck exhausted, create fresh reshuffled batch
          deck = DeckFactory.createStandardDeck().toMutableList()
        }
      }
      if (deck.isNotEmpty()) {
        drawn.add(deck.removeAt(0))
      }
    }
    return Pair(drawn, deck)
  }

  private fun getStationRewardDescription(station: StationId): String {
    return when (station) {
      StationId.ABANDONED_PLATFORM -> "+1 Resolve to all passengers"
      StationId.WHISPERING_TUNNEL -> "Fog clears: Each passenger inspects their mission"
      StationId.LOCKED_CARRIAGE -> "+1 Relic to the lowest scoring passenger"
      StationId.PHANTOM_JUNCTION -> "Phantom Switch is primed! Next switch cost is free"
      StationId.THE_LAST_STOP -> "Final reckoning: +8 to all escaped passengers!"
    }
  }

  private fun applyStationEventEffect(station: StationId, players: MutableList<Player>) {
    when (station) {
      StationId.ABANDONED_PLATFORM -> {
        for (i in players.indices) {
          players[i] = players[i].copy(resolve = players[i].resolve + 1)
        }
      }
      StationId.LOCKED_CARRIAGE -> {
        val minScoreIdx = players.indices.minByOrNull { players[it].score } ?: 0
        val p = players[minScoreIdx]
        players[minScoreIdx] = p.copy(
          relicsCollected = p.relicsCollected + 1,
          score = p.score + 1
        )
      }
      else -> {}
    }
  }
}
