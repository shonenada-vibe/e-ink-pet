package com.shonenada.pet.renderer

import com.shonenada.pet.animation.PetAnimationAction
import com.shonenada.pet.model.PetStage

data class OverlayFrame(
    val sprite: Array<BooleanArray>,
    val offsetX: Int,
    val offsetY: Int
)

data class AnimatedPetFrame(
    val sprite: Array<BooleanArray>,
    val overlays: List<OverlayFrame> = emptyList()
)

/**
 * All pixel art sprites defined as 2D boolean arrays.
 * true = black pixel, false = white/transparent pixel.
 * Each sprite is 16x16 unless noted otherwise.
 */
object SpriteData {

    // Helper to convert string art to boolean array
    private fun sprite(vararg rows: String): Array<BooleanArray> {
        return rows.map { row ->
            row.map { it == '#' }.toBooleanArray()
        }.toTypedArray()
    }

    // --- Pet Stages ---

    val EGG = sprite(
        "......####......",
        ".....######.....",
        "....########....",
        "...##########...",
        "..############..",
        "..############..",
        "..####..######..",
        "..####..######..",
        "..############..",
        "..############..",
        "..############..",
        "...##########...",
        "....########....",
        ".....######.....",
        "......####......",
        "................"
    )

    val BABY = sprite(
        "................",
        "......####......",
        ".....######.....",
        "....########....",
        "....#..##..#....",
        "....########....",
        "....##.##.##....",
        "....########....",
        ".....######.....",
        "......####......",
        ".....##..##.....",
        "....##....##....",
        "....#......#....",
        "....##....##....",
        ".....######.....",
        "................"
    )

    val CHILD = sprite(
        ".....######.....",
        "....########....",
        "...##########...",
        "...#..####..#...",
        "...##########...",
        "...###.##.###...",
        "...##########...",
        "....########....",
        "......####......",
        ".....######.....",
        "....########....",
        "...####..####...",
        "..##........##..",
        "..#..........#..",
        "..##........##..",
        "...##########..."
    )

    val TEEN = sprite(
        "....########....",
        "...##########...",
        "..############..",
        "..##..####..##..",
        "..############..",
        "..####.##.####..",
        "..############..",
        "...##########...",
        "....########....",
        "....########....",
        "...##########...",
        "..##..####..##..",
        ".##..........##.",
        ".#............#.",
        ".##..........##.",
        "..############.."
    )

    val ADULT = sprite(
        "...##########...",
        "..############..",
        ".##############.",
        ".###..####..###.",
        ".##############.",
        ".#####.##.#####.",
        ".##############.",
        "..############..",
        "...##########...",
        "...##########...",
        "..############..",
        ".##..######..##.",
        "##....####....##",
        "#......##......#",
        "##....####....##",
        ".##############."
    )

    val ELDER = sprite(
        "################",
        "##############..",
        "..############..",
        "..##..####..##..",
        "..############..",
        "..####.##.####..",
        "..############..",
        "...##########...",
        "....########....",
        "....########....",
        "...##.####.##...",
        "..##..####..##..",
        ".##...####...##.",
        ".#....####....#.",
        ".##...####...##.",
        "..############.."
    )

    // --- Mood Overlays (8x8) ---

    val HAPPY_FACE = sprite(
        "........",
        ".#..#...",
        ".#..#...",
        "........",
        "#......#",
        ".#....#.",
        "..####..",
        "........"
    )

    val SAD_FACE = sprite(
        "........",
        ".#..#...",
        ".#..#...",
        "........",
        "..####..",
        ".#....#.",
        "#......#",
        "........"
    )

    val SICK_FACE = sprite(
        "........",
        ".#..#...",
        ".#..#...",
        "........",
        "........",
        ".######.",
        "........",
        "........"
    )

    val SLEEP_ZZZ = sprite(
        ".####...",
        "....#...",
        "...#....",
        "..#.....",
        ".####...",
        "........",
        "..###...",
        "..#.#..."
    )

    val COIN = sprite(
        "..####..",
        ".######.",
        "##.##.##",
        "########",
        "########",
        "##.##.##",
        ".######.",
        "..####.."
    )

    // --- Action Icons (12x12) ---

    val ICON_FEED = sprite(
        "............",
        ".##########.",
        "#..........#",
        "#..........#",
        "#..######..#",
        "#..######..#",
        "#..######..#",
        "#..........#",
        ".#........#.",
        "..#......#..",
        "...######...",
        "............"
    )

