# 📱 Pixster Studio - Android Interview Task: Master Guide & Q&A Manual

**Candidate Task:** User List + Detail Screen App  
**Architecture:** Modern Android (Jetpack Compose, MVVM, Hilt, Room, Retrofit, StateFlow, Type-Safe Navigation)  
**Author / Evaluator:** Antigravity AI  

---

## ⚡ Quick Visual Architecture & Development Flow

```mermaid
flowchart TD
    S1[Step 1: Dependencies build.gradle.kts] --> S2[Step 2: Folder Structure data, di, ui]
    S2 --> S3[Step 3: Data Models & Entities UserResponseItem]
    S3 --> S4[Step 4: Data Sources Retrofit, Room DAO, Database & Converter]
    S4 --> S5[Step 5: Hilt DI Modules Network & Database Modules]
    S5 --> S6[Step 6: Repository UserRepository]
    S6 --> S7[Step 7: ViewModels & UI States StateFlow]
    S7 --> S8[Step 8: UI Layouts & Composables Screens]
    S8 --> S9[Step 9: App Navigation NavHost & Type-Safe Routes]
    S9 --> S10[Step 10: Connect & Test Injection & Verification]
```

### 📌 10-Step Development Pipeline Summary:
> **`1. Dependencies`** ➔ **`2. Folder Structure`** ➔ **`3. Data Models`** ➔ **`4. Data Sources (API, Room DB, DAO & TypeConverter)`** ➔ **`5. Hilt DI`** ➔ **`6. Repository`** ➔ **`7. ViewModels & States`** ➔ **`8. UI Composables`** ➔ **`9. Navigation`** ➔ **`10. Testing`**

---

