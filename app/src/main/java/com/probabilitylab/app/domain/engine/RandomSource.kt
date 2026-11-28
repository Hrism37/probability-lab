package com.probabilitylab.app.domain.engine

import kotlin.random.Random

/**
 * Small abstraction over randomness. Every algorithm in the app receives a [RandomSource]
 * so unit tests can inject a fixed seed and verify exact sequences.
 */
interface RandomSource {
    fun nextDouble(): Double
    fun nextInt(bound: Int): Int
    fun nextLong(): Long
}

/** Default implementation backed by [kotlin.random.Random]. */
class KotlinRandomSource(seed: Long? = null) : RandomSource {
    private val random: Random = if (seed == null) Random.Default else Random(seed)

    override fun nextDouble(): Double = random.nextDouble()

    override fun nextInt(bound: Int): Int = random.nextInt(bound)

    override fun nextLong(): Long = random.nextLong()
}

/** Conventional ways to create a source, kept together to make intent obvious at call sites. */
object RandomSources {
    fun system(): RandomSource = KotlinRandomSource()

    fun seeded(seed: Long): RandomSource = KotlinRandomSource(seed)
}
