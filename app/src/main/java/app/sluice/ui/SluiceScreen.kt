package app.sluice.ui

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.sluice.Links

data class QueueItem(val url: String, val name: String, val host: String)

data class SluiceState(
    val input: String = "",
    val queue: List<QueueItem> = emptyList(),
    val message: String? = null,
    val error: String? = null
)

fun hostOf(url: String): String {
    val start = url.indexOf("://") + 3
    val rest = if (start > 3) url.substring(start) else url
    return rest.substringBefore('/').removePrefix("www.")
}

@Composable
fun SluiceApp(accent: Color) {
    var state by remember { mutableStateOf(SluiceState()) }
    val context = LocalContext.current

    fun add(raw: String) {
        val cleaned = Links.clean(raw)
        if (cleaned == null) {
            state = state.copy(error = "That does not look like a web address.", message = null)
            return
        }
        if (state.queue.any { it.url == cleaned }) {
            state = state.copy(input = "", error = "That link is already in the queue.", message = null)
            return
        }
        val item = QueueItem(cleaned, Links.fileName(cleaned), hostOf(cleaned))
        state = state.copy(input = "", queue = state.queue + item, error = null, message = null)
    }

    SluiceScreen(
        state = state,
        accent = accent,
        onInput = { state = state.copy(input = it, error = null) },
        onAdd = { add(state.input) },
        onRemove = { url -> state = state.copy(queue = state.queue.filterNot { it.url == url }) },
        onClear = { state = state.copy(queue = emptyList(), message = null) },
        onDownload = {
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            var started = 0
            state.queue.forEach { item ->
                runCatching {
                    val request = DownloadManager.Request(Uri.parse(item.url))
                        .setTitle(item.name)
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, item.name)
                    manager.enqueue(request)
                    started++
                }
            }
            state = state.copy(
                queue = if (started > 0) emptyList() else state.queue,
                message = if (started > 0) "Started $started downloads. They show up in your Downloads folder." else null,
                error = if (started == 0) "Nothing could be queued." else null
            )
        }
    )
}

@Composable
fun SluiceScreen(
    state: SluiceState,
    accent: Color,
    onInput: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
    onDownload: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(12.dp))
            Text("Sluice", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(6.dp))
        Text("Paste links, queue them, download once.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(20.dp))

        FamilyCard(accentBar = accent) {
            SectionLabel("Add a link")
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                if (state.input.isEmpty()) {
                    Text("example.com/file.pdf", style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BasicTextField(
                    value = state.input,
                    onValueChange = onInput,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(12.dp))
            FamilyButton("Add to the queue", onAdd)
            if (state.error != null) {
                Spacer(Modifier.height(10.dp))
                Text(state.error, style = MaterialTheme.typography.bodyMedium, color = accent)
            }
        }

        Spacer(Modifier.height(14.dp))
        FamilyCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Queue")
                Text("${state.queue.size} links", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            if (state.queue.isEmpty()) {
                Text("Nothing queued yet. Every link you add is checked and named before it is queued.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                state.queue.forEach { item ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                            Text(item.host, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        Text("Remove",
                            style = MaterialTheme.typography.bodyMedium,
                            color = accent,
                            modifier = Modifier.clickable { onRemove(item.url) }.padding(start = 12.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Clear the queue", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onClear() })
            }
        }

        if (state.queue.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            FamilyButton("Download ${state.queue.size} files", onDownload, Modifier.fillMaxWidth())
        }
        if (state.message != null) {
            Spacer(Modifier.height(12.dp))
            Text(state.message, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(18.dp))
        Text("No account, no tracking. Files land in your normal Downloads folder.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
    }
}
