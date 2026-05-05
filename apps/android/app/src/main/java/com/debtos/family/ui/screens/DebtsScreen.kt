package com.debtos.family.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.debtos.family.R
import com.debtos.family.data.DebtDto
import com.debtos.family.data.UserDto
import com.debtos.family.ui.viewmodel.DebtsViewModel
import java.time.LocalDate

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DebtsScreen(viewModel: DebtsViewModel, onLogout: () -> Unit) {
    val state by viewModel.state.collectAsState()

    var menuOpen by remember { mutableStateOf(false) }
    var showDebtDialog by remember { mutableStateOf(false) }
    var showPayDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refresh() }

    if (showDebtDialog) {
        CreateDebtDialog(
            users = state.users,
            loading = state.loading,
            onDismiss = { showDebtDialog = false },
            onConfirm = { title, principal, due, userId ->
                viewModel.createDebt(title, principal, due, userId)
                showDebtDialog = false
            },
        )
    }

    if (showPayDialog) {
        RegisterPaymentDialog(
            debts = state.items,
            loading = state.loading,
            onDismiss = { showPayDialog = false },
            onConfirm = { debtId, payerUserId, amount ->
                viewModel.registerPayment(debtId, payerUserId, amount)
                showPayDialog = false
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.debts_title)) },
                actions = {
                    if (state.isAdmin) {
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(imageVector = Icons.Default.MoreVert, contentDescription = null)
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(id = R.string.new_debt)) },
                                    onClick = {
                                        menuOpen = false
                                        showDebtDialog = true
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(id = R.string.register_payment)) },
                                    onClick = {
                                        menuOpen = false
                                        showPayDialog = true
                                    },
                                )
                            }
                        }
                    }

                    TextButton(onClick = { viewModel.logout(onLogout) }) {
                        Text(text = stringResource(id = R.string.logout))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize(),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { viewModel.refresh() }) {
                    Text(text = stringResource(id = R.string.refresh))
                }
            }

            if (!state.isAdmin) {
                Text(
                    text = stringResource(id = R.string.member_hint),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            if (state.loading) {
                CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            }

            state.error?.let { msg ->
                Text(
                    text = msg,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (!state.loading &&
                state.error == null &&
                state.items.isEmpty()
            ) {
                Text(
                    text = stringResource(id = R.string.empty_debts),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.items, key = { it.id }) { debt ->
                    Card(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = debt.title, style = MaterialTheme.typography.titleMedium)

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = debt.user.fullName,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Text(
                                    text = "(${statusEs(debt.status)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color =
                                        if (debt.status == "OVERDUE") MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Text(
                                text =
                                    "${stringResource(id = R.string.amount)}: ${money(debt.principal)}   Pagado: ${money(debt.paid)}   Pendiente: ${money(debt.remaining)}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            Text(
                                text =
                                    "${stringResource(id = R.string.due_date_short)} ${debt.dueDate.take(10)}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateDebtDialog(
    users: List<UserDto>,
    loading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, principal: Double, due: String, userId: String) -> Unit,
) {
    var title by remember { mutableStateOf("Nueva obligacion") }
    var amount by remember { mutableStateOf("0") }
    var due by remember { mutableStateOf(LocalDate.now().toString()) }
    var selectedUserId by remember(users) {
        mutableStateOf(users.firstOrNull()?.id.orEmpty())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.new_debt)) },
        text = {
            Column {
                if (users.isEmpty()) {
                    Text(text = stringResource(id = R.string.no_users))
                    return@Column
                }
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(text = stringResource(id = R.string.field_title)) },
                    singleLine = true,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(text = stringResource(id = R.string.amount)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = due,
                    onValueChange = { due = it },
                    label = { Text(text = stringResource(id = R.string.due_date)) },
                    singleLine = true,
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(text = stringResource(id = R.string.family_member), style = MaterialTheme.typography.labelLarge)
                users.forEach { user ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { selectedUserId = user.id },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selectedUserId == user.id, onClick = { selectedUserId = user.id })
                        Text(text = user.fullName, modifier = Modifier.padding(start = 8.dp))
                    }
                }

                if (loading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    CircularProgressIndicator()
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = amount.replace(",", ".").toDoubleOrNull() ?: return@TextButton
                    if (selectedUserId.isBlank()) return@TextButton
                    onConfirm(title, parsed, due.trim(), selectedUserId)
                },
                enabled =
                    users.isNotEmpty() &&
                        selectedUserId.isNotBlank() &&
                        !loading,
            ) {
                Text(text = stringResource(id = R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !loading) {
                Text(text = stringResource(id = R.string.cancel))
            }
        },
    )
}

@Composable
private fun RegisterPaymentDialog(
    debts: List<DebtDto>,
    loading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (debtId: String, payerUserId: String, amount: Double) -> Unit,
) {
    var amount by remember { mutableStateOf("0") }
    var selectedDebtId by remember(debts) { mutableStateOf(debts.firstOrNull()?.id.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.register_payment)) },
        text = {
            Column {
                if (debts.isEmpty()) {
                    Text(text = stringResource(id = R.string.no_debts))
                    return@Column
                }

                Text(text = stringResource(id = R.string.debt_pick), style = MaterialTheme.typography.labelLarge)
                debts.forEach { debt ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { selectedDebtId = debt.id },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selectedDebtId == debt.id, onClick = { selectedDebtId = debt.id })
                        Text(
                            text = "${debt.title} (${debt.user.fullName})",
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(text = stringResource(id = R.string.amount)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )

                if (loading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    CircularProgressIndicator()
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = amount.replace(",", ".").toDoubleOrNull() ?: return@TextButton
                    val debt = debts.firstOrNull { it.id == selectedDebtId } ?: return@TextButton
                    onConfirm(debt.id, debt.user.id, parsed)
                },
                enabled = debts.isNotEmpty() && selectedDebtId.isNotBlank() && !loading,
            ) {
                Text(text = stringResource(id = R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !loading) {
                Text(text = stringResource(id = R.string.cancel))
            }
        },
    )
}

private fun money(value: Double): String =
    "$" +
        "%.2f"
            .format(java.util.Locale.US, value)

private fun statusEs(status: String): String =
    when (status) {
        "PAID" -> "Pagada"
        "OVERDUE" -> "Vencida"
        "PENDING" -> "Pendiente"
        else -> status
    }
