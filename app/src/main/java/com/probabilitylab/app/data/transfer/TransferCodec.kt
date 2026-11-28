package com.probabilitylab.app.data.transfer

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.probabilitylab.app.data.local.ExperimentRecordEntity
import com.probabilitylab.app.domain.model.ExperimentType

/**
 * 实验数据的 CSV / JSON 编解码与严格校验。
 * 导入时任何非法记录都会给出明确的中文错误提示，绝不把坏数据写进数据库。
 */
object TransferCodec {
    const val APP_TAG = "Probability Lab"
    const val FORMAT_VERSION = 1
    private const val MAX_RECORDS = 50_000
    private const val MAX_TEXT_LENGTH = 200
    private const val MAX_DETAILS_LENGTH = 20_000
    private const val MAX_TIMESTAMP_FUTURE_MS = 24 * 60 * 60 * 1000L

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    class TransferException(message: String) : Exception(message)

    data class ImportSummary(val imported: Int, val skipped: Int)

    private data class RecordDto(
        val type: String? = null,
        val createdAt: Long? = null,
        val title: String? = null,
        val outcome: String? = null,
        val rounds: Int? = null,
        val theoreticalProbability: Double? = null,
        val observedFrequency: Double? = null,
        val luckValue: Int? = null,
        val netUnits: Double? = null,
        val detailsJson: String? = null
    )

    private data class Envelope(
        val app: String? = null,
        val formatVersion: Int? = null,
        val exportedAt: Long? = null,
        val records: List<RecordDto>? = null
    )

    fun toJson(records: List<ExperimentRecordEntity>): String {
        val dto = records.map(::toDto)
        return gson.toJson(
            linkedMapOf(
                "app" to APP_TAG,
                "formatVersion" to FORMAT_VERSION,
                "exportedAt" to System.currentTimeMillis(),
                "recordCount" to records.size,
                "records" to dto
            )
        )
    }

    fun fromJson(text: String): List<ExperimentRecordEntity> {
        if (text.isBlank()) throw TransferException("JSON 文件为空。")
        val root = runCatching { JsonParser.parseString(text) }.getOrElse {
            throw TransferException("无法解析 JSON：${it.message ?: "格式错误"}")
        }
        if (!root.isJsonObject) throw TransferException("JSON 顶层必须是对象。")
        val obj = root.asJsonObject
        if (obj.has("app") && obj.get("app").isJsonPrimitive &&
            !obj.get("app").asString.contains("Probability Lab", ignoreCase = true)
        ) {
            throw TransferException("这不是 Probability Lab 导出的数据文件。")
        }
        if (!obj.has("records") || !obj.get("records").isJsonArray) {
            throw TransferException("JSON 中缺少 records 数组。")
        }
        val version = obj.get("formatVersion")?.takeIf { it.isJsonPrimitive }?.asInt ?: FORMAT_VERSION
        if (version > FORMAT_VERSION) {
            throw TransferException("文件格式版本 $version 高于当前应用支持的 $FORMAT_VERSION。")
        }
        val records = runCatching {
            gson.fromJson<List<RecordDto>>(obj.get("records"), object : TypeToken<List<RecordDto>>() {}.type)
        }.getOrElse { throw TransferException("records 内容格式错误。") }
        return validateAndConvert(records, "JSON")
    }

    fun toCsv(records: List<ExperimentRecordEntity>): String {
        val header = listOf(
            "type", "createdAt", "title", "outcome", "rounds",
            "theoreticalProbability", "observedFrequency", "luckValue", "netUnits", "detailsJson"
        )
        return buildString {
            appendLine(header.joinToString(","))
            records.forEach { r ->
                appendLine(
                    listOf(
                        r.type, r.createdAt.toString(), r.title, r.outcome, r.rounds.toString(),
                        r.theoreticalProbability?.toString() ?: "",
                        r.observedFrequency?.toString() ?: "",
                        r.luckValue?.toString() ?: "",
                        r.netUnits?.toString() ?: "",
                        r.detailsJson
                    ).joinToString(",") { escapeCsv(it) }
                )
            }
        }
    }

