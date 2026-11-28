package com.probabilitylab.app.core.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Original line icons drawn for Probability Lab. They share a 24dp grid, 1.8dp strokes and
 * rounded joins so the whole product keeps one visual voice.
 */
object LabIcons {

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private fun ImageVector.Builder.stroke(
        width: Float = 1.8f,
        block: PathBuilder.() -> Unit
    ) = path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block
    )

    private fun ImageVector.Builder.fill(block: PathBuilder.() -> Unit) =
        path(fill = SolidColor(Color.Black), pathBuilder = block)

    /** Erlenmeyer flask: the laboratory mark. */
    val Flask: ImageVector by lazy {
        icon("Flask") {
            stroke { 
                moveTo(9f, 3f); lineTo(15f, 3f)
                moveTo(10f, 3f); lineTo(10f, 9.2f)
                lineTo(4.9f, 18.2f)
                curveTo(4.2f, 19.4f, 5.2f, 21f, 6.6f, 21f)
                lineTo(17.4f, 21f)
                curveTo(18.8f, 21f, 19.8f, 19.4f, 19.1f, 18.2f)
                lineTo(14f, 9.2f); lineTo(14f, 3f)
            }
            stroke(1.6f) { moveTo(7.4f, 14.5f); lineTo(16.6f, 14.5f) }
        }
    }

    /** Roulette / probability wheel. */
    val Wheel: ImageVector by lazy {
        icon("Wheel") {
            stroke {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 20.99f, 11.9f)
            }
            stroke(1.5f) {
                moveTo(12f, 3f); lineTo(12f, 6.2f)
                moveTo(12f, 17.8f); lineTo(12f, 21f)
                moveTo(3f, 12f); lineTo(6.2f, 12f)
                moveTo(17.8f, 12f); lineTo(21f, 12f)
            }
            stroke(1.7f) { moveTo(12f, 12f); lineTo(16.6f, 7.4f) }
            fill {
                moveTo(12f, 10.3f)
                arcTo(1.7f, 1.7f, 0f, true, true, 11.99f, 10.29f)
            }
        }
    }

    /** Two dice. */
    val Dice: ImageVector by lazy {
        icon("Dice") {
            stroke(1.7f) {
                moveTo(8.5f, 3.5f); lineTo(18.5f, 3.5f)
                lineTo(20.5f, 5.5f); lineTo(20.5f, 15.5f)
                lineTo(18.5f, 17.5f); lineTo(8.5f, 17.5f)
                lineTo(6.5f, 15.5f); lineTo(6.5f, 5.5f); close()
            }
            stroke(1.7f) {
                moveTo(3.5f, 8.5f); lineTo(3.5f, 18.5f)
                lineTo(5.5f, 20.5f); lineTo(15.5f, 20.5f)
                lineTo(17.5f, 18.5f); lineTo(17.5f, 8.5f)
                lineTo(15.5f, 6.5f); lineTo(5.5f, 6.5f); close()
            }
            fill { moveTo(9f, 10f); arcTo(1.15f, 1.15f, 0f, true, true, 8.99f, 9.99f) }
            fill { moveTo(14f, 15f); arcTo(1.15f, 1.15f, 0f, true, true, 13.99f, 14.99f) }
        }
    }

    /** Playing cards. */
    val Cards: ImageVector by lazy {
        icon("Cards") {
            stroke(1.7f) {
                moveTo(8f, 3.5f); lineTo(18.5f, 3.5f)
                lineTo(20.5f, 5.5f); lineTo(20.5f, 16f)
                lineTo(18.5f, 18f); lineTo(8f, 18f)
            }
            stroke(1.7f) {
                moveTo(4f, 7f); lineTo(4f, 20f); lineTo(5.5f, 21.5f)
                lineTo(15f, 21.5f); lineTo(16.5f, 20f); lineTo(16.5f, 7f); close()
            }
            fill {
                moveTo(10.2f, 11.2f)
                curveTo(10.2f, 9.9f, 12f, 9.3f, 12f, 10.7f)
                curveTo(12f, 9.3f, 13.8f, 9.9f, 13.8f, 11.2f)
                curveTo(13.8f, 12.7f, 12f, 14.4f, 12f, 14.4f)
                curveTo(12f, 14.4f, 10.2f, 12.7f, 10.2f, 11.2f)
                close()
            }
        }
    }

    /** Hash / random numbers. */
    val Hash: ImageVector by lazy {
        icon("Hash") {
            stroke(1.8f) {
                moveTo(5f, 9.5f); lineTo(20f, 9.5f)
                moveTo(4f, 15f); lineTo(19f, 15f)
                moveTo(10f, 3.5f); lineTo(8.5f, 20.5f)
                moveTo(16.5f, 3.5f); lineTo(15f, 20.5f)
            }
        }
    }

    /** Analytics bars. */
    val Chart: ImageVector by lazy {
        icon("Chart") {
            stroke(1.8f) {
                moveTo(4f, 20f); lineTo(20f, 20f)
                moveTo(7f, 20f); lineTo(7f, 12.5f)
                moveTo(12f, 20f); lineTo(12f, 7.5f)
                moveTo(17f, 20f); lineTo(17f, 15f)
            }
        }
    }

    /** Casino chip, used for the house-edge experiments. */
    val Chip: ImageVector by lazy {
        icon("Chip") {
            stroke(1.7f) { moveTo(21f, 12f); arcTo(9f, 9f, 0f, true, true, 20.99f, 11.9f) }
            stroke(1.5f) { moveTo(12f, 6.5f); arcTo(5.5f, 5.5f, 0f, true, true, 11.99f, 6.49f) }
            stroke(1.5f) {
                moveTo(12f, 3f); lineTo(12f, 6f)
                moveTo(12f, 18f); lineTo(12f, 21f)
                moveTo(3f, 12f); lineTo(6f, 12f)
                moveTo(18f, 12f); lineTo(21f, 12f)
            }
        }
    }

    val Target: ImageVector by lazy {
        icon("Target") {
            stroke(1.7f) { moveTo(21f, 12f); arcTo(9f, 9f, 0f, true, true, 20.99f, 11.9f) }
            stroke(1.7f) { moveTo(16.5f, 12f); arcTo(4.5f, 4.5f, 0f, true, true, 16.49f, 11.99f) }
            fill { moveTo(13.8f, 12f); arcTo(1.8f, 1.8f, 0f, true, true, 13.79f, 11.99f) }
        }
    }

    val Sparkle: ImageVector by lazy {
        icon("Sparkle") {
            stroke(1.6f) {
                moveTo(12f, 3f); lineTo(13.6f, 9.2f); lineTo(20f, 11f)
                lineTo(13.6f, 12.8f); lineTo(12f, 19f); lineTo(10.4f, 12.8f)
                lineTo(4f, 11f); lineTo(10.4f, 9.2f); close()
            }
        }
    }

    val Sun: ImageVector by lazy {
        icon("Sun") {
            stroke(1.7f) { moveTo(16.5f, 12f); arcTo(4.5f, 4.5f, 0f, true, true, 16.49f, 11.99f) }
            stroke(1.7f) {
                moveTo(12f, 2.5f); lineTo(12f, 5f)
                moveTo(12f, 19f); lineTo(12f, 21.5f)
                moveTo(2.5f, 12f); lineTo(5f, 12f)
                moveTo(19f, 12f); lineTo(21.5f, 12f)
                moveTo(5.3f, 5.3f); lineTo(7.1f, 7.1f)
                moveTo(16.9f, 16.9f); lineTo(18.7f, 18.7f)
                moveTo(5.3f, 18.7f); lineTo(7.1f, 16.9f)
                moveTo(16.9f, 7.1f); lineTo(18.7f, 5.3f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        icon("Moon") {
            stroke(1.7f) {
                moveTo(20f, 14.2f)
                curveTo(18.9f, 14.8f, 17.6f, 15.1f, 16.3f, 15.1f)
                curveTo(11.7f, 15.1f, 8f, 11.4f, 8f, 6.8f)
                curveTo(8f, 5.6f, 8.2f, 4.4f, 8.7f, 3.4f)
                curveTo(5f, 4.3f, 2.5f, 7.7f, 2.5f, 11.5f)
                curveTo(2.5f, 16.1f, 6.2f, 19.8f, 10.8f, 19.8f)
                curveTo(14.4f, 19.8f, 17.6f, 17.5f, 18.8f, 14.2f)
                close()
            }
        }
    }

    val Download: ImageVector by lazy {
        icon("Download") {
            stroke(1.8f) {
                moveTo(12f, 3.5f); lineTo(12f, 15f)
                moveTo(7.5f, 10.5f); lineTo(12f, 15f); lineTo(16.5f, 10.5f)
                moveTo(4f, 17.5f); lineTo(4f, 20.5f); lineTo(20f, 20.5f); lineTo(20f, 17.5f)
            }
        }
    }

    val Upload: ImageVector by lazy {
        icon("Upload") {
            stroke(1.8f) {
                moveTo(12f, 20.5f); lineTo(12f, 9f)
                moveTo(7.5f, 13.5f); lineTo(12f, 9f); lineTo(16.5f, 13.5f)
                moveTo(4f, 6.5f); lineTo(4f, 3.5f); lineTo(20f, 3.5f); lineTo(20f, 6.5f)
            }
        }
    }

    val Database: ImageVector by lazy {
        icon("Database") {
            stroke(1.6f) {
                moveTo(4f, 6f)
                curveTo(4f, 4.1f, 7.6f, 2.5f, 12f, 2.5f)
                curveTo(16.4f, 2.5f, 20f, 4.1f, 20f, 6f)
                curveTo(20f, 7.9f, 16.4f, 9.5f, 12f, 9.5f)
                curveTo(7.6f, 9.5f, 4f, 7.9f, 4f, 6f)
                close()
                moveTo(4f, 6f); lineTo(4f, 18f)
                curveTo(4f, 19.9f, 7.6f, 21.5f, 12f, 21.5f)
                curveTo(16.4f, 21.5f, 20f, 19.9f, 20f, 18f)
                lineTo(20f, 6f)
                moveTo(4f, 12f)
                curveTo(4f, 13.9f, 7.6f, 15.5f, 12f, 15.5f)
                curveTo(16.4f, 15.5f, 20f, 13.9f, 20f, 12f)
            }
        }
    }

    val Book: ImageVector by lazy {
        icon("Book") {
            stroke(1.7f) {
                moveTo(12f, 6f)
                curveTo(10.2f, 4.3f, 7.6f, 3.5f, 4f, 3.5f)
                lineTo(4f, 18.5f)
                curveTo(7.6f, 18.5f, 10.2f, 19.3f, 12f, 21f)
                curveTo(13.8f, 19.3f, 16.4f, 18.5f, 20f, 18.5f)
                lineTo(20f, 3.5f)
                curveTo(16.4f, 3.5f, 13.8f, 4.3f, 12f, 6f)
                close()
                moveTo(12f, 6f); lineTo(12f, 21f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        icon("Shield") {
            stroke(1.7f) {
                moveTo(12f, 2.5f); lineTo(20f, 5.5f); lineTo(20f, 11.5f)
                curveTo(20f, 16.6f, 16.7f, 20.2f, 12f, 21.5f)
                curveTo(7.3f, 20.2f, 4f, 16.6f, 4f, 11.5f)
                lineTo(4f, 5.5f); close()
                moveTo(8.6f, 11.8f); lineTo(11.2f, 14.3f); lineTo(15.8f, 9.4f)
            }
        }
    }

    val Sliders: ImageVector by lazy {
        icon("Sliders") {
            stroke(1.7f) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
            }
            fill { moveTo(9f, 7f); arcTo(2f, 2f, 0f, true, true, 8.99f, 6.99f) }
            fill { moveTo(15f, 12f); arcTo(2f, 2f, 0f, true, true, 14.99f, 11.99f) }
            fill { moveTo(8f, 17f); arcTo(2f, 2f, 0f, true, true, 7.99f, 16.99f) }
        }
    }

    val Clock: ImageVector by lazy {
        icon("Clock") {
            stroke(1.7f) { moveTo(21f, 12f); arcTo(9f, 9f, 0f, true, true, 20.99f, 11.9f) }
            stroke(1.7f) {
                moveTo(12f, 6.8f); lineTo(12f, 12f); lineTo(15.6f, 14.2f)
            }
        }
    }

    val ArrowUpRight: ImageVector by lazy {
        icon("ArrowUpRight") {
            stroke(1.8f) {
                moveTo(7f, 17f); lineTo(17f, 7f)
                moveTo(9f, 7f); lineTo(17f, 7f); lineTo(17f, 15f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        icon("Palette") {
            stroke(1.6f) {
                moveTo(12f, 21f)
                curveTo(6.5f, 21f, 3f, 17.1f, 3f, 12.2f)
                curveTo(3f, 7f, 7f, 3f, 12.2f, 3f)
                curveTo(17.5f, 3f, 21f, 6.6f, 21f, 10.8f)
                curveTo(21f, 13.3f, 19.3f, 15f, 17f, 15f)
                lineTo(14.6f, 15f)
                curveTo(13.2f, 15f, 12.2f, 16f, 12.2f, 17.3f)
                lineTo(12.2f, 18.6f)
                curveTo(12.2f, 20f, 13.3f, 21f, 12f, 21f)
                close()
            }
            fill { moveTo(8f, 10f); arcTo(1.2f, 1.2f, 0f, true, true, 7.99f, 9.99f) }
            fill { moveTo(12f, 8f); arcTo(1.2f, 1.2f, 0f, true, true, 11.99f, 7.99f) }
            fill { moveTo(16f, 10f); arcTo(1.2f, 1.2f, 0f, true, true, 15.99f, 9.99f) }
        }
    }

    val Table: ImageVector by lazy {
        icon("Table") {
            stroke(1.7f) {
                moveTo(3.5f, 7.5f); lineTo(20.5f, 7.5f)
                moveTo(6f, 7.5f); lineTo(6f, 20f)
                moveTo(18f, 7.5f); lineTo(18f, 20f)
                moveTo(3.5f, 12.5f); lineTo(20.5f, 12.5f)
            }
        }
    }
}
