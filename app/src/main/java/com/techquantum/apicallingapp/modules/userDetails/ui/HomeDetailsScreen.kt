package com.techquantum.apicallingapp.modules.userDetails.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.techquantum.apicallingapp.models.data.ApiStates
import com.techquantum.apicallingapp.models.response.UserResponseItem
import com.techquantum.apicallingapp.modules.home.ui.HomeViewModel
import com.techquantum.apicallingapp.modules.userDetails.components.InfoCard
import com.techquantum.apicallingapp.modules.userDetails.components.InfoRow

@Composable
fun HomeDetailsScreen(
    userId: Int,
    homeViewModel: HomeViewModel = hiltViewModel(),
    navController: NavHostController
) {
    LaunchedEffect(userId) {
        homeViewModel.getUserById(userId)
    }

    val uiState by homeViewModel.apiStates.collectAsStateWithLifecycle()
    when (val state = uiState) {

        ApiStates.Idle -> {}

        ApiStates.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is ApiStates.Success -> {
            HomeDetailsScreenContent(
                user = state.data.firstOrNull() ?: return,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        is ApiStates.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = state.message)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDetailsScreenContent(
    user: UserResponseItem,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = user.name ?: "User Details")
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                InfoCard(
                    title = "Basic Information"
                ) {
                    InfoRow("ID", user.id.toString())
                    InfoRow("Name", user.name)
                    InfoRow("Username", user.username)
                    InfoRow("Email", user.email)
                    InfoRow("Phone", user.phone)
                    InfoRow("Website", user.website)
                }
            }

            item {
                InfoCard(
                    title = "Address"
                ) {
                    InfoRow("Street", user.address?.street)
                    InfoRow("Suite", user.address?.suite)
                    InfoRow("City", user.address?.city)
                    InfoRow("Zip Code", user.address?.zipcode)
                }
            }

            item {
                InfoCard(
                    title = "Location"
                ) {
                    InfoRow("Latitude", user.address?.geo?.lat)
                    InfoRow("Longitude", user.address?.geo?.lng)
                }
            }

            item {
                InfoCard(
                    title = "Company"
                ) {
                    InfoRow("Company", user.company?.name)
                    InfoRow("Catch Phrase", user.company?.catchPhrase)
                    InfoRow("Business", user.company?.bs)
                }
            }
        }
    }
}

