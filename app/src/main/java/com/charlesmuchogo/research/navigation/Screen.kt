package com.charlesmuchogo.research.navigation

import kotlinx.serialization.Serializable


@Serializable
object AuthController

@Serializable
object OnBoardingScreen

@Serializable
object LoginPage

@Serializable
object ForgotPasswordPage

@Serializable
object RegistrationPage

@Serializable
object MoreDetailsPage

@Serializable
data class SetPasswordPage(
    val token: String
)

@Serializable
object HomePage

@Serializable
object TestPage

@Serializable
data class TestResultsPage(
    val id: Long
)

@Serializable
object ProfilePage

@Serializable
object EditProfilePage

@Serializable
object HistoryPage

@Serializable
object SubscribePage

@Serializable
object ClinicsPage

@Serializable
object SearchClinicsPage

@Serializable
object PendingTestPage

@Serializable
object TestInfoPage

@Serializable
data class ChatPage(val prompt: String? = null)

@Serializable
data class FactOfTheDayPage(val id: String)

@Serializable
data class PhotoPage(val image: String, val title: String = "Image")

@Serializable
data class ArticleDetailsPage(val id: String)

@Serializable
data object LanguagePage

@Serializable
data object DoctorsPage

@Serializable
data object CommunityPage

@Serializable
data object InstructionsPage

@Serializable
data object BlockedUsersPage

@Serializable
data class ConversationPage(val id: Long)

@Serializable
data object NotificationsPage
