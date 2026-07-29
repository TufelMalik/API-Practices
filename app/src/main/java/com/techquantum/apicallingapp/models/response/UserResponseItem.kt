package com.techquantum.apicallingapp.models.response


import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "user_response_item")
@Serializable
data class UserResponseItem(
    @SerialName("id")
    @PrimaryKey val id: Int? = 0,
    @SerialName("address")
    val address: Address? = Address(),
    @SerialName("company")
    val company: Company? = Company(),
    @SerialName("email")
    val email: String? = "",
    @SerialName("name")
    val name: String? = "",
    @SerialName("phone")
    val phone: String? = "",
    @SerialName("username")
    val username: String? = "",
    @SerialName("website")
    val website: String? = ""
)