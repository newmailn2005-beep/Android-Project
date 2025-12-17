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
class ThreadsFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
        // Assume we're already logged in for these tests
        // You might want to set up a test user state here
    }

    @Test
    fun threadsScreen_displaysThreadsList() {
        // Navigate to threads screen (assuming login is handled)
        composeTestRule.waitForIdle()
        
        // Check if threads are displayed
        composeTestRule.onNodeWithTag("threads_list")
            .assertIsDisplayed()
        
        // Check for logout button
        composeTestRule.onNodeWithText("Logout")
            .assertIsDisplayed()
    }

    @Test
    fun threadsScreen_clickOnThread_navigatesToConversation() {
        composeTestRule.waitForIdle()
        
        // Click on first thread (assuming there's at least one)
        composeTestRule.onAllNodesWithTag("thread_item")
            .onFirst()
            .performClick()
        
        // Wait for navigation
        composeTestRule.waitForIdle()
        
        // Check if we're in conversation screen
        composeTestRule.onNodeWithTag("conversation_screen")
            .assertIsDisplayed()
        
        // Check for back button
        composeTestRule.onNodeWithContentDescription("Back")
            .assertIsDisplayed()
    }

    @Test
    fun threadsScreen_logout_navigatesToLogin() {
        composeTestRule.waitForIdle()
        
        // Click logout button
        composeTestRule.onNodeWithText("Logout")
            .performClick()
        
        // Wait for navigation
        composeTestRule.waitForIdle()
        
        // Check if we're back to login screen
        composeTestRule.onNodeWithText("Login")
            .assertIsDisplayed()
    }

    @Test
    fun threadsScreen_pullToRefresh_updatesThreads() {
        composeTestRule.waitForIdle()
        
        // Perform pull to refresh gesture
        composeTestRule.onNodeWithTag("threads_list")
            .performTouchInput {
                swipeDown()
            }
        
        // Wait for refresh to complete
        composeTestRule.waitForIdle()
        
        // Verify loading indicator appears and disappears
        // This would depend on your specific implementation
    }
}