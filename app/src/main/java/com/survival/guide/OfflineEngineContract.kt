package com.survival.guide

/**
 * Contract for the future on-device model.
 *
 * This project intentionally ships without a model runtime or model weights.
 * Implementations must perform inference locally and must not make network calls.
 */
interface OfflineEngine {
    val isReady: Boolean

    /**
     * Runs a prompt using the local model.
     * Implementations must execute inference off the Android main thread.
     * The callback must be posted back to the main thread.
     */
    fun generate(prompt: String, callback: (Result<String>) -> Unit)

    /** Requests cooperative cancellation of the current inference, if supported. */
    fun cancel()

    /** Releases model, tokenizer, and native runtime resources. */
    fun close()
}

/**
 * Conservative resource limits for a future inference implementation.
 * These are policy hints, not active model controls until an engine implements them.
 */
data class OfflineEngineConfig(
    val maxThreads: Int = 2,
    val maxContextTokens: Int = 1024,
    val maxOutputTokens: Int = 256,
    val pauseWhenThermalModerate: Boolean = true,
    val pauseWhenLowMemory: Boolean = true
) {
    init {
        require(maxThreads in 1..2) { "Keep the default engine thread budget between 1 and 2." }
        require(maxContextTokens in 256..2048)
        require(maxOutputTokens in 32..512)
    }
}
