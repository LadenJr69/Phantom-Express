package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.engine.GameEngine
import com.example.game.engine.GamePhase
import com.example.ui.components.PhantomSwitchDialog
import com.example.ui.components.StationEventDialog
import com.example.ui.components.SuitSelectionDialog
import com.example.ui.components.TargetSelectionDialog
import com.example.ui.screens.GameBoardScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.PrivacyScreen
import com.example.ui.screens.RulesGuideScreen
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PaleMoonlight
import com.example.ui.theme.SpectralCyan
import com.example.ui.theme.SuitEmber

class MainActivity : ComponentActivity() {

  private val gameEngine = GameEngine()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
        ) {
          PhantomExpressApp(gameEngine)
        }
      }
    }
  }
}

@Composable
fun PhantomExpressApp(engine: GameEngine) {
  val state by engine.state.collectAsStateWithLifecycle()
  var showExitConfirmDialog by remember { mutableStateOf(false) }

  // Handle system back button gracefully
  BackHandler(enabled = true) {
    when (state.phase) {
      GamePhase.RULES_GUIDE -> engine.openMainMenu()
      GamePhase.LOBBY -> engine.openMainMenu()
      GamePhase.GAME_OVER -> engine.openMainMenu()
      GamePhase.PLAYING,
      GamePhase.PRIVACY_HANDOVER,
      GamePhase.TARGET_SELECTION,
      GamePhase.SWITCH_SELECTION,
      GamePhase.SUIT_SELECTION,
      GamePhase.STATION_EVENT_DIALOG -> {
        showExitConfirmDialog = true
      }
      GamePhase.MAIN_MENU -> {
        // Default system behavior or exit
      }
    }
  }

  // Active match exit confirmation dialog
  if (showExitConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showExitConfirmDialog = false },
      title = { Text(text = "Abandon Expedition?", color = SpectralCyan) },
      text = {
        Text(
          text = "Are you sure you want to return to the depot? Current match progress will be lost.",
          color = PaleMoonlight
        )
      },
      containerColor = CharcoalCard,
      confirmButton = {
        Button(
          onClick = {
            showExitConfirmDialog = false
            engine.openMainMenu()
          },
          colors = ButtonDefaults.buttonColors(containerColor = SuitEmber)
        ) {
          Text(text = "Abandon", color = ForestGreenDeep)
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitConfirmDialog = false }) {
          Text(text = "Stay on Train", color = PaleMoonlight)
        }
      }
    )
  }

  when (state.phase) {
    GamePhase.MAIN_MENU -> {
      MainMenuScreen(
        onQuickMatch = {
          engine.openLobby()
          engine.startMatch()
        },
        onOpenLobby = { engine.openLobby() },
        onOpenRules = { engine.openRulesGuide() }
      )
    }

    GamePhase.LOBBY -> {
      LobbyScreen(
        players = state.players,
        onAddPlayer = { name, avatar, isBot -> engine.addPlayer(name, avatar, isBot) },
        onRemovePlayer = { idx -> engine.removePlayer(idx) },
        onTogglePlayerType = { idx -> engine.togglePlayerType(idx) },
        onStartMatch = { engine.startMatch() },
        onBack = { engine.openMainMenu() }
      )
    }

    GamePhase.PRIVACY_HANDOVER -> {
      val nextPlayer = state.activePlayer
      if (nextPlayer != null) {
        PrivacyScreen(
          nextPlayer = nextPlayer,
          trainMap = state.trainMap,
          recentLog = state.recentLogs.firstOrNull(),
          onConfirmReady = { engine.confirmPrivacyHandover() }
        )
      }
    }

    GamePhase.PLAYING,
    GamePhase.TARGET_SELECTION,
    GamePhase.SWITCH_SELECTION,
    GamePhase.SUIT_SELECTION,
    GamePhase.STATION_EVENT_DIALOG -> {
      GameBoardScreen(
        state = state,
        onPlayCard = { cardId -> engine.playCard(cardId) },
        onDrawCard = { engine.drawCardForActivePlayer() },
        onPassTurn = { engine.passTurn() },
        onAnnounceLastTicket = { engine.announceLastTicket() }
      )

      // Modal Dialogs overlaid on top of game board
      if (state.phase == GamePhase.TARGET_SELECTION) {
        val cardName = state.pendingAction?.card?.name ?: "Special Action"
        TargetSelectionDialog(
          players = state.players,
          activePlayerIndex = state.activePlayerIndex,
          cardName = cardName,
          onSelectTarget = { targetIdx -> engine.selectTarget(targetIdx) }
        )
      }

      if (state.phase == GamePhase.SWITCH_SELECTION) {
        PhantomSwitchDialog(
          currentBranch = state.trainMap.activeBranch,
          isHaunted = state.trainMap.isCarriageHaunted,
          onConfirm = { branch, toggleHaunt ->
            engine.selectSwitch(branch, toggleHaunt)
          }
        )
      }

      if (state.phase == GamePhase.SUIT_SELECTION) {
        SuitSelectionDialog(
          onSelectSuit = { suit -> engine.selectSuit(suit) }
        )
      }

      if (state.phase == GamePhase.STATION_EVENT_DIALOG && state.activeStationEvent != null) {
        StationEventDialog(
          event = state.activeStationEvent!!,
          onDismiss = { engine.dismissStationEvent() }
        )
      }
    }

    GamePhase.GAME_OVER -> {
      GameOverScreen(
        winner = state.winner,
        ranking = state.finalScoreRanking,
        onRematch = { engine.startMatch() },
        onMainMenu = { engine.openMainMenu() }
      )
    }

    GamePhase.RULES_GUIDE -> {
      RulesGuideScreen(onBack = { engine.openMainMenu() })
    }
  }
}
