package com.example.game.model

enum class MissionType(
  val title: String,
  val subtitle: String,
  val targetProgress: Int,
  val rewardPoints: Int,
  val description: String,
  val icon: String
) {
  THE_ESCAPIST(
    title = "The Escapist",
    subtitle = "Flee the Haunted Train",
    targetProgress = 1,
    rewardPoints = 5,
    description = "Reach The Last Stop station first or escape with 2 or fewer cards.",
    icon = "🚪"
  ),
  THE_COLLECTOR(
    title = "The Collector",
    subtitle = "Amass Spectral Curios",
    targetProgress = 3,
    rewardPoints = 5,
    description = "Collect or play 3 Relic cards during your journey.",
    icon = "🗝️"
  ),
  THE_TRICKSTER(
    title = "The Trickster",
    subtitle = "Sabotage Fellow Passengers",
    targetProgress = 2,
    rewardPoints = 4,
    description = "Successfully perform 2 sabotage actions against opponents.",
    icon = "🎭"
  ),
  THE_GUARDIAN(
    title = "The Guardian",
    subtitle = "Shield Against the Haunt",
    targetProgress = 2,
    rewardPoints = 4,
    description = "Negate 2 harmful events or attacks using Lanterns or Resolve.",
    icon = "🛡️"
  ),
  THE_GHOST_HUNTER(
    title = "The Ghost Hunter",
    subtitle = "Endure Supernatural Horrors",
    targetProgress = 2,
    rewardPoints = 4,
    description = "Survive 2 haunted events or direct Haunt card assaults.",
    icon = "🕯️"
  ),
  THE_LAST_PASSENGER(
    title = "The Last Passenger",
    subtitle = "Unshakable Iron Will",
    targetProgress = 4,
    rewardPoints = 3,
    description = "Reach the final station with at least 4 Resolve points remaining.",
    icon = "⏳"
  )
}

data class SecretMission(
  val type: MissionType,
  val currentProgress: Int = 0,
  val isCompleted: Boolean = false
) {
  fun addProgress(amount: Int = 1): SecretMission {
    val newProgress = currentProgress + amount
    return copy(
      currentProgress = newProgress,
      isCompleted = newProgress >= type.targetProgress
    )
  }
}
