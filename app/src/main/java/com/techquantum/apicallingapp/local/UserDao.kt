package com.techquantum.apicallingapp.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.techquantum.apicallingapp.models.response.UserResponseItem

@Dao
interface UserDao {

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertUsers(usersList: List<UserResponseItem>)

    @Query("SELECT * FROM user_response_item")
    suspend fun getAllUsers(): List<UserResponseItem>

    @Query("SELECT * FROM user_response_item WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserResponseItem?

    @Query("DELETE FROM user_response_item")
    suspend fun clearUsers()
}