    val ICON_PLAY = sprite(
        "....####....",
        "..########..",
        ".##########.",
        ".##.####.##.",
        ".##########.",
        ".###.##.###.",
        ".##########.",
        "..########..",
        "....####....",
        "............",
        "............",
        "............"
    )

    val ICON_CLEAN = sprite(
        "....####....",
        "...#....#...",
        "..#......#..",
        ".#..####..#.",
        "#..######..#",
        "#..######..#",
        "#..######..#",
        ".#..####..#.",
        "..#......#..",
        "...#....#...",
        "....####....",
        "............"
    )

    val ICON_SLEEP = sprite(
        "............",
        "..########..",
        "............",
        "....####....",
        "......##....",
        ".....##.....",
        "....##......",
        "....####....",
        "............",
        "......###...",
        "......#.#...",
        "............"
    )

    val ICON_STATUS = sprite(
        ".##########.",
        "#..........#",
        "#.########.#",
        "#..........#",
        "#.######...#",
        "#..........#",
        "#.########.#",
        "#..........#",
        "#.####.....#",
        "#..........#",
        ".##########.",
        "............"
    )

    val ICON_SETTINGS = sprite(
        "....####....",
        "...######...",
        ".###.##.###.",
        ".##.####.##.",
        "###.####.###",
        "###.####.###",
        "###.####.###",
        ".##.####.##.",
        ".###.##.###.",
        "...######...",
        "....####....",
        "............"
    )

    val EATING_OVERLAY = sprite(
        "........",
        "........",
        "........",
        "........",
        "########",
        ".######.",
        "..####..",
        "...##..."
    )

    // --- Animation Overlays ---

    private val SPARKLES = sprite(
        "#.......",
        ".#...#..",
        "..#.#...",
        "...#....",
        "..#.#...",
        ".#...#..",
        "....#...",
        "........"
    )

    private val SWEAT_DROP = sprite(
        "...#....",
        "..###...",
        "..###...",
        "...#....",
        "...#....",
        "........",
        "........",
        "........"
    )

    private val BUBBLE_BURST_A = sprite(
        "..#.....#..#....",
        ".#.#...#.#......",
        "..#.....#..#....",
        "................",
        ".....#.....#....",
        "....#.#...#.#...",
        ".....#.....#....",
        "................",
        "..#.........#...",
        ".#.#.......#.#..",
        "..#.........#...",
        "................",
        "....#.....#.....",
        "...#.#...#.#....",
        "....#.....#.....",
        "................"
    )

    private val BUBBLE_BURST_B = sprite(
        "....#.....#.....",
        "...#.#...#.#....",
        "....#.....#.....",
        "................",
        "..#.........#...",
        ".#.#.......#.#..",
        "..#.........#...",
        "................",
        ".....#.....#....",
        "....#.#...#.#...",
        ".....#.....#....",
        "................",
        "..#.....#..#....",
        ".#.#...#.#......",
        "..#.....#..#....",
        "................"
    )

    private val BUBBLE_BURST_C = sprite(
        "................",
        "...#.....#......",
        "..#.#...#.#.....",
        "...#.....#......",
        "................",
        ".....#.....#....",
        "....#.#...#.#...",
        ".....#.....#....",
        "................",
        "..#.........#...",
        ".#.#.......#.#..",
        "..#.........#...",
        "................",
        "....#.....#.....",
        "...#.#...#.#....",
        "....#.....#....."
    )

    private val EVOLVE_AURA = sprite(
        "..#...........#.",
        ".#.#.........#.#",
        "#...#.......#...",
        ".....#.....#....",
        "......#...#.....",
        ".......#.#......",
        "........#.......",
        "................",
        "................",
        "........#.......",
        ".......#.#......",
        "......#...#.....",
        ".....#.....#....",
        "#...#.......#...",
        ".#.#.........#.#",
        "..#...........#."
    )

    private val EVOLVE_FLASH = sprite(
        ".......##.......",
        "......####......",
        "#....######....#",
        ".#..########..#.",
        "..############..",
        "...##########...",
        "....########....",
        "#####.####.#####",
        "#####.####.#####",
        "....########....",
        "...##########...",
        "..############..",
        ".#..########..#.",
        "#....######....#",
        "......####......",
        ".......##......."
    )

    // --- Misc Sprites ---

    val POOP = sprite(
        "........",
        "..#..#..",
        ".#.##.#.",
        ".######.",
        "########",
        "########",
        ".######.",
        "........"
    )

