package com.example.ternakku.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState = viewModel.uiStateHewan

    LaunchedEffect(uiState.pesanError, viewModel.gagalMemuat) {
        if (!viewModel.gagalMemuat) {
            uiState.pesanError?.let {
                snackbarHostState.showSnackbar(it)
                viewModel.clearError()
            }
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        when {
            viewModel.gagalMemuat -> ErrorScreen(
                pesan = uiState.pesanError.orEmpty(),
                retryAction = viewModel::muatData,
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            )

            // Loading awal (form belum terisi data dari server)
            uiState.isLoading && uiState.detailHewan.id == 0 -> LoadingScreen(
                modifier = Modifier.padding(innerPadding)
            )

            // Memakai ulang form dari HalamanEntry
            else -> EntryHewanBody(
                uiStateHewan = uiState,
                onHewanValueChange = viewModel::updateUiState,
                onSaveClick = {
                    coroutineScope.launch {
                        if (viewModel.editSatuHewan()) navigateBack()
                    }
                },
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }
}
