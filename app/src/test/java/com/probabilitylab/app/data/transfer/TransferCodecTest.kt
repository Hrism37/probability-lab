package com.probabilitylab.app.data.transfer

import com.probabilitylab.app.data.local.ExperimentRecordEntity
import com.probabilitylab.app.domain.model.ExperimentType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferCodecTest {

    private fun record() = ExperimentRecordEntity(
        type = ExperimentType.WHEEL.storageKey,
        createdAt = System.currentTimeMillis() - 10_000,
        title = "随机转盘实验",
        outcome = "蓝色",
        rounds = 12,
        theoreticalProbability = 1.0 / 6.0,
        observedFrequency = 0.25,
        luckValue = 25,
        netUnits = null,
        detailsJson = "{\"segments\":6}"
    )

    @Test
    fun jsonRoundTripPreservesFields() {
        val original = record()
        val decoded = TransferCodec.fromJson(TransferCodec.toJson(listOf(original)))
        assertEquals(1, decoded.size)
        val copy = decoded.first()
        assertEquals(original.type, copy.type)
        assertEquals(original.createdAt, copy.createdAt)
        assertEquals(original.title, copy.title)
        assertEquals(original.outcome, copy.outcome)
        assertEquals(original.rounds, copy.rounds)
        assertEquals(original.theoreticalProbability!!, copy.theoreticalProbability!!, 1e-12)
        assertEquals(original.luckValue, copy.luckValue)
        assertEquals(original.detailsJson, copy.detailsJson)
    }

    @Test
    fun csvRoundTripPreservesFields() {
        val original = record()
        val decoded = TransferCodec.fromCsv(TransferCodec.toCsv(listOf(original)))
        assertEquals(1, decoded.size)
        assertEquals(original.title, decoded.first().title)
        assertEquals(original.rounds, decoded.first().rounds)
        assertEquals(original.luckValue, decoded.first().luckValue)
    }

    @Test(expected = TransferCodec.TransferException::class)
    fun foreignJsonIsRejected() {
        TransferCodec.fromJson("{\"app\":\"Other App\",\"records\":[]}")
    }

    @Test(expected = TransferCodec.TransferException::class)
    fun malformedJsonIsRejected() {
        TransferCodec.fromJson("not json")
    }

    @Test(expected = TransferCodec.TransferException::class)
    fun csvWithoutHeaderIsRejected() {
        TransferCodec.fromCsv("a,b,c\\n1,2,3")
    }

    @Test
    fun validationRejectsOutOfRangeValues() {
        assertNull(TransferCodec.validate(record()))
        assertNotNull(TransferCodec.validate(record().copy(type = "unknown")))
        assertNotNull(TransferCodec.validate(record().copy(luckValue = 200)))
        assertNotNull(TransferCodec.validate(record().copy(theoreticalProbability = 1.5)))
        assertNotNull(TransferCodec.validate(record().copy(rounds = -1)))
        assertTrue(TransferCodec.validate(record().copy(title = "")) != null)
    }
}
