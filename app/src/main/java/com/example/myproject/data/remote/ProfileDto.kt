package com.example.myproject.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    val gender: String,
    @SerialName("birth_date") val birthDate: String,
    @SerialName("license_number") val licenseNumber: String,
    @SerialName("license_issue_date") val licenseIssueDate: String,
    @SerialName("license_photo_path") val licensePhotoPath: String,
    @SerialName("passport_photo_path") val passportPhotoPath: String,
    @SerialName("avatar_path") val avatarPath: String? = null
)
