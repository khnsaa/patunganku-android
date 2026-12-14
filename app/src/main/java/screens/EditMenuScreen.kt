package com.patunganku.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patunganku.app.components.BackButton
import com.patunganku.app.domain.model.BillItem
import com.patunganku.app.utils.*
import kotlin.math.roundToLong

@Composable
fun EditMenuScreen(
    items: List<BillItem>,
    onAddItem: (name: String, price: Double) -> Unit,
    onUpdateItem: (id: String, name: String, price: Double) -> Unit,
    onRemoveItem: (id: String) -> Unit,
    onBack: () -> Unit,
    onContinueToSplit: () -> Unit
) {
    var itemNameInput by remember { mutableStateOf("") }
    var itemPriceInput by remember { mutableStateOf("") }
    var editingItemId by remember { mutableStateOf<String?>(null) }

    val parsedPrice = itemPriceInput.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
    val isFormValid = itemNameInput.trim().isNotEmpty() && parsedPrice > 0.0
    val subtotal = items.sumOf { it.price }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            BackButton(onClick = onBack)

            Text(
                text = "Edit Menu",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Periksa daftar pesanan",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Ubah, tambah, atau hapus item sesuai struk.",
            fontSize = 13.sp,
            color = TextGray
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Form Input / Edit Menu
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderPink)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editingItemId != null) "Ubah item terpilih" else "Nama menu",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )

                    if (editingItemId != null) {
                        Text(
                            text = "Batal edit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Maroon,
                            modifier = Modifier.clickable {
                                editingItemId = null
                                itemNameInput = ""
                                itemPriceInput = ""
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = itemNameInput,
                    onValueChange = { itemNameInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Contoh: Nasi Goreng Spesial",
                            fontSize = 13.sp,
                            color = TextGray
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Maroon,
                        unfocusedBorderColor = BorderPink,
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Harga (Rp)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = itemPriceInput,
                    onValueChange = { newValue ->
                        itemPriceInput = newValue.filter { it.isDigit() }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Contoh: 32000",
                            fontSize = 13.sp,
                            color = TextGray
                        )
                    },
                    prefix = {
                        Text(
                            text = "Rp ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Maroon,
                        unfocusedBorderColor = BorderPink,
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val currentEditId = editingItemId
                        if (currentEditId != null) {
                            onUpdateItem(currentEditId, itemNameInput, parsedPrice)
                            editingItemId = null
                        } else {
                            onAddItem(itemNameInput, parsedPrice)
                        }
                        itemNameInput = ""
                        itemPriceInput = ""
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LightPink,
                        contentColor = Maroon,
                        disabledContainerColor = Color(0xFFF3EEF1),
                        disabledContentColor = TextGray
                    )
                ) {
                    Icon(
                        imageVector = if (editingItemId != null) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (editingItemId != null) "Simpan Perubahan" else "Tambahkan Menu",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Header Daftar Menu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daftar menu (${items.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )

            if (items.isNotEmpty()) {
                Text(
                    text = "Ketuk item untuk edit",
                    fontSize = 11.sp,
                    color = TextGray
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (items.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(0.8.dp, BorderPink)
            ) {
                Text(
                    text = "Daftar menu masih kosong. Tambahkan minimal 1 menu di form atas untuk melanjutkan.",
                    fontSize = 12.sp,
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }
        } else {
            items.forEach { item ->
                val isBeingEdited = item.id == editingItemId
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            editingItemId = item.id
                            itemNameInput = item.name
                            itemPriceInput = item.price.roundToLong().toString()
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBeingEdited) LightPink else Color.White
                    ),
                    border = BorderStroke(
                        width = if (isBeingEdited) 1.2.dp else 0.8.dp,
                        color = if (isBeingEdited) Maroon else BorderPink
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = formatRupiah(item.price.roundToLong()),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Maroon
                            )
                        }

                        IconButton(
                            onClick = {
                                editingItemId = item.id
                                itemNameInput = item.name
                                itemPriceInput = item.price.roundToLong().toString()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit ${item.name}",
                                tint = TextGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0xFFFCE8EC), CircleShape)
                                .clickable {
                                    if (editingItemId == item.id) {
                                        editingItemId = null
                                        itemNameInput = ""
                                        itemPriceInput = ""
                                    }
                                    onRemoveItem(item.id)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus ${item.name}",
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Baris Subtotal
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = LightPink)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Subtotal",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = formatRupiah(subtotal.roundToLong()),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Maroon
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Tombol Lanjut ke Split (Handoff ke modul Diah)
        Button(
            onClick = onContinueToSplit,
            enabled = items.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Maroon,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFD8CBD3),
                disabledContentColor = Color.White
            )
        ) {
            Text(
                text = "Lanjut ke Split",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}