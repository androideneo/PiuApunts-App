package com.example.data.model

import androidx.compose.ui.graphics.Color

/**
 * Local sample demo friends for the optional friend challenges experience.
 * Clearly labeled as local demo profiles — NOT real connected user accounts.
 */
data class DemoFriendProfile(
    val id: String,
    val displayName: String,
    val courseLabel: String,
    val initials: String,
    val avatarColor: Color,
    val baseAccuracy: Float, // Balanced accuracy (0.0..1.0)
    val minSecPerQuestion: Int,
    val maxSecPerQuestion: Int
)

enum class FriendChallengeWinner {
    USER,
    FRIEND,
    TIE
}

data class FriendChallengeOutcome(
    val winner: FriendChallengeWinner,
    val reasonText: String
)

object FriendChallengeCatalog {
    val demoFriends: List<DemoFriendProfile> = listOf(
        DemoFriendProfile(
            id = "arnau",
            displayName = "Arnau (demo)",
            courseLabel = "4t d'ESO · Perfil de demostració",
            initials = "AR",
            avatarColor = Color(0xFF3B6FA8),
            baseAccuracy = 0.72f,
            minSecPerQuestion = 5,
            maxSecPerQuestion = 9
        ),
        DemoFriendProfile(
            id = "claudia",
            displayName = "Clàudia (demo)",
            courseLabel = "4t d'ESO · Perfil de demostració",
            initials = "CL",
            avatarColor = Color(0xFF1F7A6A),
            baseAccuracy = 0.80f,
            minSecPerQuestion = 6,
            maxSecPerQuestion = 11
        ),
        DemoFriendProfile(
            id = "biel",
            displayName = "Biel (demo)",
            courseLabel = "4t d'ESO · Perfil de demostració",
            initials = "BI",
            avatarColor = Color(0xFFC94E43),
            baseAccuracy = 0.62f,
            minSecPerQuestion = 4,
            maxSecPerQuestion = 8
        ),
        DemoFriendProfile(
            id = "ona",
            displayName = "Ona (demo)",
            courseLabel = "4t d'ESO · Perfil de demostració",
            initials = "ON",
            avatarColor = Color(0xFF7B6BB8),
            baseAccuracy = 0.76f,
            minSecPerQuestion = 6,
            maxSecPerQuestion = 10
        )
    )

    /**
     * Official ranking rule:
     * 1. Primary criterion: highest number of correct answers (accuracy over speed).
     * 2. Tie-breaker: faster completion time ONLY when both participants tie on correct answers.
     */
    fun determineOutcome(
        userCorrect: Int,
        userTimeSeconds: Int,
        friendCorrect: Int,
        friendTimeSeconds: Int,
        friendName: String
    ): FriendChallengeOutcome = when {
        userCorrect > friendCorrect -> FriendChallengeOutcome(
            winner = FriendChallengeWinner.USER,
            reasonText = "Has guanyat perquè has aconseguit més encerts ($userCorrect vs $friendCorrect)."
        )
        friendCorrect > userCorrect -> FriendChallengeOutcome(
            winner = FriendChallengeWinner.FRIEND,
            reasonText = "$friendName ha guanyat perquè ha aconseguit més encerts ($friendCorrect vs $userCorrect)."
        )
        userTimeSeconds < friendTimeSeconds -> FriendChallengeOutcome(
            winner = FriendChallengeWinner.USER,
            reasonText = "Empat a encerts ($userCorrect)! Has guanyat per millor temps (${formatDuration(userTimeSeconds)} vs ${formatDuration(friendTimeSeconds)})."
        )
        friendTimeSeconds < userTimeSeconds -> FriendChallengeOutcome(
            winner = FriendChallengeWinner.FRIEND,
            reasonText = "Empat a encerts ($userCorrect)! $friendName ha guanyat per millor temps (${formatDuration(friendTimeSeconds)} vs ${formatDuration(userTimeSeconds)})."
        )
        else -> FriendChallengeOutcome(
            winner = FriendChallengeWinner.TIE,
            reasonText = "Empat total! Mateix nombre d'encerts ($userCorrect) i mateix temps (${formatDuration(userTimeSeconds)})."
        )
    }

    fun formatDuration(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }
}
