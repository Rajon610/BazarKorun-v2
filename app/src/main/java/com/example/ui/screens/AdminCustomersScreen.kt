package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import com.example.ui.components.FullScreenEditPage
import com.example.ui.components.PremiumCategoryChip
import com.example.ui.components.PremiumEmptyState
import com.example.ui.components.PremiumSearchField
import com.example.ui.components.PremiumSectionHeader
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
    var selectedCustomerDetail by remember { mutableStateOf<UserProfile?>(null) }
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
                    PremiumSectionHeader(
                        title = "গ্রাহক তালিকা",
                        subtitle = "${users.size} জন গ্রাহক",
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

                PremiumSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "নাম, মোবাইল, ইমেইল, ঠিকানা বা রেফার কোড...",
                    testTagValue = "admin_customers_search"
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
                        PremiumCategoryChip(
                            selected = filterMode == key,
                            label = label,
                            onClick = { filterMode = key }
                        )
                    }
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                PremiumEmptyState(
                    icon = Icons.Rounded.Group,
                    title = if (users.isEmpty()) "এখনো কোনো গ্রাহক যুক্ত হননি" else "কোনো গ্রাহক পাওয়া যায়নি",
                    description = "যেকোনো গ্রাহক অর্ডার করলে বা তথ্য সংরক্ষণ করলে তার বিবরণ এখানে দেখাবে।"
                )
            }
        } else {
            items(filteredUsers, key = { it.userId.ifBlank { it.id } }) { user ->
                val uid = user.userId.ifBlank { user.id }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedCustomerDetail = user }
                        .testTag("admin_customer_card_$uid")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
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
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = user.name.ifBlank { "নামহীন গ্রাহক" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = user.phone.ifBlank { "—" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!user.seenByAdmin) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "নতুন",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        // সারিতেই চোখে পড়ে এমন এডিট + ডিলিট (#৩৭)।
                        IconButton(
                            onClick = { editingCustomer = user },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "এডিট",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { deletingCustomer = user },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "ডিলিট",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "বিস্তারিত দেখুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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

        // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
        FullScreenEditPage(
            title = "নতুন গ্রাহক যোগ করুন",
            onBack = { showAddCustomerDialog = false },
            saveLabel = "যোগ করুন",
            saveEnabled = !isBusy && newName.trim().isNotEmpty() && newPhone.trim().isNotEmpty(),
            isBusy = isBusy,
            onSave = {
                onCreateCustomer(
                    newName.trim(),
                    newPhone.trim(),
                    newEmail.trim(),
                    newArea.trim(),
                    newAddress.trim()
                ) {
                    showAddCustomerDialog = false
                }
            }
        ) {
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
    }

    val customerToEdit = editingCustomer
    if (customerToEdit != null) {
        val uid = customerToEdit.userId.ifBlank { customerToEdit.id }
        var editName by remember(uid) { mutableStateOf(customerToEdit.name) }
        var editPhone by remember(uid) { mutableStateOf(customerToEdit.phone) }
        var editEmail by remember(uid) { mutableStateOf(customerToEdit.email) }
        var editArea by remember(uid) { mutableStateOf(customerToEdit.deliveryArea) }
        var editAddress by remember(uid) { mutableStateOf(customerToEdit.addressNote) }

        // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
        FullScreenEditPage(
            title = "গ্রাহকের তথ্য এডিট করুন",
            onBack = { editingCustomer = null },
            saveLabel = "আপডেট করুন",
            saveEnabled = !isBusy,
            isBusy = isBusy,
            onSave = {
                onUpdateCustomer(uid, editName.trim(), editPhone.trim(), editEmail.trim(), editAddress.trim(), editArea.trim())
                editingCustomer = null
            }
        ) {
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

    val detailUser = selectedCustomerDetail
    if (detailUser != null) {
        val uid = detailUser.userId.ifBlank { detailUser.id }
        val totalOrders = orderCountByUser[uid] ?: 0
        val signedUpDate = detailUser.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(date)
        } ?: "সদ্য যুক্ত"
        val fullAddress = listOf(detailUser.addressNote, detailUser.deliveryArea)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        val myCode = resolveReferralCode(uid, detailUser.referralCode)
        val refCount = maxOf(detailUser.referralCount.toInt(), referralCountByCode[myCode] ?: 0)
        val refSummary = buildString {
            append("রেফার কোড: $myCode")
            if (refCount > 0) append(" • $refCount জন জয়েন করেছে")
            if (detailUser.referredByCode.isNotBlank()) append(" • রেফার্ড: ${detailUser.referredByCode}")
        }
        // বিস্তারিত পেজ (#৩১) — পপ-আপ নয়, আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
        FullScreenEditPage(
            title = detailUser.name.ifBlank { "নামহীন গ্রাহক" },
            onBack = { selectedCustomerDetail = null },
            saveLabel = "এডিট করুন",
            cancelLabel = "বন্ধ করুন",
            saveEnabled = !isBusy,
            onSave = {
                selectedCustomerDetail = null
                editingCustomer = detailUser
            }
        ) {
                    Text(
                        text = "যুক্ত: $signedUpDate • $totalOrders অর্ডার • ${if (detailUser.seenByAdmin) "Seen" else "নতুন"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (detailUser.email.isNotBlank()) {
                        CustomerInfoLine(icon = Icons.Rounded.Email, text = detailUser.email)
                    }
                    CustomerInfoLine(
                        icon = Icons.Rounded.Phone,
                        text = detailUser.phone.ifBlank { "মোবাইল নাম্বার যুক্ত করা হয়নি" },
                        muted = detailUser.phone.isBlank()
                    )
                    CustomerInfoLine(
                        icon = Icons.Rounded.LocationOn,
                        text = fullAddress.ifBlank { "ঠিকানা যুক্ত করা হয়নি" },
                        muted = fullAddress.isBlank()
                    )
                    CustomerInfoLine(
                        icon = Icons.Rounded.CardGiftcard,
                        text = refSummary,
                        muted = refCount == 0 && detailUser.referredByCode.isBlank()
                    )
                    if (uid.isNotBlank()) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedCustomerDetail = null
                                    onOpenCustomerThread(uid)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("মেসেজ", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onMarkCustomerSeen(uid, !detailUser.seenByAdmin) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (detailUser.seenByAdmin) Icons.Rounded.DoneAll else Icons.Rounded.MarkEmailUnread,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (detailUser.seenByAdmin) "Unseen" else "Seen", maxLines = 1)
                            }
                        }
                        TextButton(
                            onClick = {
                                selectedCustomerDetail = null
                                deletingCustomer = detailUser
                            }
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("গ্রাহক ডিলিট করুন", color = MaterialTheme.colorScheme.error)
                        }
                    }
        }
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
