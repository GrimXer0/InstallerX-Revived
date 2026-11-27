// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.navigation

import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import timber.log.Timber

class Navigator(val backStack: SnapshotStateList<Route>) {
    private val resultBus = mutableMapOf<String, MutableSharedFlow<Any>>()

    // Push a route onto the back stack.
    fun push(key: Route) {
        if (backStack.lastOrNull() == key) {
            Timber.tag("Navigator").i("Trying push current page to backStack again, ignore!")
            return
        }
        backStack.add(key)
    }

    // Replace the top route, or push if the stack is empty.
    fun replace(key: Route) {
        if (backStack.isNotEmpty()) {
            backStack[backStack.lastIndex] = key
        } else {
            backStack.add(key)
        }
    }

    // Replace the backstack with a new list of routes if the stack is not empty.
    fun replaceAll(keys: List<Route>) {
        if (keys.isEmpty()) {
            return
        }
        if (backStack.isNotEmpty()) {
            backStack.clear()
            backStack.addAll(keys)
        }
    }

    private var lastPopTime = 0L

    // Pop the top route if present.
    fun pop() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastPopTime < 100) {
            Timber.tag("Navigator").i("pop call more than 1 times in 100ms, ignore!")
            return
        }

        if (backStackSize() <= 1) return

        lastPopTime = System.currentTimeMillis()
        backStack.removeLastOrNull()
    }

    // Pop until predicate matches the top route.
    fun popUntil(predicate: (Route) -> Boolean) {
        while (backStack.isNotEmpty() && !predicate(backStack.last())) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    // Navigate expecting a result. Caller should subscribe via observeResult(requestKey).
    fun navigateForResult(route: Route, requestKey: String) {
        ensureChannel(requestKey)
        push(route)
    }

    // Set a result for the given request and then pop.
    fun <T : Any> setResult(requestKey: String, value: T) {
        ensureChannel(requestKey).tryEmit(value)
        pop()
    }

    // Observe results for a given request key as a SharedFlow.
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> observeResult(requestKey: String): SharedFlow<T> = ensureChannel(requestKey) as SharedFlow<T>

    // Clear the last emitted result for the request key.
    @OptIn(ExperimentalCoroutinesApi::class)
    fun clearResult(requestKey: String) {
        ensureChannel(requestKey).resetReplayCache()
    }

    // Get current Route on the back stack.
    fun current(): Route? = backStack.lastOrNull()

    // Get current size of back stack.
    fun backStackSize(): Int = backStack.size

    private fun ensureChannel(key: String): MutableSharedFlow<Any> = resultBus.getOrPut(key) {
        MutableSharedFlow(replay = 1, extraBufferCapacity = 0)
    }
}

val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("LocalNavigator not provided")
}
