package com.techquantum.apicallingapp.modules.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.techquantum.apicallingapp.models.data.UserListState
import com.techquantum.apicallingapp.modules.userDetails.navigation.HomeDetailsNavRoutes
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun HomeScreen(
    navController: NavHostController, viewModel: HomeViewModel = hiltViewModel()
) {
    val uiStates by viewModel.userListState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.getAllUsers()
    }

    HomeScreenContent(
        uiStates = uiStates,
        onUserItemClick = { userId ->
            navController.navigate(HomeDetailsNavRoutes.HomeDetails(userId))
        }
    )
}

@Composable
fun HomeScreenContent(
    uiStates: UserListState,
    onUserItemClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (uiStates) {
            UserListState.Loading -> {
                CircularProgressIndicator()
            }

            is UserListState.Success -> {
                LazyColumn {
                    items(uiStates.data) { user ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { user.id?.let { onUserItemClick(it) } }
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.Center) {
                                Text(text = "User Name: ${user.name}")
                                Text(text = "User Email: ${user.email}")
                            }
                        }
                    }
                }
            }

            is UserListState.Error -> {
                Text(uiStates.message)
            }

            else -> {}
        }
    }
}