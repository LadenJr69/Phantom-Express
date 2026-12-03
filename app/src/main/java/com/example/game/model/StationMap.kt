package com.example.game.model

enum class StationId(
  val index: Int,
  val displayName: String,
  val subtitle: String,
  val eventDescription: String,
  val icon: String
) {
  ABANDONED_PLATFORM(
    index = 0,
    displayName = "Abandoned Platform",
    subtitle = "The mist rises from cold iron tracks",
    eventDescription = "All passengers receive +1 Resolve as the spectral furnace ignites.",
    icon = "🚏"
  ),
  WHISPERING_TUNNEL(
    index = 1,
    displayName = "Whispering Tunnel",
    subtitle = "Echoes of lost travelers fill the corridors",
    eventDescription = "Darkness descends! Hands become obscured, and passing required +1 card.",
    icon = "🚇"
  ),
  LOCKED_CARRIAGE(
    index = 2,
    displayName = "Locked Carriage",
    subtitle = "Heavy brass padlocks bar the way forward",
    eventDescription = "A sealed chamber! Players with Keys or Lanterns discover bonus relics.",
    icon = "🗝️"
  ),
  PHANTOM_JUNCTION(
    index = 3,
    displayName = "Phantom Junction",
    subtitle = "The tracks split into spectral diverging realities",
    eventDescription = "The Phantom Switch engages! Route switch state alters train destiny.",
    icon = "🔀"
  ),
  THE_LAST_STOP(
    index = 4,
    displayName = "The Last Stop",
    subtitle = "End of the line — escape or be forever claimed",
    eventDescription = "Final destination reached! All secret missions are tallied.",
    icon = "🏁"
  );

  fun nextStation(): StationId? {
    val nextIdx = index + 1
    return entries.find { it.index == nextIdx }
  }
}

enum class SwitchBranch(val label: String, val effectText: String) {
  MAIN_LINE("Silver Rail (Standard)", "Standard progression, smooth steam pace."),
  SPECTRAL_BYPASS("Phantom Bypass (Haunted)", "Shortcut +2 progress, but haunted hazards activate!")
}

data class TrainMap(
  val currentStation: StationId = StationId.ABANDONED_PLATFORM,
  val progressInStation: Int = 0, // 0 to 3 to advance to next station
  val maxProgressPerStation: Int = 3,
  val activeBranch: SwitchBranch = SwitchBranch.MAIN_LINE,
  val isCarriageHaunted: Boolean = false,
  val isCarriageLocked: Boolean = false,
  val historyEvents: List<String> = listOf("Train departed from the Abandoned Platform.")
) {
  val totalProgress: Int
    get() = currentStation.index * maxProgressPerStation + progressInStation

  val isFinalStation: Boolean
    get() = currentStation == StationId.THE_LAST_STOP
}
