package com.example.ui.base

/**
 * Marker interface for MVI / Unidirectional Data Flow UI State.
 */
interface UiState

/**
 * Marker interface for UI Events (Intents) representing user actions.
 */
interface UiEvent

/**
 * Interface representing single-shot, brief side-effects (e.g. Navigation, Toast, SnackBar triggers).
 */
interface UiEffect
