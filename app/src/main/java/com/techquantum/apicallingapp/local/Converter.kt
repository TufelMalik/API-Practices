package com.techquantum.apicallingapp.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.techquantum.apicallingapp.models.response.Address
import com.techquantum.apicallingapp.models.response.Company
import kotlin.jvm.java

class Converter {
    private val gson = Gson()

    @TypeConverter
    fun addressToJson(address: Address?): String? {
        return address?.let { gson.toJson(it, Address::class.java) }
    }

    @TypeConverter
    fun jsonToAddress(json: String?): Address? {
        return json?.takeIf { it.isNotBlank() }?.let { gson.fromJson(it, Address::class.java) }
    }

    @TypeConverter
    fun companyToJson(company: Company?): String? {
        return company?.let { gson.toJson(it, Company::class.java) }
    }

    @TypeConverter
    fun jsonToCompany(companyJson: String?): Company? {
        return companyJson?.takeIf { it.isNotBlank() }?.let { gson.fromJson(it, Company::class.java) }
    }
}