    fun fromCsv(text: String): List<ExperimentRecordEntity> {
        if (text.isBlank()) throw TransferException("CSV 文件为空。")
        val rows = parseCsv(text)
        if (rows.size < 2) throw TransferException("CSV 至少需要表头和一行数据。")
        val header = rows.first().map { it.trim() }
        val required = listOf("type", "createdAt", "title", "outcome", "rounds")
        required.forEach { column ->
            if (!header.contains(column)) throw TransferException("CSV 缺少必需列：$column")
        }
        fun value(row: List<String>, name: String): String? {
            val index = header.indexOf(name)
            return if (index in row.indices) row[index].trim().ifEmpty { null } else null
        }
        val dtos = rows.drop(1).mapIndexedNotNull { index, row ->
            if (row.all { it.isBlank() }) return@mapIndexedNotNull null
            val line = index + 2
            fun parseDouble(name: String): Double? = value(row, name)?.let {
                it.toDoubleOrNull() ?: throw TransferException("第 $line 行的 $name 不是有效数字：$it")
            }
            fun parseLong(name: String): Long? = value(row, name)?.let {
                it.toLongOrNull() ?: throw TransferException("第 $line 行的 $name 不是有效整数：$it")
            }
            fun parseInt(name: String): Int? = value(row, name)?.let {
                it.toIntOrNull() ?: throw TransferException("第 $line 行的 $name 不是有效整数：$it")
            }
            RecordDto(
                type = value(row, "type"),
                createdAt = parseLong("createdAt"),
                title = value(row, "title"),
                outcome = value(row, "outcome"),
                rounds = parseInt("rounds"),
                theoreticalProbability = parseDouble("theoreticalProbability"),
                observedFrequency = parseDouble("observedFrequency"),
                luckValue = parseInt("luckValue"),
                netUnits = parseDouble("netUnits"),
                detailsJson = value(row, "detailsJson")
            )
        }
        return validateAndConvert(dtos, "CSV")
    }

    fun validate(record: ExperimentRecordEntity): String? {
        if (ExperimentType.fromKey(record.type) == null) return "未知实验类型：${record.type}"
        if (record.createdAt <= 0) return "时间戳无效。"
        if (record.createdAt > System.currentTimeMillis() + MAX_TIMESTAMP_FUTURE_MS) return "时间戳位于未来。"
        if (record.title.isBlank() || record.title.length > MAX_TEXT_LENGTH) return "实验标题为空或过长。"
        if (record.outcome.length > MAX_TEXT_LENGTH) return "实验结论过长。"
        if (record.rounds < 0 || record.rounds > 1_000_000) return "实验次数超出范围。"
        record.theoreticalProbability?.let {
            if (!it.isFinite() || it < 0.0 || it > 1.0) return "理论概率必须在 0..1 之间。"
        }
        record.observedFrequency?.let {
            if (!it.isFinite() || it < 0.0 || it > 1.0) return "实际频率必须在 0..1 之间。"
        }
        record.luckValue?.let {
            if (it < -100 || it > 100) return "运气值必须在 -100..100 之间。"
        }
        record.netUnits?.let {
            if (!it.isFinite() || kotlin.math.abs(it) > 1_000_000_000) return "净代币数无效。"
        }
        if (record.detailsJson.length > MAX_DETAILS_LENGTH) return "明细数据过大。"
        return null
    }

    private fun validateAndConvert(dtos: List<RecordDto>, source: String): List<ExperimentRecordEntity> {
        if (dtos.size > MAX_RECORDS) throw TransferException("$source 记录数超过上限 $MAX_RECORDS。")
        val result = ArrayList<ExperimentRecordEntity>(dtos.size)
        dtos.forEachIndexed { index, d ->
            val line = index + 1
            fun fail(message: String): Nothing = throw TransferException("$source 第 $line 条记录：$message")
            val type = d.type?.trim().orEmpty().ifBlank { fail("缺少实验类型") }
            val createdAt = d.createdAt ?: fail("缺少时间戳")
            val title = d.title?.trim().orEmpty().ifBlank { fail("缺少实验标题") }
            val outcome = d.outcome?.trim().orEmpty()
            val rounds = d.rounds ?: fail("缺少实验次数")
            val record = ExperimentRecordEntity(
                id = 0L,
                type = type,
                createdAt = createdAt,
                title = title,
                outcome = outcome,
                rounds = rounds,
                theoreticalProbability = d.theoreticalProbability,
                observedFrequency = d.observedFrequency,
                luckValue = d.luckValue,
                netUnits = d.netUnits,
                detailsJson = d.detailsJson?.takeIf { it.isNotBlank() } ?: "{}"
            )
            validate(record)?.let { fail(it) }
            result += record
        }
        if (result.isEmpty()) throw TransferException("$source 中没有可导入的记录。")
        return result
    }

    private fun toDto(record: ExperimentRecordEntity) = RecordDto(
        type = record.type,
        createdAt = record.createdAt,
        title = record.title,
        outcome = record.outcome,
        rounds = record.rounds,
        theoreticalProbability = record.theoreticalProbability,
        observedFrequency = record.observedFrequency,
        luckValue = record.luckValue,
        netUnits = record.netUnits,
        detailsJson = record.detailsJson
    )

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (!needsQuotes) value else "\"" + value.replace("\"", "\"\"") + "\""
    }

    /** 小型 RFC4180 解析器：支持引号、转义引号、逗号与换行。 */
    private fun parseCsv(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        fun endField() { row.add(field.toString()); field.setLength(0) }
        fun endRow() { endField(); rows.add(row); row = mutableListOf() }
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes && c == '"' && i + 1 < text.length && text[i + 1] == '"' -> {
                    field.append('"'); i++
                }
                c == '"' -> inQuotes = !inQuotes
                !inQuotes && c == ',' -> endField()
                !inQuotes && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    endRow()
                }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) endRow()
        return rows
    }
}
