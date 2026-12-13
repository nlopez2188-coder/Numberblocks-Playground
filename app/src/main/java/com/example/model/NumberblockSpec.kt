package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NbEightPink
import com.example.ui.theme.NbFiveCyan
import com.example.ui.theme.NbFourGreen
import com.example.ui.theme.NbNineDarkGrey
import com.example.ui.theme.NbNineLightGrey
import com.example.ui.theme.NbNineMediumGrey
import com.example.ui.theme.NbOneRed
import com.example.ui.theme.NbSevenViolet
import com.example.ui.theme.NbSixPurple
import com.example.ui.theme.NbTenWhite
import com.example.ui.theme.NbThreeYellow
import com.example.ui.theme.NbTwoOrange

data class NumberblockSpec(
    val value: Int,
    val word: String,
    val cols: Int,
    val rows: Int,
    val badgeColor: Color,
    val badgeTextColor: Color,
    val hasRedOutline: Boolean = false,
    val ttsPitch: Float,
    val spawnLines: List<String>,
    val tapLines: List<String>
) {
    fun cubeColorAt(col: Int, rowFromBottom: Int): Color {
        return when (value) {
            1 -> NbOneRed
            2 -> NbTwoOrange
            3 -> NbThreeYellow
            4 -> NbFourGreen
            5 -> NbFiveCyan
            6 -> NbSixPurple
            7 -> RAINBOW_COLORS[rowFromBottom % RAINBOW_COLORS.size]
            8 -> NbEightPink
            9 -> GREY_SHADES[col % GREY_SHADES.size]
            10 -> NbTenWhite
            else -> NbOneRed
        }
    }

    companion object {
        val RAINBOW_COLORS = listOf(
            NbOneRed,
            NbTwoOrange,
            NbThreeYellow,
            NbFourGreen,
            NbFiveCyan,
            Color(0xFF3949AB),
            NbSevenViolet
        )

        val GREY_SHADES = listOf(
            NbNineLightGrey,
            NbNineMediumGrey,
            NbNineDarkGrey
        )

        val ALL: List<NumberblockSpec> = listOf(
            NumberblockSpec(
                value = 1,
                word = "One",
                cols = 1,
                rows = 1,
                badgeColor = NbOneRed,
                badgeTextColor = Color.White,
                ttsPitch = 1.38f,
                spawnLines = listOf("One! Hello world!", "I am One! Ready to count!"),
                tapLines = listOf("One! Just one little red block!", "I'm One! Let's add up!")
            ),
            NumberblockSpec(
                value = 2,
                word = "Two",
                cols = 1,
                rows = 2,
                badgeColor = NbTwoOrange,
                badgeTextColor = Color.White,
                ttsPitch = 1.28f,
                spawnLines = listOf("Two! One, two!", "Hello, I am Two!"),
                tapLines = listOf("Two! I'm orange and bouncy!", "One, two, that is me!")
            ),
            NumberblockSpec(
                value = 3,
                word = "Three",
                cols = 1,
                rows = 3,
                badgeColor = NbThreeYellow,
                badgeTextColor = Color(0xFF172554),
                ttsPitch = 1.22f,
                spawnLines = listOf("Three! Look at me!", "Yellow Three is here!"),
                tapLines = listOf("One, two, three! Everybody look at me!", "I am Three!")
            ),
            NumberblockSpec(
                value = 4,
                word = "Four",
                cols = 2,
                rows = 2,
                badgeColor = NbFourGreen,
                badgeTextColor = Color.White,
                ttsPitch = 1.12f,
                spawnLines = listOf("Four! I am a green square!", "Square Four reporting in!"),
                tapLines = listOf("Four sides, four corners! I love being a square!", "I am Four!")
            ),
            NumberblockSpec(
                value = 5,
                word = "Five",
                cols = 1,
                rows = 5,
                badgeColor = NbFiveCyan,
                badgeTextColor = Color.White,
                ttsPitch = 1.08f,
                spawnLines = listOf("Five! High five!", "Cyan Five, alive!"),
                tapLines = listOf("Give me five! I am Five!", "One, two, three, four, five!")
            ),
            NumberblockSpec(
                value = 6,
                word = "Six",
                cols = 2,
                rows = 3,
                badgeColor = NbSixPurple,
                badgeTextColor = Color.White,
                ttsPitch = 1.02f,
                spawnLines = listOf("Six! Two by three purple!", "I am Six! Let's play!"),
                tapLines = listOf("Two, four, six! I'm a purple two by three!", "I am Six!")
            ),
            NumberblockSpec(
                value = 7,
                word = "Seven",
                cols = 1,
                rows = 7,
                badgeColor = NbSevenViolet,
                badgeTextColor = Color.White,
                ttsPitch = 1.05f,
                spawnLines = listOf("Seven! All the rainbow colors and violet!", "Lucky Seven is here!"),
                tapLines = listOf("Red, orange, yellow, green, cyan, blue, and violet! I am Seven!", "Rainbow power, Seven!")
            ),
            NumberblockSpec(
                value = 8,
                word = "Eight",
                cols = 2,
                rows = 4,
                badgeColor = NbEightPink,
                badgeTextColor = Color.White,
                ttsPitch = 0.96f,
                spawnLines = listOf("Eight! Octoblock to the rescue!", "I am pink Eight!"),
                tapLines = listOf("Two by four makes Eight! Strong and pink!", "Octoblock, eight!")
            ),
            NumberblockSpec(
                value = 9,
                word = "Nine",
                cols = 3,
                rows = 3,
                badgeColor = Color(0xFF607D8B),
                badgeTextColor = Color.White,
                ttsPitch = 0.90f,
                spawnLines = listOf("Nine! Three by three grey square!", "I am Nine!"),
                tapLines = listOf("Light, medium, and dark grey! Three by three makes Nine!", "I'm a big square Nine!")
            ),
            NumberblockSpec(
                value = 10,
                word = "Ten",
                cols = 2,
                rows = 5,
                badgeColor = NbTenWhite,
                badgeTextColor = NbOneRed,
                hasRedOutline = true,
                ttsPitch = 0.85f,
                spawnLines = listOf("Ten! Ten ones make ten!", "I am Ten, white with a red outline!"),
                tapLines = listOf("Ten! Big two by five block!", "Count up to ten! That's me!")
            )
        )

        fun byValue(value: Int): NumberblockSpec =
            ALL.firstOrNull { it.value == value } ?: ALL.first()
    }
}
