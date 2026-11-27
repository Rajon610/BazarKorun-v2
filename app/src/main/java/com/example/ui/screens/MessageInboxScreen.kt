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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.core.content.ContextCompat
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.MessageType
import com.example.data.model.SenderRole
import com.example.data.model.SignUpDraft
import com.example.ui.components.CustomerSignUpCard
import com.example.util.MediaHelper
import com.example.util.VoiceNoteRecorder
import kotlinx.coroutines.launch

@Composable
fun CustomerInboxScreen(
    isAuthenticated: Boolean,
    messages: List<ChatMessage>,
    onSendMessage: (MessageType, String, String?, String?, String?) -> Unit,
    onMarkRead: () -> Unit,
    onSignUpSubmit: (SignUpDraft) -> Unit,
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
            CustomerSignUpCard(
                title = "অ্যাডমিন সাপোর্ট ইনবক্স",
                subtitle = "মেসেজ, ছবি বা ভয়েস পাঠাতে সাইন ইন করুন",
                onSignUpSubmit = onSignUpSubmit,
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
        headerTitle = "বাজার করুন — অ্যাডমিন সাপোর্ট",
        headerSubtitle = "টেক্সট, ছবি, ভিডিও ও অডিও পাঠাতে পারবেন",
        viewerRole = SenderRole.CUSTOMER,
        messages = messages,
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
    onSelectThread: (String?) -> Unit,
    onSendMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeThread = remember(threads, selectedThreadId) {
        threads.firstOrNull { it.id == selectedThreadId }
    }

    if (activeThread != null) {
        BackHandler { onSelectThread(null) }
        ChatConversationPane(
            headerTitle = activeThread.customerName.ifBlank { "কাস্টমার" },
            headerSubtitle = activeThread.customerPhone.ifBlank { "সরাসরি ইনবক্স" },
            viewerRole = SenderRole.ADMIN,
            messages = messages,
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
                Text(
                    text = "কাস্টমার ইনবক্স (${threads.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "নতুন মেসেজ আসলে সাথে সাথে নোটিফিকেশন পাবেন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (threads.isEmpty()) {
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
                            Text("এখনো কোনো কাস্টমার মেসেজ আসেনি", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            } else {
                items(threads, key = { it.id }) { thread ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectThread(thread.id) }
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
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = thread.lastMessageText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (thread.unreadByAdmin > 0L) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White
                                ) {
                                    Text("${thread.unreadByAdmin}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatConversationPane(
    headerTitle: String,
    headerSubtitle: String,
    viewerRole: SenderRole,
    messages: List<ChatMessage>,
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
    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var activePlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var previewVideoUri by remember { mutableStateOf<String?>(null) }

    val voiceRecorder = remember(context) { VoiceNoteRecorder(context) }

    DisposableEffect(Unit) {
        onDispose {
            voiceRecorder.stopAndRelease()
            activePlayer?.release()
            activePlayer = null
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
                    onSendMessage(MessageType.IMAGE, inputText.trim(), base64, null, "ছবি")
                    inputText = ""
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
            onSendMessage(
                MessageType.VIDEO,
                inputText.trim().ifEmpty { "ভিডিও মেসেজ" },
                null,
                uri.toString(),
                "ভিডিও ক্লিপ"
            )
            inputText = ""
        }
    }

    val audioFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val base64 = MediaHelper.readAudioToBase64(context, uri)
                if (base64 != null) {
                    onSendMessage(MessageType.AUDIO, "", base64, uri.toString(), "অডিও ফাইল")
                } else {
                    onSendMessage(MessageType.AUDIO, "", null, uri.toString(), "অডিও ফাইল")
                }
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (voiceRecorder.startRecording()) {
                isRecording = true
                onShowMessage("ভয়েস রেকর্ড হচ্ছে... থামাতে আবার ট্যাপ করুন")
            } else {
                onShowMessage("রেকর্ডিং শুরু করা যায়নি")
            }
        } else {
            onShowMessage("ভয়েস মেসেজ পাঠাতে মাইক্রোফোন অনুমতি দিন বা অডিও ফাইল বাছুন")
            audioFilePicker.launch(arrayOf("audio/*"))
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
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
                            modifier = Modifier.widthIn(max = 290.dp)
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
                                                contentDescription = "ছবি মেসেজ",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(170.dp)
                                                    .clip(RoundedCornerShape(12.dp))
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
                    }
                }
            }
        }

        // Composer Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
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
                            if (isRecording) {
                                val result = voiceRecorder.stopRecording()
                                isRecording = false
                                if (result != null) {
                                    val (file, sec) = result
                                    scope.launch {
                                        val b64 = MediaHelper.fileToBase64(file)
                                        onSendMessage(
                                            MessageType.AUDIO,
                                            "",
                                            b64,
                                            Uri.fromFile(file).toString(),
                                            "ভয়েস (${sec}s)"
                                        )
                                    }
                                }
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    if (voiceRecorder.startRecording()) {
                                        isRecording = true
                                        onShowMessage("ভয়েস রেকর্ড হচ্ছে...")
                                    }
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_record_voice")
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isRecording) "রেকর্ড থামান" else "ভয়েস রেকর্ড করুন",
                            tint = if (isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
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
