package com.gotem2006.vitaltech.feature.cart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.gotem2006.vitaltech.core.common.asRub

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBack: () -> Unit,
    vm: CartViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Корзина") }) }
    ) { pad ->
        when {
            state.loading -> Box(Modifier.fillMaxSize().padding(pad)) { CircularProgressIndicator() }
            state.error != null -> Column(Modifier.padding(pad).padding(16.dp)) {
                Text("Ошибка: ${state.error}"); Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = vm::refresh) { Text("Повторить") }
            }
            else -> {
                val cart = state.data!!
                Column(Modifier.padding(pad)) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(cart.items, key = { it.id }) { item ->
                            Card {
                                Row(Modifier.padding(12.dp)) {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(72.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                                            // NEW: чекбокс выбора
                                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                                Text("Выбрано")
                                                Checkbox(
                                                    checked = item.isSelected,
                                                    onCheckedChange = { vm.toggle(item.id) }
                                                )
                                            }
                                        }
                                        Text("${item.pricePerItem.asRub()} × ${item.quantity}")
                                        if (item.availableQuantity != null)
                                            Text("Доступно: ${item.availableQuantity}")
                                        Text("Итого: ${item.total.asRub()}")
                                        Row(
                                            Modifier.padding(top = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(onClick = { vm.dec(item.id) }) { Text("-") }
                                            OutlinedButton(onClick = { vm.add(item.id) }) { Text("+") }
                                            OutlinedButton(onClick = { vm.delete(item.id) }) { Text("Удалить") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Divider()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Итого (по выбранным)")
                        Text(cart.total.asRub(), style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}
