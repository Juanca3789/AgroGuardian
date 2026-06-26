package com.dev.jcctech.agroguardian.data.remote.model.forum

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime

@Serializable
data class QuestionResponse(
    val id: Long,
    @SerialName("user_id") val userId: Long? = null,
    @SerialName("user") val author: String,
    val title: String,
    val content: String,
    @SerialName("created_at") 
    @Serializable(with = Iso8601TimestampSerializer::class)
    val createdAt: Long,
    @SerialName("answer_count") val answerCount: Int? = null
)

object Iso8601TimestampSerializer : kotlinx.serialization.KSerializer<Long> {
    override val descriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor(
        "Iso8601Timestamp",
        kotlinx.serialization.descriptors.PrimitiveKind.STRING
    )

    @OptIn(ExperimentalTime::class)
    override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: Long) {
        val instant = Instant.fromEpochMilliseconds(value)
        encoder.encodeString(instant.toString())
    }

    @OptIn(ExperimentalTime::class)
    override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): Long {
        val string = decoder.decodeString()
        return try {
            // Intentar parsear como ISO 8601
            Instant.parse(string).toEpochMilliseconds()
        } catch (e: Exception) {
            // Si falla, intentar como timestamp numérico
            string.toLongOrNull() ?: 0L
        }
    }
}