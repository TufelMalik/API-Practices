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
    fun insertUsers(usersList: List<UserResponseItem>)

    @Query("SELECT * FROM user_response_item")
    fun getAllUsers(): List<UserResponseItem>

    @Query("SELECT * FROM user_response_item WHERE id = :userId")
    fun getUserById(userId: Int): List<UserResponseItem>

    @Update
    fun updateUsers(usersList: List<UserResponseItem>)

}