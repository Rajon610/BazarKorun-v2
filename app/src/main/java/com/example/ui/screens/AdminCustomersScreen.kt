package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Order
import com.example.data.model.UserProfile
import com.example.data.model.resolveReferralCode
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCustomersTab(
    users: List<UserProfile>,
    orders: List<Order>,
    isBusy: Boolean,
    onOpenCustomerThread: (String) -> Unit,
    onMarkCustomerSeen: (String, Boolean) -> Unit,
    onCreateCustomer: (name: String, phone: String, email: String, deliveryArea: String, addressNote: String, onDone: () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateCustomer: (userId: String, name: String, phone: String, email: String, addressNote: String, deliveryArea: String) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("all") }
    var showAddCustomerDialog by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<UserProfile?>(null) }
    var deletingCustomer by remember { mutableStateOf<UserProfile?>(null) }

    val orderCountByUser = remember(orders) {
        orders.groupingBy { it.userId }.eachCount()
    }

    val referralCountByCode = remember(users) {
        users.mapNotNull { it.referredByCode.trim().uppercase().takeIf { c -> c.isNotBlank() } }
            .groupingBy { it }
            .eachCount()
    }

    val filteredUsers = remember(users, query, filterMode) {
        val clean = query.trim().lowercase()
        users.filter { user ->
            val matchesQuery = clean.isEmpty() ||
                user.name.lowercase().contains(clean) ||
                user.phone.lowercase().contains(clean) ||
                user.email.lowercase().contains(clean) ||
                user.deliveryArea.lowercase().contains(clean) ||
                user.addressNote.lowercase().contains(clean) ||
                user.referralCode.lowercase().contains(clean) ||
                user.referredByCode.lowercase().contains(clean)

            val matchesFilter = when (filterMode) {
                "unseen" -> !user.seenByAdmin
                "has_address" -> user.deliveryArea.isNotBlank() || user.addressNote.isNotBlank()
                "has_referral" -> user.referredByCode.isNotBlank() || user.referralCount > 0L
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    val withAddressCount = remember(users) {
        users.count { it.deliveryArea.isNotBlank() || it.addressNote.isNotBlank() }
    }
    val withPhoneCount = remember(users) {
        users.count { it.phone.isNotBlank() }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_customers_tab")
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "গ্রাহক তালিকা (${users.size} জন)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { showAddCustomerDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("admin_add_customer_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("নতুন গ্রাহক")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CustomerSummaryChip(
                        label = "মোট গ্রাহক",
                        value = "${users.size} জন",
                        modifier = Modifier.weight(1f)
                    )
                    CustomerSummaryChip(
                        label = "ঠিকানা যুক্ত",
                        value = "$withAddressCount জন",
                        modifier = Modifier.weight(1f)
                    )
                    CustomerSummaryChip(
                        label = "মোবাইল যুক্ত",
                        value = "$withPhoneCount জন",
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("নাম, মোবাইল, ইমেইল, ঠিকানা বা রেফার কোড...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_customers_search")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "all" to "সব (${users.size})",
                        "unseen" to "নতুন (${users.count { !it.seenByAdmin }})",
                        "has_address" to "ঠিকানা যুক্ত",
                        "has_referral" to "রেফারেল যুক্ত"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = filterMode == key,
                            onClick = { filterMode = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = if (users.isEmpty()) "এখনো কোনো গ্রাহক যুক্ত হননি" else "কোনো গ্রাহক পাওয়া যায়নি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "যেকোনো গ্রাহক অর্ডার করলে বা তথ্য সংরক্ষণ করলে তার বিবরণ এখানে দেখাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { user ->
                val uid = user.userId.ifBlank { user.id }
                val totalOrders = orderCountByUser[uid] ?: 0
                val signedUpDate = remember(user.createdAt) {
                    user.createdAt?.toDate()?.let { date ->
                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(date)
                    } ?: "সদ্য যুক্ত"
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_customer_card_$uid")
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(
                                    text = user.name.take(1).ifBlank { "গ" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.name.ifBlank { "নামহীন গ্রাহক" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "যুক্ত: $signedUpDate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = "$totalOrders অর্ডার",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (user.seenByAdmin) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    }
                                ) {
                                    Text(
                                        text = if (user.seenByAdmin) "Seen" else "নতুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (user.seenByAdmin) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        },
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        if (user.email.isNotBlank()) {
                            CustomerInfoLine(
                                icon = Icons.Rounded.Email,
                                text = user.email
                            )
                        }

                        CustomerInfoLine(
                            icon = Icons.Rounded.Phone,
                            text = user.phone.ifBlank { "মোবাইল নাম্বার যুক্ত করা হয়নি" },
                            muted = user.phone.isBlank()
                        )

                        val fullAddress = listOf(user.addressNote, user.deliveryArea)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                        CustomerInfoLine(
                            icon = Icons.Rounded.LocationOn,
                            text = fullAddress.ifBlank { "ঠিকানা যুক্ত করা হয়নি" },
                            muted = fullAddress.isBlank()
                        )

                        val myCode = resolveReferralCode(uid, user.referralCode)
                        val refCount = maxOf(user.referralCount.toInt(), referralCountByCode[myCode] ?: 0)
                        val refSummary = buildString {
                            append("রেফার কোড: $myCode")
                            if (refCount > 0) append(" • $refCount জন জয়েন করেছে")
                            if (user.referredByCode.isNotBlank()) append(" • রেফার্ড: ${user.referredByCode}")
                        }
                        CustomerInfoLine(
                            icon = Icons.Rounded.CardGiftcard,
                            text = refSummary,
                            muted = refCount == 0 && user.referredByCode.isBlank()
                        )

                        if (uid.isNotBlank()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenCustomerThread(uid) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("admin_message_customer_$uid")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("মেসেজ", maxLines = 1)
                                }

                                IconButton(
                                    onClick = { onMarkCustomerSeen(uid, !user.seenByAdmin) },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("admin_seen_customer_$uid")
                                ) {
                                    Icon(
                                        imageVector = if (user.seenByAdmin) Icons.Rounded.DoneAll else Icons.Rounded.MarkEmailUnread,
                                        contentDescription = if (user.seenByAdmin) "Unseen করুন" else "Seen মার্ক করুন",
                                        tint = if (user.seenByAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                    )
                                }

                                IconButton(
                                    onClick = { editingCustomer = user },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("admin_edit_customer_$uid")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "গ্রাহকের তথ্য এডিট",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(
                                    onClick = { deletingCustomer = user },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("admin_delete_customer_$uid")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "গ্রাহক ডিলিট",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomerDialog) {
        var newName by remember { mutableStateOf("") }
        var newPhone by remember { mutableStateOf("") }
        var newEmail by remember { mutableStateOf("") }
        var newArea by remember { mutableStateOf("") }
        var newAddress by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddCustomerDialog = false },
            title = { Text("নতুন গ্রাহক যোগ করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("নাম *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPhone,
                        onValueChange = { newPhone = it },
                        label = { Text("মোবাইল নাম্বার *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newEmail,
                        onValueChange = { newEmail = it },
                        label = { Text("ইমেইল (ঐচ্ছিক)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newArea,
                        onValueChange = { newArea = it },
                        label = { Text("এলাকা (যেমন: পল্লী বিদ্যুৎ)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newAddress,
                        onValueChange = { newAddress = it },
                        label = { Text("বিস্তারিত ঠিকানা") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateCustomer(
                            newName.trim(),
                            newPhone.trim(),
                            newEmail.trim(),
                            newArea.trim(),
                            newAddress.trim()
                        ) {
                            showAddCustomerDialog = false
                        }
                    },
                    enabled = !isBusy && newName.trim().isNotEmpty() && newPhone.trim().isNotEmpty()
                ) {
                    Text("যোগ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCustomerDialog = false }) { Text("বাতিল") }
            }
        )
    }

    val customerToEdit = editingCustomer
    if (customerToEdit != null) {
        val uid = customerToEdit.userId.ifBlank { customerToEdit.id }
        var editName by remember(uid) { mutableStateOf(customerToEdit.name) }
        var editPhone by remember(uid) { mutableStateOf(customerToEdit.phone) }
        var editEmail by remember(uid) { mutableStateOf(customerToEdit.email) }
        var editArea by remember(uid) { mutableStateOf(customerToEdit.deliveryArea) }
        var editAddress by remember(uid) { mutableStateOf(customerToEdit.addressNote) }

        AlertDialog(
            onDismissRequest = { editingCustomer = null },
            title = { Text("গ্রাহকের তথ্য এডিট করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("নাম") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("মোবাইল নাম্বার") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = { Text("ইমেইল (ঐচ্ছিক)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editArea,
                        onValueChange = { editArea = it },
                        label = { Text("এলাকা (Delivery Area)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editAddress,
                        onValueChange = { editAddress = it },
                        label = { Text("ঠিকানা") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateCustomer(uid, editName.trim(), editPhone.trim(), editEmail.trim(), editAddress.trim(), editArea.trim())
                        editingCustomer = null
                    },
                    enabled = !isBusy
                ) {
                    Text("আপডেট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCustomer = null }) { Text("বাতিল") }
            }
        )
    }

    val customerToDelete = deletingCustomer
    if (customerToDelete != null) {
        val uid = customerToDelete.userId.ifBlank { customerToDelete.id }
        AlertDialog(
            onDismissRequest = { deletingCustomer = null },
            title = { Text("গ্রাহকের তথ্য ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "${customerToDelete.name.ifBlank { "এই গ্রাহক" }}-এর প্রোফাইল তালিকা থেকে স্থায়ীভাবে মুছে ফেলা হবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCustomer(uid)
                        deletingCustomer = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCustomer = null }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun CustomerSummaryChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CustomerInfoLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    muted: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (muted) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface
        )
    }
}
