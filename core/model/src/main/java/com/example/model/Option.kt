package com.example.model

import android.graphics.Color
import androidx.core.graphics.toColorLong
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable
data class Option(
    val option: String,
    @Serializable(with = ColorSerializer::class)
    val color: Long,
    val quantity: Int = 1
)

object ColorSerializer : KSerializer<Long> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("Color", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Long {
        val value = decoder.decodeString()
        return  value.removePrefix("#").toLong(16)
    }

    override fun serialize(encoder: Encoder, value: Long) {
        // Convert the Long value to a hexadecimal string and prefix it with "#"
        val hexString = "#${value.toString(16).padStart(6, '0')}"
        encoder.encodeString(hexString)
    }

}