package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.MessageType
import com.example.data.model.SenderRole
import com.example.ui.components.FullScreenEditPage
import com.example.ui.components.InboxGoogleAccessCard
import com.example.ui.theme.BinanceCharcoal
import com.example.ui.theme.BinanceObsidian
import com.example.ui.theme.BinanceTextPrimary
import com.example.ui.theme.VoiceRecordCrimson
import com.example.util.AppSectionCopy
import com.example.util.MediaHelper
import com.example.util.VoiceNoteRecorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private sealed interface PendingChatMedia {
    data class ImageDraft(val base64: String, val caption: String) : PendingChatMedia
    data class VideoDraft(val uri: String, val name: String, val caption: String) : PendingChatMedia
    data class AudioDraft(val base64: String?, val uri: String?, val name: String) : PendingChatMedia
}

@Composable
fun CustomerInboxScreen(
    isAuthenticated: Boolean,
    messages: List<ChatMessage>,
    sectionCopy: AppSectionCopy = AppSectionCopy(),
    onSendMessage: (MessageType, String, String?, String?, String?) -> Unit,
    onMarkRead: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isAuthenticated) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            InboxGoogleAccessCard(
                onAuthSuccess = onAuthSuccess,
                onAuthError = onAuthError
            )
        }
        return
    }

    LaunchedEffect(messages.size) {
        onMarkRead()
    }

    ChatConversationPane(
        headerTitle = sectionCopy.messagesTitle.ifBlank { "বাজার করুন — সাপোর্ট" },
        headerSubtitle = sectionCopy.messagesSubtitle.ifBlank { "টেক্সট, ছবি, ভিডিও ও অডিও পাঠাতে পারবেন" },
        viewerRole = SenderRole.CUSTOMER,
        messages = messages,
        isThreadUnreadByAdmin = false,
        onToggleThreadSeen = null,
        onDeleteMessage = null,
        onBackClick = null,
        onSendMessage = onSendMessage,
        onShowMessage = onShowMessage,
        modifier = modifier
    )
}

