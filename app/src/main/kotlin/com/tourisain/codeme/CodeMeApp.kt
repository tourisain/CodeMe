package com.tourisain.codeme

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.tourisain.codeme.editor.CodeDoctor
import com.tourisain.codeme.editor.CodeFormatter
import com.tourisain.codeme.editor.CodeImageExporter
import com.tourisain.codeme.editor.CodeLanguage
import com.tourisain.codeme.editor.Diagnosis
import com.tourisain.codeme.editor.EditorSession
import com.tourisain.codeme.editor.ExportOutcome
import com.tourisain.codeme.editor.FoldBuilder
import com.tourisain.codeme.editor.FoldPreview
import com.tourisain.codeme.editor.FormatResult
import com.tourisain.codeme.editor.Workspace
import com.tourisain.codeme.ui.ActionDock
import com.tourisain.codeme.ui.DiagnosisOverlay
import com.tourisain.codeme.ui.EdgePadding
import com.tourisain.codeme.ui.EditorChrome
import com.tourisain.codeme.ui.FilesOverlay
import com.tourisain.codeme.ui.FindReplaceOverlay
import com.tourisain.codeme.ui.LimestoneAmbience
import com.tourisain.codeme.ui.Palette
import com.tourisain.codeme.ui.SettingsButton
import com.tourisain.codeme.ui.SettingsOverlay
import com.tourisain.codeme.ui.StatusLine
import com.tourisain.codeme.ui.ToolsOverlay
import com.tourisain.codeme.ui.TopBarHeight
import com.tourisain.codeme.ui.UnsavedChangesOverlay
import com.tourisain.codeme.util.DocumentIO
import com.tourisain.codeme.util.DocumentTooLargeException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val WelcomeFile = "welcome.kt"
private const val WelcomeCode = """/*
 * CodeMe
 * Quietly, everything in its place.
 */

fun main() {
    println("Code, refined.")
}
"""

