package dev.iamqwert.fonts

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavKey

@Serializable
data class FontDetailRoute(val family: String) : NavKey

@Serializable
data object BagRoute : NavKey

@Serializable
data object FontCompareRoute : NavKey

@Serializable
data object LibraryRoute : NavKey

@Serializable
data object NotoRoute : NavKey

@Serializable
data object LicensesRoute : NavKey
