package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.DetailHewan
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.STATUS_TERJUAL
import com.example.ternakku.viewmodel.STATUS_TERSEDIA
import com.example.ternakku.viewmodel.UIStateHewan
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }

    // Tampilkan pesan error dari server (mis. validasi gagal / koneksi terputus)
    LaunchedEffect(viewModel.uiStateHewan.pesanError) {
        viewModel.uiStateHewan.pesanError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.addHewan()) navigateBack()
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        FormInputHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            enabled = !uiStateHewan.isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid && !uiStateHewan.isLoading,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (uiStateHewan.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.btn_submit))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormInputHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    var tampilDatePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama)) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text(stringResource(R.string.jenis)) },
            placeholder = { Text("Sapi, Kambing, Domba, Ayam, …") },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                // hanya angka yang diterima
                onValueChange(detailHewan.copy(harga = input.filter { it.isDigit() }.take(10)))
            },
            label = { Text(stringResource(R.string.harga)) },
            supportingText = {
                detailHewan.harga.toIntOrNull()?.takeIf { it > 0 }?.let { Text(formatRupiah(it)) }
            },
            isError = detailHewan.harga.isNotEmpty() &&
                    (detailHewan.harga.toIntOrNull() ?: 0) <= 0,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        // Tanggal lahir dipilih lewat DatePicker agar format selalu YYYY-MM-DD
        OutlinedTextField(
            value = formatTanggal(detailHewan.tanggalLahir).orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.tanggal_lahir)) },
            placeholder = { Text(stringResource(R.string.pilih_tanggal)) },
            trailingIcon = {
                Row {
                    if (detailHewan.tanggalLahir.isNotEmpty()) {
                        IconButton(
                            onClick = { onValueChange(detailHewan.copy(tanggalLahir = "")) },
                            enabled = enabled
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.hapus_tanggal))
                        }
                    }
                    IconButton(onClick = { tampilDatePicker = true }, enabled = enabled) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = stringResource(R.string.pilih_tanggal))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        Text(
            text = stringResource(R.string.status),
            style = MaterialTheme.typography.titleSmall
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))) {
            listOf(
                STATUS_TERSEDIA to R.string.tersedia,
                STATUS_TERJUAL to R.string.terjual
            ).forEach { (nilai, label) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.selectable(
                        selected = detailHewan.status == nilai,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onValueChange(detailHewan.copy(status = nilai)) }
                    )
                ) {
                    RadioButton(
                        selected = detailHewan.status == nilai,
                        onClick = null,
                        enabled = enabled
                    )
                    Text(stringResource(label))
                }
            }
        }

        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_medium))
            )
        }
    }

    if (tampilDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggalToMillis(detailHewan.tanggalLahir),
            // tanggal lahir tidak boleh di masa depan
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampilDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onValueChange(detailHewan.copy(tanggalLahir = millisToTanggal(it)))
                    }
                    tampilDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { tampilDatePicker = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
