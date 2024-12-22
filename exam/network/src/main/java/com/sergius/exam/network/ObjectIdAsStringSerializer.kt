package com.sergius.exam.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonEncoder
import org.bson.BSONDecoder

object ObjectIdAsStringSerializer: KSerializer<String> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(
        "ObjectIdAsStringSerializer",
        PrimitiveKind.STRING
    )

    override fun serialize(encoder: Encoder, value: String) {
        when (encoder) {
            is JsonEncoder -> encoder.encodeString(value)
            else -> throw SerializationException("ObjectIdAsString is not supported by ${encoder::class}")
        }
    }

    override fun deserialize(decoder: Decoder): String {
        return when (decoder) {
            is BSONDecoder -> decoder.decodeString()
            else -> throw SerializationException("ObjectIdAsString is not supported by ${decoder::class}")
        }
    }
}