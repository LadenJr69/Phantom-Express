package com.example

import com.example.game.engine.DeckFactory
import com.example.game.engine.GameEngine
import com.example.game.engine.GamePhase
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun testCardMatchingRules() {
    val emberThree = Card(
      id = "test_1",
      name = "Ember III",
      type = CardType.RAIL,
      suit = CardSuit.EMBER,
      symbol = "III",
      description = "Test"
    )

    // Matches same suit
    assertTrue(emberThree.canPlayOn(activeSuit = CardSuit.EMBER, activeSymbol = "V"))

    // Matches same symbol
    assertTrue(emberThree.canPlayOn(activeSuit = CardSuit.MOON, activeSymbol = "III"))

    // Rejects different suit and different symbol
    assertFalse(emberThree.canPlayOn(activeSuit = CardSuit.THORN, activeSymbol = "IV"))

    // Wild / Chaos card matches any suit or symbol
    val phantomSwitch = Card(
      id = "chaos_phantom_switch_1",
      name = "Phantom Switch",
      type = CardType.CHAOS,
      suit = CardSuit.NONE,
      symbol = "🔀",
      description = "Test Wild"
    )
    assertTrue(phantomSwitch.canPlayOn(activeSuit = CardSuit.MIST, activeSymbol = "I"))
    assertTrue(phantomSwitch.canPlayOn(activeSuit = CardSuit.THORN, activeSymbol = "IX"))
  }

  @Test
  fun testDeckGeneration() {
    val deck = DeckFactory.createStandardDeck()
    assertTrue("Deck should contain at least 40 cards", deck.size >= 40)

    val railCards = deck.filter { it.type == CardType.RAIL }
    val hauntCards = deck.filter { it.type == CardType.HAUNT }
    val chaosCards = deck.filter { it.type == CardType.CHAOS }
    val relicCards = deck.filter { it.type == CardType.RELIC }

    assertTrue("Should have Rail cards", railCards.isNotEmpty())
    assertTrue("Should have Haunt cards", hauntCards.isNotEmpty())
    assertTrue("Should have Chaos cards", chaosCards.isNotEmpty())
    assertTrue("Should have Relic cards", relicCards.isNotEmpty())
  }

  @Test
  fun testSecretMissionProgress() {
    val mission = SecretMission(type = MissionType.THE_COLLECTOR)
    assertFalse(mission.isCompleted)
    assertEquals(0, mission.currentProgress)

    val step1 = mission.addProgress(1)
    assertEquals(1, step1.currentProgress)
    assertFalse(step1.isCompleted)

    val step3 = step1.addProgress(2)
    assertEquals(3, step3.currentProgress)
    assertTrue(step3.isCompleted)
  }

  @Test
  fun testTrainMapStationAdvancement() {
    var map = TrainMap(currentStation = StationId.ABANDONED_PLATFORM, progressInStation = 0)
    assertEquals(StationId.ABANDONED_PLATFORM, map.currentStation)

    val next = map.currentStation.nextStation()
    assertNotNull(next)
    assertEquals(StationId.WHISPERING_TUNNEL, next)

    val finalStation = StationId.THE_LAST_STOP
    assertEquals(null, finalStation.nextStation())
  }

  @Test
  fun testPlayerHandRemoval() {
    val card = Card("c1", "Mist I", CardType.RAIL, CardSuit.MIST, "I", "")
    val player = Player(
      id = "p1",
      name = "Test",
      avatar = PassengerAvatar.CONDUCTOR,
      secretMission = SecretMission(MissionType.THE_ESCAPIST),
      hand = listOf(card)
    )

    assertEquals(1, player.handSize)
    val (afterRemoval, removed) = player.removeCard("c1")
    assertEquals(0, afterRemoval.handSize)
    assertEquals("c1", removed?.id)
  }

  @Test
  fun testGameEngineLobbyAndMatchStart() {
    val engine = GameEngine()
    engine.openLobby()
    assertEquals(GamePhase.LOBBY, engine.state.value.phase)
    assertTrue(engine.state.value.players.size >= 2)

    engine.addPlayer("Guest Passenger", PassengerAvatar.GAMBLER, isBot = true)
    assertEquals(4, engine.state.value.players.size)

    engine.startMatch()
    // Should have dealt hands and set up game
    val state = engine.state.value
    assertTrue(state.phase == GamePhase.PLAYING || state.phase == GamePhase.PRIVACY_HANDOVER)
    assertEquals(4, state.players.size)
    for (p in state.players) {
      assertEquals(5, p.handSize)
      assertEquals(2, p.resolve)
      assertNotNull(p.secretMission)
    }
  }
}
