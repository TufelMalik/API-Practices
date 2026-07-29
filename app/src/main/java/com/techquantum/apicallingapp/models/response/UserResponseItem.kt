package com.techquantum.apicallingapp.models.response


import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Entity(tableName = "user_response_item")
@Serializable
data class UserResponseItem(
    @SerializedName("id")
    @PrimaryKey val id: Int? = 0,
    @SerializedName("address")
    val address: Address? = Address(),
    @SerializedName("company")
    val company: Company? = Company(),
    @SerializedName("email")
    val email: String? = "",
    @SerializedName("name")
    val name: String? = "",
    @SerializedName("phone")
    val phone: String? = "",
    @SerializedName("username")
    val username: String? = "",
    @SerializedName("website")
    val website: String? = ""
)