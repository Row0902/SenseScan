package io.github.row0902.ariadna.designsystem.organisms

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.row0902.ariadna.designsystem.atoms.AriadnaActionItem
import io.github.row0902.ariadna.designsystem.atoms.AriadnaSecondaryButton
import io.github.row0902.ariadna.designsystem.molecules.AriadnaAlertDialog
import io.github.row0902.ariadna.designsystem.molecules.AriadnaRecoveryState
import io.github.row0902.ariadna.designsystem.molecules.AriadnaSelectionList
import io.github.row0902.ariadna.designsystem.molecules.AriadnaSelectionOption
import io.github.row0902.ariadna.designsystem.molecules.AriadnaTopBar
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AriadnaOrganismsSemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `top bar exposes heading and triggers back callback`() {
        var backed = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaTopBar(
                    title = "Labels",
                    onNavigateBack = { backed = true },
                    backContentDescription = "Go back",
                )
            }
        }
        composeRule.onNodeWithText("Labels")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        composeRule.onNodeWithContentDescription("Go back").performClick()
        assertTrue(backed)
    }

    @Test
    fun `alert dialog requires heading title and triggers actions`() {
        var confirmed = false
        var dismissed = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaAlertDialog(
                    title = "Suspicious link",
                    message = "Check the domain before opening.",
                    confirmLabel = "Open anyway",
                    dismissLabel = "Cancel",
                    isWarning = true,
                    onConfirm = { confirmed = true },
                    onDismissRequest = { dismissed = true },
                )
            }
        }
        composeRule.onNodeWithText("Suspicious link")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        composeRule.onNodeWithText("Open anyway").performClick()
        composeRule.onNodeWithText("Cancel").performClick()
        assertTrue(confirmed)
        assertTrue(dismissed)
    }

    @Test
    fun `selection list invokes callback for selected option`() {
        var chosen: AriadnaSelectionOption? = null
        val options = listOf(
            AriadnaSelectionOption(id = "en", label = "English", selected = true),
            AriadnaSelectionOption(id = "es", label = "Español", selected = false),
        )
        composeRule.setContent {
            AriadnaTheme {
                AriadnaSelectionList(options = options, onSelect = { chosen = it })
            }
        }
        composeRule.onNodeWithText("Español").performClick()
        assertEquals("es", chosen?.id)
    }

    @Test
    fun `recovery state renders heading and invokes primary action`() {
        var retried = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaRecoveryState(
                    title = "Camera denied",
                    message = "Enable camera permission in settings.",
                    primaryActionLabel = "Open Settings",
                    onPrimaryAction = { retried = true },
                )
            }
        }
        composeRule.onNodeWithText("Camera denied")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        composeRule.onNodeWithText("Open Settings").performClick()
        assertTrue(retried)
    }

    @Test
    fun `camera overlay registers custom actions and shows status banner`() {
        var toggled = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaCameraOverlayTemplate(
                    statusText = "Point toward code",
                    viewfinder = { Text(text = "Preview") },
                    controls = { AriadnaSecondaryButton(text = "Torch", onClick = { toggled = true }) },
                    customActions = listOf(AriadnaActionItem(label = "Toggle torch") { toggled = true }),
                    modifier = Modifier.testTag("camera_overlay"),
                )
            }
        }
        composeRule.onNodeWithText("Point toward code").assertExists()
        val actions = composeRule.onNodeWithTag("camera_overlay")
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
        assertEquals(listOf("Toggle torch"), actions.map { it.label })
        actions.single().action()
        assertTrue(toggled)
    }

    @Test
    fun `result template renders warning, collapsible details, and custom actions`() {
        var copied = false
        var opened = false
        composeRule.setContent {
            AriadnaTheme {
                AriadnaResultTemplate(
                    primaryAnnouncement = "Link found",
                    primaryActionLabel = "Open link",
                    onPrimaryAction = { opened = true },
                    warningMessage = "Unknown sender",
                    detailsTitle = "Details",
                    detailsExpanded = true,
                    onToggleDetails = {},
                    expandedStateDescription = "Expanded",
                    collapsedStateDescription = "Collapsed",
                    detailsContent = { Text(text = "example.com") },
                    customActions = listOf(AriadnaActionItem(label = "Copy") { copied = true }),
                    modifier = Modifier.testTag("result_template"),
                )
            }
        }
        composeRule.onNodeWithText("Link found").assertExists()
        composeRule.onNodeWithText("Unknown sender").assertExists()
        composeRule.onNodeWithText("example.com").assertExists()
        composeRule.onNodeWithText("Open link").performClick()
        val actions = composeRule.onNodeWithTag("result_template")
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
        assertEquals(listOf("Copy"), actions.map { it.label })
        actions.single().action()
        assertTrue(opened)
        assertTrue(copied)
    }
}
