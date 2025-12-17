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
class LoginFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun loginFlow_withValidCredentials_navigatesToThreads() {
        // Wait for login screen to appear
        composeTestRule.waitForIdle()
        
        // Check if login screen is displayed
        composeTestRule.onNodeWithText("Login").assertIsDisplayed()
        
        // Enter username
        composeTestRule.onNodeWithTag("username_field")
            .performTextInput("testuser")
        
        // Enter password
        composeTestRule.onNodeWithTag("password_field")
            .performTextInput("password123")
        
        // Click login button
        composeTestRule.onNodeWithText("Login")
            .performClick()
        
        // Wait for navigation and check if threads screen appears
        composeTestRule.waitForIdle()
        
        // Verify we're on the threads screen (look for logout button or threads content)
        composeTestRule.onNodeWithText("Logout").assertIsDisplayed()
    }

    @Test
    fun loginFlow_withEmptyFields_showsValidationErrors() {
        // Wait for login screen
        composeTestRule.waitForIdle()
        
        // Try to login with empty fields
        composeTestRule.onNodeWithText("Login")
            .performClick()
        
        // Check for validation messages (assuming they exist)
        composeTestRule.onNodeWithText("Username is required")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Password is required")
            .assertIsDisplayed()
    }

    @Test
    fun loginFlow_passwordVisibilityToggle_worksCorrectly() {
        composeTestRule.waitForIdle()
        
        // Enter password
        composeTestRule.onNodeWithTag("password_field")
            .performTextInput("secret123")
        
        // Initially password should be hidden
        composeTestRule.onNodeWithTag("password_field")
            .assertTextEquals("•••••••••")
        
        // Click visibility toggle
        composeTestRule.onNodeWithContentDescription("Show password")
            .performClick()
        
        // Password should now be visible
        composeTestRule.onNodeWithTag("password_field")
            .assertTextEquals("secret123")
        
        // Click visibility toggle again
        composeTestRule.onNodeWithContentDescription("Hide password")
            .performClick()
        
        // Password should be hidden again
        composeTestRule.onNodeWithTag("password_field")
            .assertTextEquals("•••••••••")
    }
}