    val GRAVESTONE = sprite(
        "....########....",
        "...##########...",
        "..############..",
        "..##..####..##..",
        "..##..#..#..##..",
        "..##..####..##..",
        "..##..#..#..##..",
        "..##..####..##..",
        "..############..",
        "..############..",
        "..############..",
        "..############..",
        "..############..",
        "################",
        "################",
        "................"
    )

    val MEDICINE = sprite(
        "....####....",
        "....####....",
        "....####....",
        "..########..",
        "..########..",
        "..##.###.##.",
        "..########..",
        "..########..",
        "..########..",
        "....####....",
        "....####....",
        "............"
    )

    private fun copySprite(sprite: Array<BooleanArray>): Array<BooleanArray> {
        return Array(sprite.size) { row -> sprite[row].copyOf() }
    }

    private fun shiftSprite(sprite: Array<BooleanArray>, dx: Int = 0, dy: Int = 0): Array<BooleanArray> {
        val shifted = Array(sprite.size) { BooleanArray(sprite[0].size) }
        for (row in sprite.indices) {
            for (col in sprite[row].indices) {
                if (!sprite[row][col]) continue
                val targetRow = row + dy
                val targetCol = col + dx
                if (targetRow in shifted.indices && targetCol in shifted[targetRow].indices) {
                    shifted[targetRow][targetCol] = true
                }
            }
        }
        return shifted
    }

    private fun withPixelEdits(
        sprite: Array<BooleanArray>,
        blackPixels: List<Pair<Int, Int>> = emptyList(),
        whitePixels: List<Pair<Int, Int>> = emptyList()
    ): Array<BooleanArray> {
        val edited = copySprite(sprite)
        for ((row, col) in whitePixels) {
            if (row in edited.indices && col in edited[row].indices) {
                edited[row][col] = false
            }
        }
        for ((row, col) in blackPixels) {
            if (row in edited.indices && col in edited[row].indices) {
                edited[row][col] = true
            }
        }
        return edited
    }

    private fun withHalfClosedEyes(sprite: Array<BooleanArray>): Array<BooleanArray> {
        return withPixelEdits(
            sprite,
            blackPixels = listOf(4 to 4, 4 to 5, 4 to 10, 4 to 11),
            whitePixels = listOf(3 to 4, 3 to 5, 3 to 10, 3 to 11)
        )
    }

    private fun withClosedEyes(sprite: Array<BooleanArray>): Array<BooleanArray> {
        return withPixelEdits(
            sprite,
            blackPixels = listOf(4 to 3, 4 to 4, 4 to 5, 4 to 10, 4 to 11, 4 to 12),
            whitePixels = listOf(3 to 3, 3 to 4, 3 to 5, 3 to 10, 3 to 11, 3 to 12)
        )
    }

    private fun withOpenMouth(sprite: Array<BooleanArray>): Array<BooleanArray> {
        return withPixelEdits(
            sprite,
            blackPixels = listOf(8 to 6, 8 to 7, 8 to 8, 8 to 9, 9 to 7, 9 to 8),
            whitePixels = listOf(7 to 6, 7 to 7, 7 to 8, 7 to 9)
        )
    }

    private fun withSmile(sprite: Array<BooleanArray>): Array<BooleanArray> {
        return withPixelEdits(
            sprite,
            blackPixels = listOf(8 to 6, 9 to 7, 9 to 8, 8 to 9),
            whitePixels = listOf(8 to 7, 8 to 8)
        )
    }

    private fun withWalkingFeet(sprite: Array<BooleanArray>, leftLead: Boolean): Array<BooleanArray> {
        val leadPixels = if (leftLead) {
            listOf(14 to 4, 15 to 4, 14 to 5, 15 to 5, 13 to 10, 14 to 10)
        } else {
            listOf(13 to 4, 14 to 4, 14 to 10, 15 to 10, 14 to 11, 15 to 11)
        }
        return withPixelEdits(sprite, blackPixels = leadPixels)
    }

    // --- Title logo (the ADULT pet sprite is used as the title logo) ---
    // We reuse the ADULT sprite for the title screen logo

    /** Get the pet sprite for a given stage */
    fun getPetSprite(stage: PetStage): Array<BooleanArray> {
        return when (stage) {
            PetStage.EGG -> EGG
            PetStage.BABY -> BABY
            PetStage.CHILD -> CHILD
            PetStage.TEEN -> TEEN
            PetStage.ADULT -> ADULT
            PetStage.ELDER -> ELDER
        }
    }

