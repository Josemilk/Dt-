package com.example.data.mqtt

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BusinessPayload(
    val id: String,
    val name: String,
    val province: String,
    val municipality: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val phone: String,
    val category: String,
    val description: String,
    val imageBase64: String? = null,
    val connectionLink: String = "",
    val updatedAt: Long,
    val deletionScheduledAt: Long? = null,
    val isDeleted: Boolean = false
)

@JsonClass(generateAdapter = true)
data class JobOfferPayload(
    val id: String,
    val businessId: String,
    val businessName: String,
    val businessCategory: String,
    val title: String,
    val description: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val phone: String,
    val createdAt: Long,
    val isCancelled: Boolean,
    val cancelledAt: Long?,
    val province: String = ""
)

@JsonClass(generateAdapter = true)
data class ProductPayload(
    val id: String,
    val businessId: String,
    val businessName: String,
    val businessAddress: String,
    val businessLatitude: Double?,
    val businessLongitude: Double?,
    val businessPhone: String,
    val title: String,
    val description: String,
    val priceText: String,
    val category: String,
    val otherCategoryDetail: String,
    val measureUnit: String,
    val measureValue: String,
    val imageBase64List: List<String> = emptyList(),
    val ratingSum: Int,
    val ratingCount: Int,
    val averageRating: Float,
    val isDeleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val province: String = ""
)

@JsonClass(generateAdapter = true)
data class ProductInteractionPayload(
    val reviewId: String,
    val productId: String,
    val productTitle: String,
    val businessId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)
