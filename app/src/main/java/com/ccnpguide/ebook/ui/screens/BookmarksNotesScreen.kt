package com.ccnpguide.ebook.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ccnpguide.ebook.data.local.PageNoteEntity
import com.ccnpguide.ebook.model.CcnpCatalog
import com.ccnpguide.ebook.ui.CcnpUiState

@Composable
fun BookmarksNotesScreen(
    uiState: CcnpUiState,
    onOpenPage: (Int) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNotesTab by rememberSaveable { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<PageNoteEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "vault_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Study Vault (Offline)",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Bookmarks and personal exam notes saved locally on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showNotesTab,
                            onClick = { showNotesTab = false },
                            label = { Text("Bookmarks (${uiState.bookmarks.size})") },
                            modifier = Modifier.testTag("tab_bookmarks")
                        )
                        FilterChip(
                            selected = showNotesTab,
                            onClick = { showNotesTab = true },
                            label = { Text("Page Notes (${uiState.notes.size})") },
                            modifier = Modifier.testTag("tab_notes")
                        )
                    }
                }
            }

            if (!showNotesTab) {
                if (uiState.bookmarks.isEmpty()) {
                    item(key = "empty_bookmarks") {
                        EmptyVaultCard(
                            title = "No Bookmarks Yet",
                            subtitle = "Tap the bookmark icon while reading any CCNP chapter to save quick jump points here."
                        )
                    }
                } else {
                    items(uiState.bookmarks, key = { it.pdfPageIndex }) { bookmark ->
                        val isAccessible = CcnpCatalog.canAccessPage(bookmark.pdfPageIndex, uiState.isFullUnlocked)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clickable {
                                    if (isAccessible) onOpenPage(bookmark.pdfPageIndex) else onOpenPaywall()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAccessible) Icons.Rounded.Bookmark else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PDF Page ${bookmark.pdfPageIndex + 1}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = bookmark.chapterTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveBookmark(bookmark.pdfPageIndex) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete bookmark"
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                if (uiState.notes.isEmpty()) {
                    item(key = "empty_notes") {
                        EmptyVaultCard(
                            title = "No Page Notes Yet",
                            subtitle = "Tap the note icon in the PDF reader to jot down subnetting tricks or CLI syntax reminders."
                        )
                    }
                } else {
                    items(uiState.notes, key = { it.pdfPageIndex }) { note ->
                        val isAccessible = CcnpCatalog.canAccessPage(note.pdfPageIndex, uiState.isFullUnlocked)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clickable {
                                    if (isAccessible) onOpenPage(note.pdfPageIndex) else onOpenPaywall()
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "PDF Page ${note.pdfPageIndex + 1}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = note.chapterTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = { editingNote = note },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.EditNote,
                                                contentDescription = "Edit note"
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteNote(note.pdfPageIndex) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete note"
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = note.noteText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    val activeEdit = editingNote
    if (activeEdit != null) {
        var draft by remember(activeEdit.pdfPageIndex) { mutableStateOf(activeEdit.noteText) }
        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = { Text("Edit Note · Page ${activeEdit.pdfPageIndex + 1}") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(activeEdit.pdfPageIndex, draft)
                        editingNote = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNote = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun EmptyVaultCard(
    title: String,
    subtitle: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