    fun getAnimationFrames(stage: PetStage, action: PetAnimationAction): List<AnimatedPetFrame> {
        val base = getPetSprite(stage)
        return when (action) {
            PetAnimationAction.IDLE -> listOf(
                AnimatedPetFrame(base),
                AnimatedPetFrame(shiftSprite(base, dy = -1)),
                AnimatedPetFrame(base)
            )
            PetAnimationAction.EAT -> listOf(
                AnimatedPetFrame(withSmile(base), listOf(OverlayFrame(EATING_OVERLAY, 13, 7))),
                AnimatedPetFrame(withOpenMouth(base), listOf(OverlayFrame(EATING_OVERLAY, 13, 7))),
                AnimatedPetFrame(withSmile(base))
            )
            PetAnimationAction.PLAY -> listOf(
                AnimatedPetFrame(shiftSprite(base, dx = -1, dy = -1), listOf(OverlayFrame(SPARKLES, -2, 0))),
                AnimatedPetFrame(shiftSprite(base, dy = -2), listOf(OverlayFrame(ICON_PLAY, 13, 5))),
                AnimatedPetFrame(shiftSprite(base, dx = 1, dy = -1), listOf(OverlayFrame(SPARKLES, 14, 0)))
            )
            PetAnimationAction.SLEEP -> listOf(
                AnimatedPetFrame(withClosedEyes(base), listOf(OverlayFrame(SLEEP_ZZZ, 14, -3))),
                AnimatedPetFrame(shiftSprite(withClosedEyes(base), dy = 1), listOf(OverlayFrame(SLEEP_ZZZ, 15, -2))),
                AnimatedPetFrame(withClosedEyes(base), listOf(OverlayFrame(SLEEP_ZZZ, 14, -3)))
            )
            PetAnimationAction.BATH -> listOf(
                AnimatedPetFrame(base, listOf(OverlayFrame(BUBBLE_BURST_A, 0, 0))),
                AnimatedPetFrame(base, listOf(OverlayFrame(BUBBLE_BURST_B, 0, 0))),
                AnimatedPetFrame(base, listOf(OverlayFrame(BUBBLE_BURST_C, 0, 0)))
            )
            PetAnimationAction.REST -> listOf(
                AnimatedPetFrame(withHalfClosedEyes(base)),
                AnimatedPetFrame(withClosedEyes(base)),
                AnimatedPetFrame(withHalfClosedEyes(base))
            )
            PetAnimationAction.HAPPY -> listOf(
                AnimatedPetFrame(shiftSprite(base, dy = -1), listOf(OverlayFrame(HAPPY_FACE, 14, 0))),
                AnimatedPetFrame(shiftSprite(base, dy = -2), listOf(OverlayFrame(HAPPY_FACE, 14, 0), OverlayFrame(SPARKLES, -2, 1))),
                AnimatedPetFrame(shiftSprite(base, dy = -1), listOf(OverlayFrame(HAPPY_FACE, 14, 0), OverlayFrame(SPARKLES, 14, 1)))
            )
            PetAnimationAction.SICK -> listOf(
                AnimatedPetFrame(shiftSprite(base, dx = -1), listOf(OverlayFrame(SICK_FACE, 14, 0))),
                AnimatedPetFrame(shiftSprite(base, dx = 1), listOf(OverlayFrame(SICK_FACE, 14, 0), OverlayFrame(SWEAT_DROP, 12, 5))),
                AnimatedPetFrame(shiftSprite(base, dx = -1), listOf(OverlayFrame(SICK_FACE, 14, 0)))
            )
            PetAnimationAction.WALK -> listOf(
                AnimatedPetFrame(shiftSprite(withWalkingFeet(base, leftLead = true), dx = -1)),
                AnimatedPetFrame(shiftSprite(withWalkingFeet(base, leftLead = false), dx = 1)),
                AnimatedPetFrame(withWalkingFeet(base, leftLead = true))
            )
            PetAnimationAction.EVOLVE -> listOf(
                AnimatedPetFrame(base, listOf(OverlayFrame(EVOLVE_AURA, 0, 0))),
                AnimatedPetFrame(shiftSprite(base, dy = -1), listOf(OverlayFrame(EVOLVE_FLASH, 0, 0))),
                AnimatedPetFrame(base, listOf(OverlayFrame(EVOLVE_AURA, 0, 0)))
            )
            PetAnimationAction.MEDICINE -> listOf(
                AnimatedPetFrame(base, listOf(OverlayFrame(MEDICINE, 14, 6))),
                AnimatedPetFrame(withSmile(base), listOf(OverlayFrame(MEDICINE, 14, 6))),
                AnimatedPetFrame(withSmile(base))
            )
        }
    }
}
