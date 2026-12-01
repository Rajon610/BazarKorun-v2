package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * স্মার্ট ব্যাক হেডার (#৩১) — সব সাব-পেজ ও এডিট পেজের উপরে একই
 * ব্যাক বাটন: বামে তীর + "ফিরে যান" লেখা, ট্যাপ করলে আগের পেজে ফেরে।
 * সিস্টেম ব্যাক বোতামও একই কাজ করে (BackHandler)।
 */
@Composable
fun SmartBackHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "ফিরে যান",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = "ফিরে যান",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * এডিট পেজের খোলস (#৩১) — কোনো এডিট প্যানেল আর পপ-আপ/মোডাল নয়:
 * পুরো স্ক্রিনজুড়ে পেজ খুলবে, উপরে স্মার্ট ব্যাক বাটন থাকবে, ভিতরের
 * ফর্ম স্ক্রল করা যাবে (স্ক্রলে পেজ বন্ধ হবে না), নিচে বাতিল/সংরক্ষণ
 * বোতাম থাকবে। আগের AlertDialog/ModalBottomSheet এডিটরগুলো এই
 * খোলসে বদলে দেওয়া হয়েছে।
 */
@Composable
fun FullScreenEditPage(
    title: String,
    onBack: () -> Unit,
    saveLabel: String,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    isBusy: Boolean = false,
    cancelLabel: String = "বাতিল",
    saveTestTag: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    BackHandler(onBack = onBack)
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SmartBackHeader(title = title, onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(cancelLabel)
                }
                Button(
                    onClick = onSave,
                    enabled = saveEnabled && !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .then(if (saveTestTag != null) Modifier.testTag(saveTestTag) else Modifier)
                ) {
                    Text(saveLabel, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
