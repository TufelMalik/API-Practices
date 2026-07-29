package com.techquantum.apicallingapp.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.techquantum.apicallingapp.models.response.Address
import com.techquantum.apicallingapp.models.response.Company
import kotlin.jvm.java

class Converter {
    private val gson = Gson()

    @TypeConverter
    fun addressToJson(address: Address): String {
        return gson.toJson(address, Address::class.java)
    }

    @TypeConverter
    fun jsonToAddress(json: String): Address {
        return gson.fromJson(json, Address::class.java)
    }

    @TypeConverter
    fun companyToJson(company: Company): String {
        return gson.toJson(company, Company::class.java)
    }

    @TypeConverter
    fun jsonToCompany(companyJson: String): Company {
        return gson.fromJson(companyJson, Company::class.java)
    }

}