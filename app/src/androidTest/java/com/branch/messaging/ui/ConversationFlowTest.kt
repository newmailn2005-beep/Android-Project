package com.branch.messaging.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.branch.messaging.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ConversationFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
        // Navigate to a conversation for testing
        // This would require setting up test data
    }

    @Test
    fun conversationScreen_displaysMessages() {
        composeTestRule.waitForIdle()
        
        // Check if conversation screen is displayed
        composeTestRule.onNodeWithTag("conversation_screen")
            .assertIsDisplayed()
        
        // Check if messages list is displayed
        composeTestRule.onNodeWithTag("messages_list")
            .assertIsDisplayed()
        
        // Check for message input field
        composeTestRule.onNodeWithTag("message_input")
            .assertIsDisplayed()
        
        // Check for send button
        composeTestRule.onNodeWithTag("send_button")
            .assertIsDisplayed()
    }

    @Test
    fun conversationScreen_sendMessage_addsMessageToList() {
        composeTestRule.waitForIdle()
        
        val testMessage = "Hello, this is a test message!"
        
        // Type message in input field
        composeTestRule.onNodeWithTag("message_input")
            .performTextInput(testMessage)
        
        // Click send button
        composeTestRule.onNodeWithTag("send_button")
            .performClick()
        
        // Wait for message to be sent
        composeTestRule.waitForIdle()
        
        // Check if message appears in the list
        composeTestRule.onNodeWithText(testMessage)
            .assertIsDisplayed()
        
        // Check if input field is cleared
        composeTestRule.onNodeWithTag("message_input")
            .assertTextEquals("")
    }

    @Test
    fun conversationScreen_backButton_navigatesToThreads() {
        composeTestRule.waitForIdle()
        
        // Click back button
        composeTestRule.onNodeWithContentDescription("Back")
            .performClick()
        
        // Wait for navigation
        composeTestRule.waitForIdle()
        
        // Check if we're back to threads screen
        composeTestRule.onNodeWithTag("threads_list")
            .assertIsDisplayed()
    }

    @Test
    fun conversationScreen_emptyMessage_disablesSendButton() {
        composeTestRule.waitForIdle()
        
        // Send button should be disabled when input is empty
        composeTestRule.onNodeWithTag("send_button")
            .assertIsNotEnabled()
        
        // Type some text
        composeTestRule.onNodeWithTag("message_input")
            .performTextInput("Test")
        
        // Send button should now be enabled
        composeTestRule.onNodeWithTag("send_button")
            .assertIsEnabled()
        
        // Clear the text
        composeTestRule.onNodeWithTag("message_input")
            .performTextClearance()
        
        // Send button should be disabled again
        composeTestRule.onNodeWithTag("send_button")
            .assertIsNotEnabled()
    }
}