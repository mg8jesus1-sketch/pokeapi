package com.example.poketrain.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrain.R
import com.example.poketrain.ui.components.EmptyView
import com.example.poketrain.ui.components.ErrorView
import com.example.poketrain.ui.components.LoadingView
import com.example.poketrain.ui.components.TrainerCard
import com.example.poketrain.uistate.UiState
import com.example.poketrain.viewmodel.TrainerListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerListScreen(
    onTrainerClick: (Int) -> Unit,
    viewModel: TrainerListViewModel = viewModel(factory = TrainerListViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val myId by viewModel.myTrainerId.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.nav_trainers))
                },
                actions = {
                    IconButton(onClick = viewModel::load) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val s = state) {
                UiState.Loading -> LoadingView()

                is UiState.Error -> ErrorView(
                    message = s.message,
                    onButtonClick = viewModel::load
                )

                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyView(
                            message = stringResource(R.string.trainers_empty)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.data, key = { it.id }) { trainer ->
                                TrainerCard(
                                    trainer = trainer,
                                    isMe = trainer.id == myId,
                                    onClick = {
                                        onTrainerClick(trainer.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}