@OptIn(FlowPreview::class)
@Composable
fun CodeMeApp() {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    val workspace = remember { Workspace(WelcomeCode, WelcomeFile) }
    val session = workspace.active
    val scrollState = session.scrollState

    var status by remember { mutableStateOf<String?>(null) }
    var settingsVisible by rememberSaveable { mutableStateOf(false) }
    var toolsVisible by remember { mutableStateOf(false) }
    var findVisible by remember { mutableStateOf(false) }
    var filesVisible by remember { mutableStateOf(false) }
    var diagnosisVisible by remember { mutableStateOf(false) }
    var pendingCloseIndex by remember { mutableStateOf<Int?>(null) }
    var exporting by remember { mutableStateOf(false) }
    var foldPreview by remember { mutableStateOf<FoldPreview?>(null) }
    var diagnosis by remember { mutableStateOf(Diagnosis(emptyList())) }
    var query by remember { mutableStateOf("") }
    var replacement by remember { mutableStateOf("") }
    var matchIndex by remember { mutableIntStateOf(0) }

    fun notify(message: String) {
        status = message
    }

    LaunchedEffect(status) {
        if (status != null) {
            delay(2400)
            status = null
        }
    }

    LaunchedEffect(session) {
        snapshotFlow { session.state.text.toString() }
            .debounce(160)
            .collect { session.onTextSettled(it) }
    }

    val matches = remember(query, session.textRevision, findVisible) {
        if (findVisible && query.isNotEmpty()) findMatches(session.currentText(), query)
        else emptyList()
    }
    val safeMatchIndex = if (matches.isEmpty()) -1 else matchIndex.coerceIn(0, matches.lastIndex)
    val currentMatch = matches.getOrNull(safeMatchIndex)

    fun revealMatch(range: IntRange) {
        session.selectRange(range.first, range.last + 1)
        val layout = session.textLayout ?: return
        val line = layout.getLineForOffset(range.first)
        val top = layout.getLineTop(line)
        val target = (top - session.viewportHeight / 3f).toInt().coerceAtLeast(0)
        scope.launch {
            scrollState.animateScrollTo(
                target.coerceAtMost(scrollState.maxValue.coerceAtLeast(0))
            )
        }
    }

    LaunchedEffect(matches, findVisible) {
        if (findVisible && matches.isNotEmpty()) {
            val index = matchIndex.coerceIn(0, matches.lastIndex)
            matchIndex = index
            revealMatch(matches[index])
        }
    }

    BackHandler(enabled = settingsVisible) { settingsVisible = false }
    BackHandler(enabled = toolsVisible) { toolsVisible = false }
    BackHandler(enabled = findVisible) {
        findVisible = false
        keyboard?.hide()
    }
    BackHandler(enabled = filesVisible) { filesVisible = false }
    BackHandler(enabled = diagnosisVisible) { diagnosisVisible = false }
    BackHandler(enabled = foldPreview != null) { foldPreview = null }
    BackHandler(enabled = pendingCloseIndex != null) {
        pendingCloseIndex = null
        filesVisible = true
    }

    fun suggestedName(): String {
        val name = session.fileName
        return if (name.contains('.')) name else "$name.txt"
    }

    fun takePermission(uri: Uri, grantedFlags: Int) {
        val read = Intent.FLAG_GRANT_READ_URI_PERMISSION
        val write = grantedFlags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        try {
            context.contentResolver.takePersistableUriPermission(uri, read or write)
        } catch (_: Exception) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, read)
            } catch (_: Exception) {
                // The document remains usable for this session.
            }
        }
    }

    val saveAsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        takePermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        val snapshot = session.currentText()
        scope.launch {
            val saved = withContext(Dispatchers.IO) { DocumentIO.write(context, uri, snapshot) }
            if (saved) {
                session.attachDocument(uri, DocumentIO.displayName(context, uri))
                session.markSaved(snapshot)
                
            } else {
                notify("COULD NOT SAVE")
            }
        }
    }

    fun save() {
        val uri = session.documentUri
        if (uri == null) {
            saveAsLauncher.launch(suggestedName())
            return
        }
        val snapshot = session.currentText()
        scope.launch {
            val saved = withContext(Dispatchers.IO) { DocumentIO.write(context, uri, snapshot) }
            if (saved) {
                session.markSaved(snapshot)
                
            } else {
                saveAsLauncher.launch(suggestedName())
            }
        }
    }

    fun resetTransientUi() {
        settingsVisible = false
        toolsVisible = false
        findVisible = false
        filesVisible = false
        diagnosisVisible = false
        pendingCloseIndex = null
        foldPreview = null
        query = ""
        replacement = ""
        matchIndex = 0
    }

    fun openFileList() {
        keyboard?.hide()
        toolsVisible = false
        findVisible = false
        filesVisible = true
    }

    fun switchFile(index: Int) {
        if (index !in workspace.sessions.indices) return
        if (index == workspace.activeIndex) {
            resetTransientUi()
            return
        }
        workspace.switchTo(index)
        resetTransientUi()
        keyboard?.hide()
        
    }

    fun openDocument(uri: Uri, grantedFlags: Int) {
        val alreadyOpen = workspace.indexOf(uri)
        if (alreadyOpen < 0 && workspace.count >= 20) {
            notify("OPEN FILE LIMIT · 20")
            return
        }
        if (alreadyOpen >= 0) {
            workspace.switchTo(alreadyOpen)
            resetTransientUi()
            keyboard?.hide()
            
            return
        }
        takePermission(uri, grantedFlags)
        scope.launch {
            try {
                val loaded = withContext(Dispatchers.IO) { DocumentIO.read(context, uri) }
                workspace.openDocument(uri, loaded.displayName, loaded.text)
                resetTransientUi()
                workspace.active.scrollState.scrollTo(0)
                keyboard?.hide()
                
            } catch (_: DocumentTooLargeException) {
                notify("FILE TOO LARGE")
            } catch (_: Exception) {
                notify("COULD NOT OPEN")
            }
        }
    }

    fun closeFile(index: Int) {
        if (workspace.count <= 1) {
            notify("KEEP ONE FILE OPEN")
            return
        }
        if (index !in workspace.sessions.indices) return
        if (workspace.sessions[index].dirty) {
            pendingCloseIndex = index
            filesVisible = false
        } else {
            workspace.close(index)
            resetTransientUi()
            
        }
    }

    fun discardClose() {
        val index = pendingCloseIndex ?: return
        pendingCloseIndex = null
        workspace.close(index)
        filesVisible = false
        resetTransientUi()
        
    }

    fun keepEditing() {
        pendingCloseIndex = null
        filesVisible = true
    }

    val openLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data ?: return@rememberLauncherForActivityResult
            val uri = data.data ?: return@rememberLauncherForActivityResult
            openDocument(uri, data.flags)
        }
    }

    fun pickDocument() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(
                Intent.EXTRA_MIME_TYPES,
                arrayOf(
                    "text/*",
                    "application/json",
                    "application/xml",
                    "application/javascript",
                    "application/octet-stream"
                )
            )
            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            )
        }
        try {
            openLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            notify("NO FILE PICKER")
        } catch (_: Exception) {
            notify("COULD NOT OPEN")
        }
    }

    fun formatCurrent() {
        val snapshot = session.currentText()
        val currentLanguage = session.language
        foldPreview = null
        if (snapshot.length > 20_000) notify("FORMATTING")
        scope.launch {
            val result = try {
                withContext(Dispatchers.Default) {
                    CodeFormatter.format(snapshot, currentLanguage)
                }
            } catch (_: Exception) {
                FormatResult.Invalid
            } catch (_: StackOverflowError) {
                FormatResult.Invalid
            }
            if (session.currentText() != snapshot) {
                notify("TRY AGAIN")
                return@launch
            }
            when (result) {
                is FormatResult.Formatted -> {
                    if (result.code != snapshot) {
                        session.applyProgrammaticEdit(result.code)
                    }
                }
                FormatResult.Invalid -> notify("CHECK SYNTAX")
            }
        }
    }

    fun toggleFold() {
        toolsVisible = false
        keyboard?.hide()
        if (foldPreview != null) {
            foldPreview = null
            
            return
        }
        val preview = try {
            FoldBuilder.foldAt(
                session.currentText(),
                session.language,
                session.cursorOffset()
            ) ?: FoldBuilder.foldAll(session.currentText(), session.language)
        } catch (_: Exception) {
            null
        }
        if (preview == null) {
            notify("NO FOLDABLE BLOCK")
        } else {
            findVisible = false
            foldPreview = preview
            
        }
    }

    fun inspectCode() {
        toolsVisible = false
        keyboard?.hide()
        val snapshot = session.currentText()
        val currentLanguage = session.language
        
        scope.launch {
            val result = try {
                withContext(Dispatchers.Default) { CodeDoctor.inspect(snapshot, currentLanguage) }
            } catch (_: Exception) {
                Diagnosis(emptyList())
            }
            if (session.currentText() != snapshot) {
                notify("TRY AGAIN")
                return@launch
            }
            diagnosis = result
            diagnosisVisible = true
        }
    }

    fun autoFix() {
        diagnosisVisible = false
        val snapshot = session.currentText()
        val currentLanguage = session.language
        scope.launch {
            val fixed = try {
                withContext(Dispatchers.Default) { CodeDoctor.autoFix(snapshot, currentLanguage) }
            } catch (_: Exception) {
                snapshot
            }
            if (session.currentText() == snapshot) {
                if (fixed != snapshot) {
                    session.applyProgrammaticEdit(fixed)
                }
            } else {
                notify("TRY AGAIN")
            }
        }
    }

    fun startExport() {
        if (exporting) return
        toolsVisible = false
        val snapshot = session.currentText()
        val currentLanguage = session.language
        val name = session.fileName
        if (snapshot.isBlank()) {
            notify("NOTHING TO EXPORT")
            return
        }
        exporting = true
        notify("RENDERING IMAGES")
        scope.launch {
            val result = try {
                withContext(Dispatchers.IO) {
                    CodeImageExporter.export(context, snapshot, name, currentLanguage)
                }
            } catch (_: OutOfMemoryError) {
                ExportOutcome.Failure("OUT OF MEMORY")
            } catch (_: Exception) {
                ExportOutcome.Failure("EXPORT FAILED")
            }
            exporting = false
            when (result) {
                is ExportOutcome.Success ->
                    notify("${result.count} IMAGES · ${result.location.uppercase()}")
                ExportOutcome.Nothing -> notify("NOTHING TO EXPORT")
                ExportOutcome.TooLong -> notify("CODE TOO LONG · MAX 3000 LINES")
                is ExportOutcome.Failure -> notify(result.message.uppercase())
            }
        }
    }

    val exportPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startExport() else notify("STORAGE PERMISSION NEEDED")
    }

    fun requestExport() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            exportPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            startExport()
        }
    }

    fun openFind() {
        toolsVisible = false
        foldPreview = null
        findVisible = true
        matchIndex = 0
    }

    fun closeFind() {
        findVisible = false
        keyboard?.hide()
    }

    fun replaceCurrent() {
        val range = currentMatch ?: return
        session.replaceRange(range.first, range.last + 1, replacement)
        
    }

    fun replaceAll() {
        if (query.isEmpty()) return
        val text = session.currentText()
        if (isRegexQuery(query)) {
            val regex = regexFor(query) ?: return
            val replaced = try {
                regex.replace(text, replacement)
            } catch (_: Exception) {
                return
            }
            if (replaced != text) session.applyProgrammaticEdit(replaced)
            return
        }
        val all = findMatches(text, query, Int.MAX_VALUE)
        if (all.isEmpty()) {
            notify("NO MATCHES")
            return
        }
        val builder = StringBuilder(text.length)
        var last = 0
        for (range in all) {
            builder.append(text, last, range.first)
            builder.append(replacement)
            last = range.last + 1
        }
        builder.append(text, last, text.length)
        session.applyProgrammaticEdit(builder.toString())
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Limestone)
    ) {
        val backdrop = rememberLayerBackdrop {
            drawRect(Palette.Limestone)
            drawContent()
        }

        Box(
            Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            LimestoneAmbience(Modifier.fillMaxSize())
            EditorChrome(
                session = session,
                scrollState = scrollState,
                searchMatches = if (findVisible) matches else emptyList(),
                currentMatch = if (findVisible) currentMatch else null,
                foldPreview = foldPreview,
                onUnfold = { foldPreview = null },
                onFileList = { openFileList() },
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = EdgePadding)
                .height(TopBarHeight),
            contentAlignment = Alignment.CenterEnd
        ) {
            SettingsButton(
                backdrop = backdrop,
                onClick = {
                    keyboard?.hide()
                    toolsVisible = false
                    findVisible = false
                    settingsVisible = true
                }
            )
        }

        ActionDock(
            backdrop = backdrop,
            onOpen = { pickDocument() },
            onFormat = { formatCurrent() },
            onSave = { save() },
            onTools = {
                keyboard?.hide()
                findVisible = false
                toolsVisible = true
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 18.dp)
        )

        StatusLine(
            message = if (exporting) "RENDERING IMAGES" else status,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 88.dp)
        )

        SettingsOverlay(
            visible = settingsVisible,
            backdrop = backdrop,
            onDismiss = { settingsVisible = false }
        )

        ToolsOverlay(
            visible = toolsVisible,
            backdrop = backdrop,
            canUndo = session.canUndo(),
            canRedo = session.canRedo(),
            folded = foldPreview != null,
            onUndo = {
                toolsVisible = false
                session.undo()
                
            },
            onRedo = {
                toolsVisible = false
                session.redo()
                
            },
            onFind = { openFind() },
            onInspect = { inspectCode() },
            onFold = { toggleFold() },
            onExport = { requestExport() },
            onDetect = {
                toolsVisible = false
                val detected = session.detectLanguageNow()
                notify(
                    if (detected == CodeLanguage.PLAIN) "LANGUAGE UNKNOWN"
                    else "MATCHED · ${detected.label.uppercase()}"
                )
            },
            onDismiss = { toolsVisible = false }
        )

        FindReplaceOverlay(
            visible = findVisible,
            backdrop = backdrop,
            query = query,
            replacement = replacement,
            matchCount = matches.size,
            currentIndex = safeMatchIndex.coerceAtLeast(0),
            onQueryChange = {
                query = it
                matchIndex = 0
            },
            onReplacementChange = { replacement = it },
            onPrevious = {
                if (matches.isNotEmpty()) {
                    matchIndex = (safeMatchIndex - 1 + matches.size) % matches.size
                    revealMatch(matches[matchIndex])
                }
            },
            onNext = {
                if (matches.isNotEmpty()) {
                    matchIndex = (safeMatchIndex + 1) % matches.size
                    revealMatch(matches[matchIndex])
                }
            },
            onReplace = { replaceCurrent() },
            onReplaceAll = { replaceAll() },
            onDismiss = { closeFind() }
        )

        DiagnosisOverlay(
            visible = diagnosisVisible,
            backdrop = backdrop,
            diagnosis = diagnosis,
            onAutoFix = { autoFix() },
            onDismiss = { diagnosisVisible = false }
        )

        FilesOverlay(
            visible = filesVisible,
            backdrop = backdrop,
            sessions = workspace.sessions,
            activeIndex = workspace.activeIndex,
            onSelect = { switchFile(it) },
            onClose = { closeFile(it) },
            onDismiss = { filesVisible = false }
        )

        UnsavedChangesOverlay(
            visible = pendingCloseIndex != null,
            backdrop = backdrop,
            onDiscard = { discardClose() },
            onKeepEditing = { keepEditing() }
        )
    }
}

private fun isRegexQuery(query: String): Boolean {
    return query.length > 2 && query.startsWith("/") && query.endsWith("/")
}

private fun regexFor(query: String): Regex? {
    if (!isRegexQuery(query)) return null
    return try {
        Regex(query.substring(1, query.length - 1), RegexOption.IGNORE_CASE)
    } catch (_: Exception) {
        null
    }
}

private fun findMatches(text: String, query: String, limit: Int = 800): List<IntRange> {
    if (query.isEmpty()) return emptyList()
    if (isRegexQuery(query)) {
        val regex = regexFor(query) ?: return emptyList()
        return regex.findAll(text).take(limit).map { it.range }.toList()
    }
    val results = ArrayList<IntRange>()
    var index = 0
    while (index <= text.length - query.length && results.size < limit) {
        val found = text.indexOf(query, index, ignoreCase = true)
        if (found < 0) break
        results += found until (found + query.length)
        index = found + query.length.coerceAtLeast(1)
    }
    return results
}
