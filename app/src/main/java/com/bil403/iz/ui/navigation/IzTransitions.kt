package com.bil403.iz.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute

// Ekran geçişleri bir anlam taşır: sekmeler yan yana durduğu için yalnızca solar,
// derine inilen ekran sağdan gelir ve geri dönünce sağa gider, form alttan açılır.

private typealias Scope = AnimatedContentTransitionScope<NavBackStackEntry>

private const val DURATION = 280
private const val FADE_OUT = 90

private fun NavBackStackEntry.isTab(): Boolean =
    TopLevelDestination.entries.any { destination.hasRoute(it.routeClass) }

private fun Scope.isTabSwitch(): Boolean = initialState.isTab() && targetState.isTab()

fun Scope.izEnter(): EnterTransition =
    if (isTabSwitch()) fadeIn(tween(DURATION - FADE_OUT, delayMillis = FADE_OUT))
    else slideIntoContainer(SlideDirection.Start, tween(DURATION)) { it / 5 } + fadeIn(tween(DURATION))

fun Scope.izExit(): ExitTransition =
    if (isTabSwitch()) fadeOut(tween(FADE_OUT))
    else slideOutOfContainer(SlideDirection.Start, tween(DURATION)) { it / 8 } + fadeOut(tween(FADE_OUT))

fun Scope.izPopEnter(): EnterTransition =
    if (isTabSwitch()) izEnter()
    else slideIntoContainer(SlideDirection.End, tween(DURATION)) { it / 8 } + fadeIn(tween(DURATION))

fun Scope.izPopExit(): ExitTransition =
    if (isTabSwitch()) izExit()
    else slideOutOfContainer(SlideDirection.End, tween(DURATION)) { it / 5 } + fadeOut(tween(FADE_OUT))

fun Scope.sheetEnter(): EnterTransition =
    slideIntoContainer(SlideDirection.Up, tween(DURATION)) { it / 4 } + fadeIn(tween(DURATION))

fun Scope.sheetExit(): ExitTransition =
    slideOutOfContainer(SlideDirection.Down, tween(DURATION)) { it / 4 } + fadeOut(tween(DURATION))
