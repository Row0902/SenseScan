package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme
import io.github.row0902.ariadna.designsystem.tokens.AriadnaColorScheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AriadnaAtomsSemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `heading exposes heading semantics`() {
        composeRule.setContent {
            AriadnaTheme {
                AriadnaHeading(text = "Settings", level = AriadnaHeadingLevel.Toolbar)
            }
        }
        composeRule.onNodeWithText("Settings")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    @Test
    fun `primary button keeps mixed case, Role Button, and 64dp height`() {
        var clicked = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaPrimaryButton(text = "Scan code", onClick = { clicked = true })
            }
        }
        composeRule.onNodeWithText("Scan code")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsAtLeast(64.dp)
            .performClick()
        assertTrue(clicked)
    }

    @Test
    fun `link uses LinkAnnotation, keeps 48dp touch target, and triggers click`() {
        var opened = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaLink(
                    text = "Privacy policy",
                    onClick = { opened = true },
                    modifier = Modifier.testTag("link"),
                )
            }
        }
        composeRule.onNodeWithTag("link").assertHeightIsAtLeast(48.dp)
        val node = composeRule.onNodeWithText("Privacy policy")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
            .performClick()
            .fetchSemanticsNode()
        val annotated = node.config[SemanticsProperties.Text].single()
        assertTrue(annotated.getLinkAnnotations(0, annotated.length).isNotEmpty())
        assertTrue(opened)
    }

    @Test
    fun `switch row exposes switch role and 48dp touch target`() {
        var checked = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaSwitchRow(
                    label = "Torch",
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }
        composeRule.onNodeWithText("Torch")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertHeightIsAtLeast(48.dp)
            .assertIsOff()
            .performClick()
        assertTrue(checked)
    }

    @Test
    fun `radio row exposes radio role and 48dp touch target`() {
        var selected = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaRadioRow(
                    label = "Screen reader",
                    selected = true,
                    onSelect = { selected = true },
                )
            }
        }
        composeRule.onNodeWithText("Screen reader")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertHeightIsAtLeast(48.dp)
            .assertIsSelected()
            .performClick()
        assertTrue(selected)
    }

    @Test
    fun `status banner polite mode sets Polite live region`() {
        composeRule.setContent {
            AriadnaTheme {
                AriadnaStatusBanner(text = "Move closer", mode = AriadnaAnnouncementMode.Polite)
            }
        }
        composeRule.onNodeWithText("Move closer")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun `status banner assertive mode sets Assertive live region`() {
        composeRule.setContent {
            AriadnaTheme {
                AriadnaStatusBanner(text = "Warning", mode = AriadnaAnnouncementMode.Assertive, isWarning = true)
            }
        }
        composeRule.onNodeWithText("Warning")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Assertive))
    }

    @Test
    fun `status banner passive mode omits live region`() {
        composeRule.setContent {
            AriadnaTheme {
                AriadnaStatusBanner(text = "Idle", mode = AriadnaAnnouncementMode.Passive)
            }
        }
        composeRule.onNodeWithText("Idle")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
    }

    @Test
    fun `glass surface falls back to opaque card color when transparency is reduced`() {
        val light = AriadnaColorScheme.Light
        val dark = AriadnaColorScheme.Dark

        val translucent = resolveGlassBackgroundColor(light, reduceTransparency = false, highContrast = false)
        assertTrue(translucent.alpha < 1f)

        assertEquals(light.surfaceCard, resolveGlassBackgroundColor(light, reduceTransparency = true, highContrast = false))
        assertEquals(dark.surfaceCard, resolveGlassBackgroundColor(dark, reduceTransparency = false, highContrast = true))

        composeRule.setContent {
            AriadnaTheme {
                AriadnaGlassSurface(reduceTransparency = true) {
                    Text(text = "Flashlight")
                }
            }
        }
        composeRule.onNodeWithText("Flashlight").assertExists()
    }
}