@Composable
fun AdminThreadsInboxScreen(
    threads: List<ChatThread>,
    selectedThreadId: String?,
    messages: List<ChatMessage>,
    isBusy: Boolean = false,
    onSelectThread: (String?) -> Unit,
    onSetThreadSeen: (String, Boolean) -> Unit,
    onCreateOrUpdateThread: (existingThreadId: String?, customerName: String, customerPhone: String, initialMessageText: String) -> Unit = { _, _, _, _ -> },
    onDeleteThread: (String) -> Unit = {},
    onDeleteMessage: (String, String) -> Unit,
    onSendMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeThread = remember(threads, selectedThreadId) {
        threads.firstOrNull { it.id == selectedThreadId }
    }
    var searchQuery by remember { mutableStateOf("") }
    var editingThread by remember { mutableStateOf<ChatThread?>(null) }
    var showCreateThreadDialog by remember { mutableStateOf(false) }
    var deletingThread by remember { mutableStateOf<ChatThread?>(null) }
    var detailThread by remember { mutableStateOf<ChatThread?>(null) }

    val filteredThreads = remember(threads, searchQuery) {
        val clean = searchQuery.trim().lowercase()
        if (clean.isEmpty()) threads
        else threads.filter {
            it.customerName.lowercase().contains(clean) ||
                it.customerPhone.lowercase().contains(clean) ||
                it.lastMessageText.lowercase().contains(clean) ||
                it.id.lowercase().contains(clean)
        }
    }

    if (activeThread != null) {
        BackHandler { onSelectThread(null) }
        val isUnread = activeThread.unreadByAdmin > 0L
        ChatConversationPane(
            headerTitle = activeThread.customerName.ifBlank { "কাস্টমার" },
            headerSubtitle = activeThread.customerPhone.ifBlank { "সরাসরি ইনবক্স" },
            viewerRole = SenderRole.ADMIN,
            messages = messages,
            isThreadUnreadByAdmin = isUnread,
            onToggleThreadSeen = { onSetThreadSeen(activeThread.id, isUnread) },
            onDeleteMessage = { msgId -> onDeleteMessage(activeThread.id, msgId) },
            onBackClick = { onSelectThread(null) },
            onSendMessage = { type, text, base64, uri, name ->
                onSendMessage(
                    activeThread.id,
                    activeThread.customerName,
                    activeThread.customerPhone,
                    type,
                    text,
                    base64,
                    uri,
                    name
                )
            },
            onShowMessage = onShowMessage,
            modifier = modifier
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = modifier.fillMaxSize()
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "কাস্টমার ইনবক্স (${threads.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "সার্চ করুন, নতুন মেসেজ পাঠান অথবা থ্রেড এডিট/ডিলিট করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                editingThread = null
                                showCreateThreadDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("admin_add_thread_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নতুন মেসেজ")
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("নাম, মোবাইল বা মেসেজ লিখে খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_threads_search")
                    )
                }
            }

            if (filteredThreads.isEmpty()) {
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
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (threads.isEmpty()) "এখনো কোনো কাস্টমার মেসেজ আসেনি" else "কোনো মেসেজ পাওয়া যায়নি",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            } else {
                items(filteredThreads, key = { it.id }) { thread ->
                    val hasUnread = thread.unreadByAdmin > 0L
                    // এক লাইনের কমপ্যাক্ট রো (১২): ট্যাপ করলে বিস্তারিত
                    // ডায়ালগ খুলবে, সব অ্যাকশন সেখানেই থাকবে।
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { detailThread = thread }
                            .testTag("admin_thread_${thread.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(
                                    text = thread.customerName.take(1).ifBlank { "ক" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = thread.customerName.ifBlank { "কাস্টমার" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = thread.lastMessageText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (hasUnread) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White
                                ) {
                                    Text("${thread.unreadByAdmin}")
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "Seen",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            // সারিতেই চোখে পড়ে এমন এডিট + ডিলিট (#৩৭)।
                            IconButton(
                                onClick = {
                                    editingThread = thread
                                    showCreateThreadDialog = true
                                },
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
                                onClick = { deletingThread = thread },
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
                                imageVector = Icons.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // থ্রেডের বিস্তারিত (১২): রো-তে ট্যাপ করলে খুলবে; সব অ্যাকশন এখানে।
    val threadDetail = detailThread
    if (threadDetail != null) {
        val detailHasUnread = threadDetail.unreadByAdmin > 0L
        // বিস্তারিত পেজ (#৩১) — পপ-আপ নয়, আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
        FullScreenEditPage(
            title = threadDetail.customerName.ifBlank { "কাস্টমার" },
            onBack = { detailThread = null },
            saveLabel = "মেসেজ খুলুন",
            cancelLabel = "বন্ধ করুন",
            onSave = {
                detailThread = null
                onSelectThread(threadDetail.id)
            }
        ) {
                    if (threadDetail.customerPhone.isNotBlank()) {
                        Text(
                            text = "মোবাইল: ${threadDetail.customerPhone}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = if (detailHasUnread) "অপঠিত মেসেজ: ${threadDetail.unreadByAdmin}টি" else "সব মেসেজ দেখা হয়েছে (Seen)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (detailHasUnread) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (threadDetail.lastMessageText.isNotBlank()) {
                        Text(
                            text = "শেষ মেসেজ: ${threadDetail.lastMessageText}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSetThreadSeen(threadDetail.id, detailHasUnread)
                                detailThread = threadDetail.copy(
                                    unreadByAdmin = if (detailHasUnread) 0L else 1L
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (detailHasUnread) Icons.Rounded.DoneAll else Icons.Rounded.MarkChatUnread,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (detailHasUnread) "Seen করুন" else "Unseen করুন")
                        }
                        OutlinedButton(
                            onClick = {
                                editingThread = threadDetail
                                detailThread = null
                                showCreateThreadDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("এডিট")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            deletingThread = threadDetail
                            detailThread = null
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("থ্রেড ডিলিট")
                    }
        }
    }

    if (showCreateThreadDialog) {
        val target = editingThread
        var nameText by remember(target?.id) { mutableStateOf(target?.customerName ?: "") }
        var phoneText by remember(target?.id) { mutableStateOf(target?.customerPhone ?: "") }
        var initialMsgText by remember(target?.id) { mutableStateOf(if (target == null) "" else target.lastMessageText) }

        // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
        FullScreenEditPage(
            title = if (target == null) "নতুন কাস্টমার মেসেজ শুরু করুন" else "মেসেজ থ্রেড এডিট করুন",
            onBack = {
                showCreateThreadDialog = false
                editingThread = null
            },
            saveLabel = if (target == null) "তৈরি ও পাঠান" else "আপডেট করুন",
            saveEnabled = !isBusy,
            isBusy = isBusy,
            onSave = {
                if (nameText.isBlank()) {
                    onShowMessage("কাস্টমারের নাম লিখুন")
                } else {
                    onCreateOrUpdateThread(
                        target?.id,
                        nameText.trim(),
                        phoneText.trim(),
                        initialMsgText.trim()
                    )
                    showCreateThreadDialog = false
                    editingThread = null
                }
            }
        ) {
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text("কাস্টমারের নাম *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneText,
                        onValueChange = { phoneText = it },
                        label = { Text("মোবাইল নাম্বার (ঐচ্ছিক)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = initialMsgText,
                        onValueChange = { initialMsgText = it },
                        label = { Text(if (target == null) "প্রথম মেসেজ / বার্তা" else "বার্তার সারসংক্ষেপ") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
        }
    }

    val threadToDelete = deletingThread
    if (threadToDelete != null) {
        AlertDialog(
            onDismissRequest = { deletingThread = null },
            title = { Text("মেসেজ থ্রেড ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("${threadToDelete.customerName.ifBlank { "এই কাস্টমার" }}-এর থ্রেড ও সব মেসেজ স্থায়ীভাবে মুছে যাবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteThread(threadToDelete.id)
                        deletingThread = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingThread = null }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun ChatConversationPane(
    headerTitle: String,
    headerSubtitle: String,
    viewerRole: SenderRole,
    messages: List<ChatMessage>,
    isThreadUnreadByAdmin: Boolean,
    onToggleThreadSeen: (() -> Unit)?,
    onDeleteMessage: ((String) -> Unit)?,
    onBackClick: (() -> Unit)?,
    onSendMessage: (MessageType, String, String?, String?, String?) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSec by remember { mutableIntStateOf(0) }
    var recordingTick by remember { mutableIntStateOf(0) }
    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var previewVideoUri by remember { mutableStateOf<String?>(null) }
    var previewFullImageBase64 by remember { mutableStateOf<String?>(null) }
    var pendingMediaDraft by remember { mutableStateOf<PendingChatMedia?>(null) }
    var messagePendingDelete by remember { mutableStateOf<ChatMessage?>(null) }

    val voiceRecorder = remember(context) { VoiceNoteRecorder(context) }

    DisposableEffect(Unit) {
        onDispose {
            voiceRecorder.stopAndRelease()
            activePlayer?.release()
            activePlayer = null
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSec = 0
            val start = System.currentTimeMillis()
            while (isRecording) {
                recordingSec = ((System.currentTimeMillis() - start) / 1000L).toInt()
                recordingTick++
                delay(180L)
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val base64 = MediaHelper.compressImageToBase64(context, uri)
                if (base64 != null) {
                    pendingMediaDraft = PendingChatMedia.ImageDraft(
                        base64 = base64,
                        caption = inputText.trim()
                    )
                } else {
                    onShowMessage("ছবি প্রসেস করা যায়নি, ছোট সাইজের ছবি দিন")
                }
            }
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingMediaDraft = PendingChatMedia.VideoDraft(
                uri = uri.toString(),
                name = "ভিডিও ক্লিপ",
                caption = inputText.trim().ifEmpty { "ভিডিও মেসেজ" }
            )
        }
    }

    val audioFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val base64 = MediaHelper.readAudioToBase64(context, uri)
                pendingMediaDraft = PendingChatMedia.AudioDraft(
                    base64 = base64,
                    uri = uri.toString(),
                    name = "অডিও ফাইল"
                )
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (voiceRecorder.startRecording()) {
                isRecording = true
            } else {
                onShowMessage("রেকর্ডিং শুরু করা যায়নি")
            }
        } else {
            onShowMessage("ভয়েস মেসেজ পাঠাতে মাইক্রোফোন অনুমতি দিন বা অডিও ফাইল বাছুন")
            audioFilePicker.launch(arrayOf("audio/*"))
        }
    }

    // Full-screen Image Preview Dialog
    val fullBmp = remember(previewFullImageBase64) {
        MediaHelper.decodeBase64ToBitmap(previewFullImageBase64)
    }
    if (fullBmp != null) {
        Dialog(
            onDismissRequest = { previewFullImageBase64 = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
            ) {
                Image(
                    bitmap = fullBmp.asImageBitmap(),
                    contentDescription = "ছবি বড় করে দেখুন",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
                IconButton(
                    onClick = { previewFullImageBase64 = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("close_fullscreen_image_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "বন্ধ করুন",
                        tint = Color.White
                    )
                }
            }
        }
    }

    if (previewVideoUri != null) {
        Dialog(onDismissRequest = { previewVideoUri = null }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.parse(previewVideoUri))
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                start()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    TextButton(
                        onClick = { previewVideoUri = null },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("বন্ধ করুন")
                    }
                }
            }
        }
    }

    // Confirmation Dialog before sending Media (Image / Video / Voice / Audio)
    val draft = pendingMediaDraft
    if (draft != null) {
        var previewAudioPlaying by remember(draft) { mutableStateOf(false) }
        var previewPlayer by remember(draft) { mutableStateOf<MediaPlayer?>(null) }

        DisposableEffect(draft) {
            onDispose {
                previewPlayer?.release()
                previewPlayer = null
            }
        }

        AlertDialog(
            onDismissRequest = {
                previewPlayer?.release()
                pendingMediaDraft = null
            },
            title = { Text("পাঠানোর আগে নিশ্চিত করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (draft) {
                        is PendingChatMedia.ImageDraft -> {
                            val bmp = remember(draft.base64) { MediaHelper.decodeBase64ToBitmap(draft.base64) }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "নির্বাচিত ছবি প্রিভিউ",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                            }
                            Text("আপনি কি এই ছবিটি পাঠাতে চান?")
                        }

                        is PendingChatMedia.VideoDraft -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(draft.name, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text("আপনি কি এই ভিডিও ক্লিপটি পাঠাতে চান?")
                        }

                        is PendingChatMedia.AudioDraft -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clickable {
                                            if (previewAudioPlaying) {
                                                previewPlayer?.release()
                                                previewPlayer = null
                                                previewAudioPlaying = false
                                            } else {
                                                previewPlayer?.release()
                                                previewAudioPlaying = true
                                                previewPlayer = MediaHelper.playBase64Audio(
                                                    context = context,
                                                    base64 = draft.base64,
                                                    fallbackUri = draft.uri,
                                                    onComplete = {
                                                        previewAudioPlaying = false
                                                        previewPlayer = null
                                                    }
                                                )
                                            }
                                        }
                                        .padding(14.dp)
                                ) {
                                    Icon(
                                        imageVector = if (previewAudioPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = "শুনে দেখুন",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(draft.name, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (previewAudioPlaying) "বাজছে... থামাতে ট্যাপ করুন" else "পাঠানোর আগে শুনে দেখতে ট্যাপ করুন",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text("আপনি কি এই ভয়েস/অডিও বার্তাটি পাঠাতে চান?")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        previewPlayer?.release()
                        previewPlayer = null
                        when (draft) {
                            is PendingChatMedia.ImageDraft -> {
                                onSendMessage(MessageType.IMAGE, draft.caption, draft.base64, null, "ছবি")
                                inputText = ""
                            }
                            is PendingChatMedia.VideoDraft -> {
                                onSendMessage(MessageType.VIDEO, draft.caption, null, draft.uri, draft.name)
                                inputText = ""
                            }
                            is PendingChatMedia.AudioDraft -> {
                                onSendMessage(MessageType.AUDIO, "", draft.base64, draft.uri, draft.name)
                            }
                        }
                        pendingMediaDraft = null
                    },
                    modifier = Modifier.testTag("confirm_send_media_button")
                ) {
                    Text("পাঠান")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        previewPlayer?.release()
                        previewPlayer = null
                        pendingMediaDraft = null
                    }
                ) {
                    Text("বাতিল")
                }
            }
        )
    }

    val delMsg = messagePendingDelete
    if (delMsg != null && onDeleteMessage != null) {
        AlertDialog(
            onDismissRequest = { messagePendingDelete = null },
            title = { Text("মেসেজ ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("এই মেসেজটি কথোপকথন থেকে মুছে ফেলা হবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMessage(delMsg.id)
                        messagePendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { messagePendingDelete = null }) { Text("বাতিল") }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (onBackClick != null) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পেছনে যান")
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = headerSubtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (viewerRole == SenderRole.ADMIN && onToggleThreadSeen != null) {
                    IconButton(
                        onClick = onToggleThreadSeen,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_toggle_seen_button")
                    ) {
                        Icon(
                            imageVector = if (isThreadUnreadByAdmin) Icons.Rounded.DoneAll else Icons.Rounded.MarkChatUnread,
                            contentDescription = if (isThreadUnreadByAdmin) "Seen মার্ক করুন" else "Unseen করুন",
                            tint = if (isThreadUnreadByAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp)
                    ) {
                        Text(
                            text = "কথোপকথন শুরু করুন — টেক্সট, ছবি, ভিডিও বা অডিও পাঠান",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isMine = SenderRole.fromRaw(msg.senderRole) == viewerRole
                    val msgType = MessageType.fromRaw(msg.messageType)
                    Row(
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isMine && viewerRole == SenderRole.ADMIN && onDeleteMessage != null) {
                            IconButton(
                                onClick = { messagePendingDelete = msg },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("admin_delete_msg_${msg.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "মেসেজ ডিলিট",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.78f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isMine) 18.dp else 4.dp,
                                bottomEnd = if (isMine) 4.dp else 18.dp
                            ),
                            color = if (isMine) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            tonalElevation = 1.dp,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                val textColor = if (isMine) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                                when (msgType) {
                                    MessageType.IMAGE -> {
                                        val bmp = remember(msg.mediaBase64) {
                                            MediaHelper.decodeBase64ToBitmap(msg.mediaBase64)
                                        }
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "ছবি মেসেজ (বড় করতে ট্যাপ করুন)",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(170.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { previewFullImageBase64 = msg.mediaBase64 }
                                            )
                                        }
                                    }

                                    MessageType.VIDEO -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.Black.copy(alpha = 0.16f))
                                                .clickable {
                                                    if (!msg.mediaUri.isNullOrBlank()) {
                                                        previewVideoUri = msg.mediaUri
                                                    } else {
                                                        onShowMessage("ভিডিও লোকাল ডিভাইসে সংরক্ষিত")
                                                    }
                                                }
                                                .padding(10.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.PlayArrow,
                                                contentDescription = "ভিডিও চালান",
                                                tint = textColor
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = msg.mediaName ?: "ভিডিও দেখুন",
                                                color = textColor,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }

                                    MessageType.AUDIO -> {
                                        val isPlaying = playingMsgId == msg.id
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.Black.copy(alpha = 0.14f))
                                                .clickable {
                                                    if (isPlaying) {
                                                        activePlayer?.release()
                                                        activePlayer = null
                                                        playingMsgId = null
                                                    } else {
                                                        activePlayer?.release()
                                                        playingMsgId = msg.id
                                                        activePlayer = MediaHelper.playBase64Audio(
                                                            context = context,
                                                            base64 = msg.mediaBase64,
                                                            fallbackUri = msg.mediaUri,
                                                            onComplete = {
                                                                playingMsgId = null
                                                                activePlayer = null
                                                            }
                                                        )
                                                    }
                                                }
                                                .padding(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                contentDescription = "অডিও চালান",
                                                tint = textColor
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = msg.mediaName ?: "ভয়েস মেসেজ",
                                                color = textColor,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }

                                    MessageType.TEXT -> Unit
                                }

                                if (msg.text.isNotBlank()) {
                                    Text(
                                        text = msg.text,
                                        color = textColor,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        if (!isMine && viewerRole == SenderRole.ADMIN && onDeleteMessage != null) {
                            IconButton(
                                onClick = { messagePendingDelete = msg },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("admin_delete_msg_${msg.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "মেসেজ ডিলিট",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.78f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Composer Bar (with modern Messenger/WhatsApp-style Voice Recording Bar)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isRecording) {
                MessengerVoiceRecordingBar(
                    elapsedSec = recordingSec,
                    tick = recordingTick,
                    onCancel = {
                        voiceRecorder.cancelRecording()
                        isRecording = false
                    },
                    onFinishAndPreview = {
                        val result = voiceRecorder.stopRecording()
                        isRecording = false
                        if (result != null) {
                            val (file, sec) = result
                            scope.launch {
                                val b64 = MediaHelper.fileToBase64(file)
                                pendingMediaDraft = PendingChatMedia.AudioDraft(
                                    base64 = b64,
                                    uri = Uri.fromFile(file).toString(),
                                    name = "ভয়েস (${sec}s)"
                                )
                            }
                        } else {
                            onShowMessage("ভয়েস রেকর্ড সংরক্ষণ করা যায়নি")
                        }
                    }
                )
            } else {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_attach_image")
                        ) {
                            Icon(
                                Icons.Rounded.Image,
                                contentDescription = "ছবি পাঠান",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = {
                                videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_attach_video")
                        ) {
                            Icon(
                                Icons.Rounded.Videocam,
                                contentDescription = "ভিডিও পাঠান",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    if (voiceRecorder.startRecording()) {
                                        isRecording = true
                                    } else {
                                        onShowMessage("রেকর্ডিং শুরু করা যায়নি")
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_record_voice")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "ভয়েস রেকর্ড করুন",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = { audioFilePicker.launch(arrayOf("audio/*")) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("chat_attach_audio_file")
                        ) {
                            Icon(
                                Icons.Rounded.Audiotrack,
                                contentDescription = "অডিও ফাইল বাছুন",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("এসএমএস লিখুন...") },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_text_input")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                val trimmed = inputText.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSendMessage(MessageType.TEXT, trimmed, null, null, null)
                                    inputText = ""
                                }
                            },
                            enabled = inputText.trim().isNotEmpty(),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (inputText.trim().isNotEmpty()) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .testTag("chat_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "পাঠান",
                                tint = if (inputText.trim().isNotEmpty()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessengerVoiceRecordingBar(
    elapsedSec: Int,
    tick: Int,
    onCancel: () -> Unit,
    onFinishAndPreview: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    val timerText = remember(elapsedSec) {
        String.format(Locale.US, "%02d:%02d", elapsedSec / 60, elapsedSec % 60)
    }

    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = BinanceObsidian,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_recording_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            IconButton(
                onClick = onCancel,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(BinanceCharcoal)
                    .testTag("voice_record_cancel_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "রেকর্ডিং বাতিল",
                    tint = VoiceRecordCrimson
                )
            }

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .alpha(dotAlpha)
                    .clip(CircleShape)
                    .background(VoiceRecordCrimson)
            )

            Text(
                text = timerText,
                style = MaterialTheme.typography.titleMedium,
                color = BinanceTextPrimary,
                fontWeight = FontWeight.Bold
            )

            // Animated Waveform Bars
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
            ) {
                for (i in 0 until 16) {
                    val phase = (tick + i * 3) % 8
                    val barDp = when (phase) {
                        0, 7 -> 10.dp
                        1, 6 -> 18.dp
                        2, 5 -> 28.dp
                        else -> 22.dp
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(barDp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(VoiceRecordCrimson.copy(alpha = 0.85f))
                    )
                }
            }

            IconButton(
                onClick = onFinishAndPreview,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .testTag("voice_record_stop_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "রেকর্ডিং সম্পন্ন",
                    tint = Color.White
                )
            }
        }
    }
}