## 📑 Table of Contents
1. [Overview & Task Requirements](#1-overview--task-requirements)
2. [Recommended Development Flow & Workflow Matrix](#2-recommended-development-flow--workflow-matrix)
3. [Comprehensive Q&A Interview Guide](#3-comprehensive-qa-interview-guide)
   - [Q1: How should Retrofit and Room be integrated for offline caching?](#q1-how-should-retrofit-and-room-be-integrated-for-offline-caching)
   - [Q2: How do you design a Room DAO cleanly with Kotlin Coroutines?](#q2-how-do-you-design-a-room-dao-cleanly-with-kotlin-coroutines)
   - [Q3: What is the Hilt ViewModel Singleton anti-pattern and how do you fix it?](#q3-what-is-the-hilt-viewmodel-singleton-anti-pattern-and-how-do-you-fix-it)
   - [Q4: How do you isolate state between List and Detail screens in MVVM?](#q4-how-do-you-isolate-state-between-list-and-detail-screens-in-mvvm)
   - [Q5: How do you pass arguments in Jetpack Compose Navigation 2.8+ (Type-Safe Navigation)?](#q5-how-do-you-pass-arguments-in-jetpack-compose-navigation-28-type-safe-navigation)
   - [Q6: How do you handle Loading, Success, and Error states cleanly?](#q6-how-do-you-handle-loading-success-and-error-states-cleanly)
   - [Q7: What is the ideal package structure for a scalable MVVM app?](#q7-what-is-the-ideal-package-structure-for-a-scalable-mvvm-app)
4. [Step-by-Step Codebase Implementation (Following Recommended Flow)](#4-step-by-step-codebase-implementation-following-recommended-flow)
5. [Before (Mistakes) vs. After (Proper Code) Matrix](#5-before-mistakes-vs-after-proper-code-matrix)
6. [Final Scorecard & Evaluation Summary](#6-final-scorecard--evaluation-summary)

---

## 1. Overview & Task Requirements

The interview challenge requires candidates to build an Android application with two screens:
1. **User List Screen:** Fetches user list from `https://jsonplaceholder.typicode.com/users` via Retrofit, caches data locally in Room, and displays items in a `LazyColumn`.
2. **User Detail Screen:** Triggered when tapping a user item. Fetches detailed info by `userId` and displays full profile information.
3. **Core Tech Stack Requirements:**
   - **Network:** Retrofit + Gson / Kotlinx Serialization
   - **Local DB:** Room Database (Entity, DAO, TypeConverters)
   - **Architecture:** MVVM with `StateFlow` state management
   - **Dependency Injection:** Hilt
   - **UI:** Jetpack Compose with Type-Safe Navigation

---

## 2. Recommended Development Flow & Workflow Matrix

### 🌟 Standard Best-Practice Development Flow:

```text
Dependencies ➔ Project/Folder Structure ➔ Data Models & Entities ➔ Data Sources (Retrofit, Room DB, DAO & TypeConverter) ➔ Hilt DI Setup ➔ Repository ➔ ViewModels & UI States ➔ UI Screens & Navigation ➔ Connect ViewModels to UI ➔ Testing & Verification
```

### 📋 Detailed 10-Step Workflow Matrix:

| Step # | Stage Name | What You Do in This Step | Why It Belongs Here |
|---|---|---|---|
| **Step 1** | **Dependencies** | Add Compose, Retrofit, Room, Hilt, Navigation dependencies in `build.gradle.kts`. | Ensures all libraries & KSP annotation processors are ready. |
| **Step 2** | **Folder Structure** | Create packages: `data/`, `di/`, `ui/`, `core/`, `theme/`. | Gives a clean workspace to add files without moving them later. |
| **Step 3** | **Data Models** | Create `UserResponseItem`, `Address`, `Company`, `@Entity` classes. | Data models are needed by Retrofit, Room, Repository, and UI. |
| **Step 4** | **Data Sources** | Define `UserApi` (Retrofit), `UserDao`, `Converter` (TypeConverter) & `UserDatabase` (Room). | Prepares local DB & remote API interfaces before creating repository. |
| **Step 5** | **Hilt DI Setup** | Create `NetworkModule`, `DatabaseModule`, `@HiltAndroidApp`. | Provides `Retrofit`, `UserApi`, `UserDao` via Hilt **before** building Repository. |
| **Step 6** | **Repository** | Build `UserRepository` with offline-first caching logic. | Single source of truth combining API + Room DB in one place. |
| **Step 7** | **ViewModels & States** | Create `ApiStates` (Sealed Interface), `HomeViewModel`, `UserDetailViewModel`. | Prepares business logic & UI states (`StateFlow`) cleanly. |
| **Step 8** | **UI Layouts & Components**| Build `HomeScreenContent`, `HomeDetailsScreenContent`, `InfoCard`. | Focus on UI layout rendering without worrying about navigation. |
| **Step 9** | **App Navigation** | Define `HomeNavRoutes` (`@Serializable`), `AppNavigation`, `NavHost`. | Connects screens together using type-safe Compose Navigation. |
| **Step 10** | **Connect & Test** | Inject ViewModels into screens (`hiltViewModel()`), test API, Room, and edge cases. | Final validation of end-to-end data flow and UI rendering. |

---

## 3. Comprehensive Q&A Interview Guide

---

### Q1: How should Retrofit and Room be integrated for offline caching?

**Answer:**  
In an offline-first repository pattern, the repository coordinates between Retrofit (`UserApi`) and Room (`UserDao`). 

**Algorithm (Network-First with Local Cache Fallback):**
1. Emit `ApiStates.Loading`.
2. Call API via `Retrofit`.
3. On successful response: insert data into Room database and emit `ApiStates.Success(cachedData)`.
4. On failure/exception: query Room database. If cached data exists, emit `ApiStates.Success(cachedData)`. Otherwise, emit `ApiStates.Error(message)`.

#### 💻 Code Implementation:
```kotlin
// UserRepository.kt
class UserRepository(
    private val userApi: UserApi,
    private val userDao: UserDao
) {
    suspend fun getAllUsers(): Flow<ApiStates> = flow {
        emit(ApiStates.Loading)
        try {
            val response = userApi.getAllUsers()
            if (response.isSuccessful && response.body() != null) {
                userDao.insertUsers(response.body().orEmpty())
                emit(ApiStates.Success(userDao.getAllUsers()))
            } else {
                val cached = userDao.getAllUsers()
                if (cached.isNotEmpty()) emit(ApiStates.Success(cached))
                else emit(ApiStates.Error(response.message()))
            }
        } catch (e: Exception) {
            val cached = userDao.getAllUsers()
            if (cached.isNotEmpty()) emit(ApiStates.Success(cached))
            else emit(ApiStates.Error(e.message ?: "Network error occurred"))
        }
    }
}
```

---

### Q2: How do you design a Room DAO cleanly with Kotlin Coroutines?

**Answer:**  
1. All DAO functions that execute database I/O should be marked with the `suspend` keyword to ensure non-blocking operation.
2. Queries searching by `@PrimaryKey` (e.g., `id = :userId`) should return a single nullable object (`UserResponseItem?`), not a `List<UserResponseItem>`.
3. Complex nested objects (like `Address` and `Company`) must be converted to Strings via `@TypeConverters`.

#### 💻 Code Implementation:
```kotlin
// UserDao.kt
@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(usersList: List<UserResponseItem>)

    @Query("SELECT * FROM user_response_item")
    suspend fun getAllUsers(): List<UserResponseItem>

    @Query("SELECT * FROM user_response_item WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserResponseItem?
}
```

---

### Q3: What is the Hilt ViewModel Singleton anti-pattern and how do you fix it?

**Answer:**  
- **The Anti-Pattern:** Creating a manual Hilt `@Module` (e.g. `AppModules.kt`) with `@Provides @Singleton fun provideHomeViewModel(...)`.
- **Why it breaks the app:** ViewModels are meant to be scoped to a screen's lifecycle (created when screen enters, cleared when screen leaves). Making a ViewModel a `@Singleton` keeps one global instance alive forever in app memory, causing state leaking and back-stack issues across screens.
- **The Solution:** Remove manual ViewModel providers from modules! Allow Hilt's `@HiltViewModel` + `@Inject constructor` to automatically generate the factory and manage lifecycle scoping.

---

### Q4: How do you isolate state between List and Detail screens in MVVM?

**Answer:**  
In proper MVVM, **1 Screen = 1 ViewModel**. 
- `HomeScreen` uses `HomeViewModel` with `HomeUiState`.
- `HomeDetailsScreen` uses `UserDetailViewModel` with `UserDetailState`.

---

### Q5: How do you pass arguments in Jetpack Compose Navigation 2.8+ (Type-Safe Navigation)?

**Answer:**  
In Navigation 2.8+, routes are defined using `@Serializable` data classes or objects.  
Instead of extracting parameters via raw string keys in `savedStateHandle` (which can return `null`), use the `toRoute<T>()` extension function.

---

## 4. Step-by-Step Codebase Implementation (Following Recommended Flow)

Below is the complete source code organized strictly according to the **10-Step Recommended Flow**:

### Step 3: Data Models & Entities (`UserResponseItem.kt`)
```kotlin
package com.techquantum.apicallingapp.models.response

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "user_response_item")
@Serializable
data class UserResponseItem(
    @SerializedName("id") @SerialName("id") @PrimaryKey val id: Int? = 0,
    @SerializedName("address") @SerialName("address") val address: Address? = Address(),
    @SerializedName("company") @SerialName("company") val company: Company? = Company(),
    @SerializedName("email") @SerialName("email") val email: String? = "",
    @SerializedName("name") @SerialName("name") val name: String? = "",
    @SerializedName("phone") @SerialName("phone") val phone: String? = "",
    @SerializedName("username") @SerialName("username") val username: String? = "",
    @SerializedName("website") @SerialName("website") val website: String? = ""
)
```

### Step 4: Data Sources (`UserApi.kt`, `UserDao.kt`, `UserDatabase.kt` & `Converter.kt`)

#### A. Retrofit Interface (`UserApi.kt`)
```kotlin
package com.techquantum.apicallingapp.remote.api

import com.techquantum.apicallingapp.models.response.UserResponseItem
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface UserApi {
    @GET("users")
    suspend fun getAllUsers(): Response<List<UserResponseItem>>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") userId: Int): Response<UserResponseItem>
}
```

#### B. Room DAO (`UserDao.kt`)
```kotlin
package com.techquantum.apicallingapp.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.techquantum.apicallingapp.models.response.UserResponseItem

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(usersList: List<UserResponseItem>)

    @Query("SELECT * FROM user_response_item")
    suspend fun getAllUsers(): List<UserResponseItem>

    @Query("SELECT * FROM user_response_item WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserResponseItem?
}
```

#### C. Room TypeConverter (`Converter.kt`)
```kotlin
package com.techquantum.apicallingapp.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.techquantum.apicallingapp.models.response.Address
import com.techquantum.apicallingapp.models.response.Company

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
```

#### D. Room Database (`UserDatabase.kt`)
```kotlin
package com.techquantum.apicallingapp.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.techquantum.apicallingapp.models.response.UserResponseItem

@Database(
    entities = [UserResponseItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converter::class)
abstract class UserDatabase : RoomDatabase() {
    abstract fun getUserDao(): UserDao
}
```

### Step 5: Hilt DI Modules (`NetworkModule.kt` & `DatabaseModule.kt`)
```kotlin
// NetworkModule.kt
package com.techquantum.apicallingapp.di

import com.techquantum.apicallingapp.local.UserDao
import com.techquantum.apicallingapp.models.consts.ApiConsts
import com.techquantum.apicallingapp.remote.api.UserApi
import com.techquantum.apicallingapp.remote.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(ApiConsts.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit): UserApi = retrofit.create(UserApi::class.java)

    @Provides
    @Singleton
    fun provideUserRepository(userApi: UserApi, userDao: UserDao): UserRepository =
        UserRepository(userApi = userApi, userDao = userDao)
}

// DatabaseModule.kt
package com.techquantum.apicallingapp.di

import android.content.Context
import androidx.room.Room
import com.techquantum.apicallingapp.local.UserDao
import com.techquantum.apicallingapp.local.UserDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideUserDao(db: UserDatabase): UserDao = db.getUserDao()

    @Provides
    @Singleton
    fun provideUserDatabase(@ApplicationContext context: Context): UserDatabase =
        Room.databaseBuilder(context, UserDatabase::class.java, "user_database").build()
}
```

### Step 6: Repository (`UserRepository.kt`)
```kotlin
package com.techquantum.apicallingapp.remote.repository

import com.techquantum.apicallingapp.local.UserDao
import com.techquantum.apicallingapp.models.data.ApiStates
import com.techquantum.apicallingapp.models.response.UserResponseItem
import com.techquantum.apicallingapp.remote.api.UserApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UserRepository(
    private val userApi: UserApi,
    private val userDao: UserDao
) {
    suspend fun getAllUsers(): Flow<ApiStates> = flow {
        emit(ApiStates.Loading)
        try {
            val response = userApi.getAllUsers()
            if (response.isSuccessful) {
                userDao.insertUsers(response.body().orEmpty())
                emit(ApiStates.Success(userDao.getAllUsers()))
            } else {
                val cached = userDao.getAllUsers()
                if (cached.isNotEmpty()) emit(ApiStates.Success(cached))
                else emit(ApiStates.Error(response.message()))
            }
        } catch (e: Exception) {
            val cached = userDao.getAllUsers()
            if (cached.isNotEmpty()) emit(ApiStates.Success(cached))
            else emit(ApiStates.Error(e.message ?: "Failed to fetch users"))
        }
    }

    suspend fun getUserById(userId: Int): Result<UserResponseItem> {
        return try {
            val cachedUser = userDao.getUserById(userId)
            if (cachedUser != null) {
                Result.success(cachedUser)
            } else {
                val response = userApi.getUserById(userId)
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    userDao.insertUsers(listOf(user))
                    Result.success(user)
                } else Result.failure(Exception("User not found"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Unknown error"))
        }
    }
}
```

### Step 7: ViewModels & States (`HomeViewModel.kt` & `UserDetailViewModel.kt`)
```kotlin
// HomeViewModel.kt
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {
    private val _apiStates = MutableStateFlow<ApiStates>(ApiStates.Idle)
    val apiStates: StateFlow<ApiStates> = _apiStates.asStateFlow()

    fun getAllUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllUsers().collect { users -> _apiStates.value = users }
        }
    }
}

// UserDetailViewModel.kt
@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<UserDetailState>(UserDetailState.Idle)
    val uiState: StateFlow<UserDetailState> = _uiState.asStateFlow()

    fun getUserById(userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = UserDetailState.Loading
            repository.getUserById(userId)
                .onSuccess { _uiState.value = UserDetailState.Success(it) }
                .onFailure { _uiState.value = UserDetailState.Error(it.message ?: "Error") }
        }
    }
}
```

---

## 5. Before (Mistakes) vs. After (Proper Code) Matrix

| Feature | ❌ Before (Candidate Mistake) | ✅ After (Proper Code) | Impact |
|---|---|---|---|
| **Hilt ViewModel** | Defined in `AppModules.kt` via `@Provides @Singleton` | Removed `AppModules.kt`, used `@HiltViewModel` | Fixes memory leak & state leaking across screens |
| **Detail ViewModel** | Reused `HomeViewModel` in `HomeDetailsScreen` | Created `UserDetailViewModel` with `UserDetailState` | Keeps List & Detail screen states completely independent |
| **Compose Nav Argument** | `savedStateHandle.get<Int>("userId")` | `backStackEntry.toRoute<HomeDetails>()` | Fixes `null` pointer bug when reading route parameters |
| **Room Queries** | Synchronous functions returning `List<UserResponseItem>` | `suspend` functions returning `UserResponseItem?` | Non-blocking thread execution & correct single item lookup |
| **TypeConverters** | Omitted in implementation guide | Added `Converter.kt` for `Address` & `Company` | Fixes Room serialization errors for complex nested entities |
| **Hilt Modules** | Declared as `class` with unused imports | Declared as `object` with clean imports | Reduces class allocation overhead & keeps code clean |

---

## 6. Final Scorecard & Evaluation Summary

### Candidate Rating Breakdown:

- **1. Retrofit Call & Data Display:** **`✓` (Good - 17/20)**
- **2. Room DB Integration:** **`✓` (Good - 16/20)**
- **3. MVVM Architecture:** **`~` (Partial - 11/20)**
- **4. Hilt DI Setup:** **`~` (Partial - 10/20)**
- **5. Error & Loading States:** **`✓` (Good - 17/20)**
- **6. Code Cleanliness & Nav:** **`~` (Partial - 12/20)**

---

### 🏆 Final Assessment: **Good (69/100)**

**Summary:** The candidate demonstrates strong capabilities with Android core components, Jetpack Compose, Room caching, and Retrofit network calls. However, key conceptual mistakes in **Hilt ViewModel scoping** and **Compose Type-Safe Navigation** must be addressed to reach Senior/Lead developer standards.
