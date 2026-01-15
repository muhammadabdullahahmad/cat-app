package com.example.cattraningapp.data.model

import androidx.annotation.DrawableRes

enum class Difficulty {
    EASY, MEDIUM, HARD
}

data class Trick(
    val id: String,
    val name: String,
    val description: String,
    val difficulty: Difficulty,
    val steps: List<String>,
    @DrawableRes val iconRes: Int? = null
)

object TrickData {
    val allTricks = listOf(
        Trick(
            id = "sit",
            name = "Sit",
            description = "Teach your cat to sit on command - a foundational trick for all training.",
            difficulty = Difficulty.EASY,
            steps = listOf(
                "Get your cat's attention with a treat held above their nose",
                "Slowly move the treat backward over their head",
                "As they look up, their bottom will naturally lower",
                "The moment they sit, click and give the treat",
                "Add the verbal cue 'Sit' once they understand the motion",
                "Practice 5-10 times per session, 2-3 sessions daily"
            )
        ),
        Trick(
            id = "high_five",
            name = "High Five",
            description = "A fun trick where your cat touches your palm with their paw.",
            difficulty = Difficulty.EASY,
            steps = listOf(
                "Start with your cat in a sitting position",
                "Hold a treat in your closed fist at their chest level",
                "Wait for them to paw at your hand",
                "Click and reward any paw movement toward your hand",
                "Gradually shape the behavior into a full paw lift",
                "Open your palm and add the cue 'High Five'",
                "Practice until they reliably touch your open palm"
            )
        ),
        Trick(
            id = "come",
            name = "Come",
            description = "Train your cat to come when called - essential for safety.",
            difficulty = Difficulty.EASY,
            steps = listOf(
                "Start in a quiet room with minimal distractions",
                "Say your cat's name followed by 'Come'",
                "Show them a high-value treat",
                "When they move toward you, click and reward",
                "Gradually increase the distance",
                "Practice in different rooms and situations",
                "Never punish your cat after they come to you"
            )
        ),
        Trick(
            id = "spin",
            name = "Spin",
            description = "Teach your cat to spin in a circle - an impressive party trick!",
            difficulty = Difficulty.MEDIUM,
            steps = listOf(
                "Hold a treat near your cat's nose",
                "Slowly lure them in a circle by moving the treat",
                "Click and reward for following the treat",
                "Gradually make the circle motion larger",
                "Reduce the lure motion over time",
                "Add the verbal cue 'Spin'",
                "Practice both clockwise and counter-clockwise"
            )
        ),
        Trick(
            id = "jump_hoop",
            name = "Jump Through Hoop",
            description = "An agility trick where your cat jumps through a hoop or ring.",
            difficulty = Difficulty.MEDIUM,
            steps = listOf(
                "Start with the hoop on the ground",
                "Lure your cat to walk through it, click and treat",
                "Gradually raise the hoop an inch at a time",
                "Only increase height when cat is comfortable",
                "Use a target stick if helpful",
                "Add the cue 'Hoop' or 'Jump'",
                "Keep sessions short to prevent fatigue"
            )
        ),
        Trick(
            id = "fetch",
            name = "Fetch",
            description = "Train your cat to retrieve objects - a challenging but rewarding trick.",
            difficulty = Difficulty.HARD,
            steps = listOf(
                "Find a toy your cat naturally likes to carry",
                "Reward any interaction with the toy",
                "Toss the toy a short distance",
                "Click when they pick it up",
                "Reward them for bringing it toward you",
                "Gradually require them to bring it closer",
                "Add the cue 'Fetch' when throwing",
                "Be patient - this can take weeks to master"
            )
        )
    )
}
