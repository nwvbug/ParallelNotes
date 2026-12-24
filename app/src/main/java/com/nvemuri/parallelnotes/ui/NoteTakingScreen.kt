package com.nvemuri.parallelnotes.ui

import androidx.compose.animation.*
import kotlinx.coroutines.delay
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.foundation.layout.*
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.padding
import kotlin.math.floor
import kotlin.math.sqrt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight

import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale

import androidx.activity.compose.BackHandler
import com.nvemuri.parallelnotes.resources.Res
import com.nvemuri.parallelnotes.resources.draw
import com.nvemuri.parallelnotes.resources.erase
import com.nvemuri.parallelnotes.resources.image_add
import com.nvemuri.parallelnotes.resources.lasso
import com.nvemuri.parallelnotes.resources.more
import com.nvemuri.parallelnotes.resources.parallel_notes_logo
import com.nvemuri.parallelnotes.resources.temp_important_stroke_icon
import com.nvemuri.parallelnotes.data.entities.ImageElement
import com.nvemuri.parallelnotes.data.entities.PenStroke
import com.nvemuri.parallelnotes.data.entities.Point
import com.nvemuri.parallelnotes.utils.bezierSmoothStroke
import com.nvemuri.parallelnotes.utils.createImagePicture
import com.nvemuri.parallelnotes.utils.drawStroke
import com.nvemuri.parallelnotes.utils.isPointInPolygon
import com.nvemuri.parallelnotes.data.entities.CanvasAction
import com.nvemuri.parallelnotes.data.entities.CanvasElement
import com.nvemuri.parallelnotes.data.entities.PenStyle
import com.nvemuri.parallelnotes.utils.getOverlappingChunkKeys
import com.nvemuri.parallelnotes.data.CanvasChunk
import com.nvemuri.parallelnotes.utils.detectTransformAndMultiFingerTap
import com.nvemuri.parallelnotes.utils.isFromMouseOrTouchpad
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

import android.graphics.Picture
import android.graphics.Paint as NativePaint
import android.graphics.Canvas as NativeCanvas
import android.graphics.Paint.Cap
import android.graphics.Paint.Join
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import com.nvemuri.parallelnotes.data.AppDatabase
import java.util.UUID

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.verticalScroll
import androidx.core.content.FileProvider
import androidx.core.content.edit
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.FiberManualRecord
import com.nvemuri.parallelnotes.audio.RecorderState
import com.nvemuri.parallelnotes.audio.RecorderViewModel
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.nvemuri.parallelnotes.data.entities.ImportantCategoryEntity
import com.nvemuri.parallelnotes.data.entities.toSerializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Classic text selection menu, so AvoidingTextToolbar can keep it off the text box's
        // format bar (the new menu's platform provider can't be wrapped from app code).
        @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
        androidx.compose.foundation.ComposeFoundationFlags.isNewContextMenuEnabled = false

        // 1. Initialize the database
        val database = AppDatabase.getDatabase(applicationContext)
        val noteDao = database.noteDao()
        val importantStrokeDao = database.importantStrokeDao()
        val importantCategoryDao = database.importantCategoryDao()

        val viewModelFactory = NoteViewModelFactory(applicationContext, noteDao, importantStrokeDao, importantCategoryDao)

        setContent {
            // Grab the ViewModel
            val viewModel: NoteViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = viewModelFactory
            )

            // Pass it to your app
            PenNoteApp(viewModel)
        }
    }
}


@Composable
fun NoteTakingScreen(viewModel: NoteViewModel, onNavigateHome: () -> Unit){
    val context = LocalContext.current
    // Lecture recorder (activity-scoped, so it survives rotation). Leaving the note stops and
    // saves any recording in progress.
    val recorder: RecorderViewModel = viewModel()
    val recorderState by recorder.state.collectAsState()
    val recorderElapsed by recorder.elapsedMs.collectAsState()
    val recorderLevels by recorder.levels.collectAsState()
    val lastRecording by recorder.lastSaved.collectAsState()
    val recorderError by recorder.error.collectAsState()
    var isRecorderOpen by remember { mutableStateOf(false) }
    val isRecordingSession = recorderState != RecorderState.IDLE
    val leaveNote = {
        recorder.stop()
        onNavigateHome()
    }
    BackHandler { leaveNote() }
    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) recorder.start(viewModel.currentNoteId)
        else Toast.makeText(context, "Microphone permission is needed to record", Toast.LENGTH_SHORT).show()
    }
    val startRecording = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            recorder.start(viewModel.currentNoteId)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    var currentTool by remember { mutableStateOf(ActiveTool.DRAW)}

    //pen settings
    var isPenMenuOpen by remember { mutableStateOf(false)}
    var currentPenStyle by remember { mutableStateOf(PenStyle.SOLID) }
    // Increased default thickness since we're starting zoomed out
    var penThickness by remember { mutableFloatStateOf(25f) }
    var solidColor by remember { mutableStateOf(Color.Black) }
    var dashedColor by remember { mutableStateOf(Color.Black) }
    var highlighterColor by remember { mutableStateOf(Color.Yellow) }
    val penColor = when (currentPenStyle) {
        PenStyle.SOLID -> solidColor
        PenStyle.DASHED -> dashedColor
        PenStyle.HIGHLIGHTER -> highlighterColor
    }
    val onPenColorSelected: (Color) -> Unit = { color ->
        when (currentPenStyle) {
            PenStyle.SOLID -> solidColor = color
            PenStyle.DASHED -> dashedColor = color
            PenStyle.HIGHLIGHTER -> highlighterColor = color
        }
    }
    var isColorSelectorOpen by remember { mutableStateOf(false)}
    var arcSmoothingEnabled by remember { mutableStateOf(true) }
    var removeJitterAmount by remember { mutableFloatStateOf(25f) }
    var smoothCurrentStroke by remember { mutableStateOf(true) }
    //name states
    val noteTitle by viewModel.currentNoteTitle.collectAsState()
    var showRenameDialog by remember { mutableStateOf(false) }

    // More Options Menu
    var isMoreMenuOpen by remember { mutableStateOf(false) }
    var showColorToolbar by remember { mutableStateOf(true) }
    // App-wide preference, kept in SharedPreferences so it survives restarts without touching Room
    val settingsPrefs = remember { context.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE) }
    var showRuledLines by remember { mutableStateOf(settingsPrefs.getBoolean(PREF_SHOW_RULED_LINES, true)) }
    fun updateShowRuledLines(enabled: Boolean) {
        showRuledLines = enabled
        settingsPrefs.edit { putBoolean(PREF_SHOW_RULED_LINES, enabled) }
    }

    // Left toolbar height, resizable by dragging its top/bottom edge. null = natural height
    // (all tools visible). Stored in dp so it survives restarts; -1 means natural.
    val density = LocalDensity.current
    var toolbarMaxDp by remember {
        mutableStateOf(settingsPrefs.getFloat(PREF_TOOLBAR_HEIGHT_DP, -1f).takeIf { it > 0f })
    }
    var toolbarHeightPx by remember { mutableIntStateOf(0) }
    val toolScroll = rememberScrollState()
    // Edges move with the finger while the toolbar stays centred, so its height changes by
    // twice the drag. Clamped between one tool and the height of all of them.
    fun resizeToolbar(growPx: Float) {
        val contentPx = (toolbarHeightPx + toolScroll.maxValue).toFloat()
        val currentPx = toolbarMaxDp?.let { with(density) { it.dp.toPx() } } ?: toolbarHeightPx.toFloat()
        val minPx = with(density) { TOOLBAR_MIN_HEIGHT.toPx() }.coerceAtMost(contentPx)
        val newPx = (currentPx + growPx).coerceIn(minPx, contentPx)
        toolbarMaxDp = if (newPx >= contentPx) null else with(density) { newPx.toDp().value }
    }
    fun saveToolbarHeight() = settingsPrefs.edit { putFloat(PREF_TOOLBAR_HEIGHT_DP, toolbarMaxDp ?: -1f) }

    // Important Pen Menu
    var isImportantPenMenuOpen by remember { mutableStateOf(false) }
    val selectedImportantCategory by viewModel.selectedImportantCategory.collectAsState()

    // Image insertion trigger
    var shouldOpenImagePicker by remember { mutableStateOf(false) }

    // Text Box insertion trigger
    var shouldAddTextBox by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()){
        DrawingCanvas(
            currentTool, penThickness, penColor, currentPenStyle, arcSmoothingEnabled, smoothCurrentStroke,
            removeJitterAmount, viewModel,
            shouldOpenImagePicker = shouldOpenImagePicker,
            onImagePickerConsumed = { shouldOpenImagePicker = false },
            shouldAddTextBox = shouldAddTextBox,
            onTextBoxConsumed = { shouldAddTextBox = false },
            showRuledLines = showRuledLines
        )

        Column (
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        )
        {
            if (isRecordingSession) {
                RecordingPill(
                    state = recorderState,
                    elapsedMs = recorderElapsed,
                    onClick = { isRecorderOpen = true },
                    modifier = Modifier
                        .padding(start = 16.dp)
                        // Zero layout height, drawn above the column: the toolbar doesn't move
                        // when recording starts.
                        .layout { measurable, constraints ->
                            val p = measurable.measure(constraints)
                            layout(p.width, 0) { p.place(0, -p.height - 4.dp.roundToPx()) }
                        }
                )
            }

            if (showColorToolbar) {
                ColorToolbar(
                    currentColor = penColor,
                    onColorSelected = { color ->
                        onPenColorSelected(color)
                        currentTool = ActiveTool.DRAW
                    },
                    modifier = Modifier
//                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, top = 16.dp)
                )
            }
            Surface(
                modifier = Modifier
//                    .align(Alignment.CenterStart)
                    .padding(16.dp)
                    .then(toolbarMaxDp?.let { Modifier.heightIn(max = it.dp) } ?: Modifier)
                    .onSizeChanged { toolbarHeightPx = it.height },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                border = BorderStroke(3.dp, Color.Black)

            ) {
              Column(
                  modifier = Modifier.padding(horizontal = 12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
              ) {
                ToolbarResizeHandle(onDrag = { dy -> resizeToolbar(-2 * dy) }, onDragEnd = { saveToolbarHeight() })
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(toolScroll),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    val isDraw = currentTool == ActiveTool.DRAW
                    IconButton(onClick = {
                        if (currentTool == ActiveTool.DRAW){
                            isPenMenuOpen = !isPenMenuOpen
                        } else {
                            currentTool = ActiveTool.DRAW
                            isPenMenuOpen = false
                        }
                    },
                        modifier = Modifier.border(
                            width = if (isDraw) 3.dp else 0.dp,
                            color = if (isDraw) Color.Black else Color.Transparent,
                            shape = CircleShape
                        )
                    ) {
                        var tint = penColor
                        Icon(
                            painter = painterResource(Res.drawable.draw),
                            contentDescription = "Draw Tool",
                            tint = tint,
                            modifier = Modifier.padding(6.dp)
                        )
                    }

                    val isImportant = currentTool == ActiveTool.IMPORTANT_PEN
                    IconButton(onClick = {
                        if (currentTool == ActiveTool.IMPORTANT_PEN) {
                            isImportantPenMenuOpen = !isImportantPenMenuOpen
                        } else {
                            currentTool = ActiveTool.IMPORTANT_PEN
                            isImportantPenMenuOpen = false
                        }
                    },
                        modifier = Modifier.border(
                            width = if (isImportant) 3.dp else 0.dp,
                            color = if (isImportant) Color.Black else Color.Transparent,
                            shape = CircleShape
                        )
                    ) {
                        val iconColor = if (selectedImportantCategory != null) Color(selectedImportantCategory!!.colorArgb) else Color(0xFFFFD700)
                        Icon(
                            painter = painterResource(Res.drawable.temp_important_stroke_icon),
                            contentDescription = "Important Pen",
                            tint = iconColor,
                            modifier = Modifier.padding(6.dp)
                        )
                    }

                    val isErase = currentTool == ActiveTool.ERASESTROKE
                    IconButton(onClick = {
                        currentTool = ActiveTool.ERASESTROKE
                    },
                        modifier = Modifier.border(
                            width = if (isErase) 3.dp else 0.dp,
                            color = if (isErase) Color.Black else Color.Transparent,
                            shape = CircleShape
                        )
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.erase),
                            contentDescription = "Eraser Tool",
                            modifier = Modifier.padding(6.dp)
                        )
                    }

                    val isLasso = currentTool == ActiveTool.LASSO
                    IconButton(onClick = {
                        currentTool = ActiveTool.LASSO
                    },
                        modifier = Modifier.border(
                            width = if (isLasso) 3.dp else 0.dp,
                            color = if (isLasso) Color.Black else Color.Transparent,
                            shape = CircleShape
                        )
                    ) {

                        Icon(
                            painter = painterResource(Res.drawable.lasso),
                            contentDescription = "Lasso Tool",
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    // Insert Image Button
                    IconButton(
                        onClick = { shouldOpenImagePicker = true }
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.image_add),
                            contentDescription = "Insert Image",
                            tint = Color.Black,
                            modifier = Modifier.padding(6.dp)
                        )
                    }

                    // Insert Text Box Button
                    IconButton(
                        onClick = { shouldAddTextBox = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = "Add Text Box",
                            tint = Color.Black,
                            modifier = Modifier.padding(6.dp)
                        )
                    }

                    // Record button: black when idle, red during a recording (paused included)
                    IconButton(
                        onClick = { isRecorderOpen = !isRecorderOpen },
                        modifier = Modifier.border(
                            width = if (isRecorderOpen) 3.dp else 0.dp,
                            color = if (isRecorderOpen) Color.Black else Color.Transparent,
                            shape = CircleShape
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FiberManualRecord,
                            contentDescription = if (isRecordingSession) "Recording" else "Record",
                            tint = if (isRecordingSession) RecordingRed else Color.Black,
                            modifier = Modifier.padding(6.dp)
                        )
                    }

                    // NEW: More Options Button
                    IconButton(
                        onClick = { isMoreMenuOpen = !isMoreMenuOpen },
                        modifier = Modifier.border(
                            width = if (isMoreMenuOpen) 3.dp else 0.dp,
                            color = if (isMoreMenuOpen) Color.Black else Color.Transparent,
                            shape = CircleShape
                        )
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.more),
                            contentDescription = "More Options",
                            modifier = Modifier.padding(6.dp)
                        )
                    }

                }
                ToolbarResizeHandle(onDrag = { dy -> resizeToolbar(2 * dy) }, onDragEnd = { saveToolbarHeight() })
              }
            }

        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 8.dp,
            color = Color.White,
            border = BorderStroke(3.dp, Color.Black)
        ) {
            IconButton(
                onClick = { leaveNote() },
                modifier = Modifier.size(64.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.parallel_notes_logo),
                    contentDescription = "Go to Homepage",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
        if (isPenMenuOpen){

            Box( //invisible tap area to exit
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            // Close the menu
                            isPenMenuOpen = false
                        }
                    }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 85.dp)
            ) {
                PenCustomizationPanel(
                    style = currentPenStyle,
                    onStyleChange = { currentPenStyle = it },
                    thickness = penThickness,
                    onThicknessChange = { penThickness = it },
                    arcSmoothing = arcSmoothingEnabled,
                    onArcSmoothingChange = { arcSmoothingEnabled = it },
                    smoothCurrentStroke = smoothCurrentStroke,
                    onSmoothChange = { smoothCurrentStroke = it },
                    jitterAmount = removeJitterAmount,
                    onJitterChange = { removeJitterAmount = it },
                    onColorPickerClick = { isColorSelectorOpen = true }
                )
            }
        }

        if (isImportantPenMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            isImportantPenMenuOpen = false
                        }
                    }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 105.dp)
            ) {
                ImportantPenMenu(viewModel = viewModel)
            }
        }

        if (isRecorderOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            isRecorderOpen = false
                        }
                    }
            )
            RecorderPanel(
                state = recorderState,
                elapsedMs = recorderElapsed,
                levels = recorderLevels,
                statusText = recorderError
                    ?: lastRecording?.takeIf { recorderState == RecorderState.IDLE }
                        ?.let { "Saved ${formatElapsed(it.durationMs)} recording" },
                onRecord = { recorder.clearError(); startRecording() },
                onPause = recorder::pause,
                onResume = recorder::resume,
                onStop = recorder::stop,
                onClose = { isRecorderOpen = false },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 105.dp)
            )
        }

        if (isMoreMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            down.consume()
                            isMoreMenuOpen = false
                        }
                    }
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 105.dp)
                    .width(300.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 8.dp,
                border = BorderStroke(3.dp, Color.Black)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showColorToolbar = !showColorToolbar }
                    ) {
                        Text("Show Color Toolbar", modifier = Modifier.width(130.dp), color = Color.Black, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = showColorToolbar,
                            onCheckedChange = { showColorToolbar = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color.Black)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { updateShowRuledLines(!showRuledLines) }
                    ) {
                        Text("Show Ruled Lines", modifier = Modifier.width(130.dp), color = Color.Black, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = showRuledLines,
                            onCheckedChange = { updateShowRuledLines(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color.Black)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    TextButton(
                        onClick = {
                            isMoreMenuOpen = false
                            viewModel.exportToPdf { file ->
                                if (file != null) {
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.provider",
                                        file
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Note PDF"))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Export to PDF", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isColorSelectorOpen) {
            PresetColorPickerDialog(
                onDismiss = { isColorSelectorOpen = false },
                onColorSelected = onPenColorSelected
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .clickable { showRenameDialog = true }, // Opens the dialog!
            shape = RoundedCornerShape(50), // Makes it a pill shape
            color = Color.White,
            shadowElevation = 8.dp,
            border = BorderStroke(2.dp, Color.Black)
        ) {
            Text(
                text = noteTitle,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
        if (showRenameDialog) {
            RenameNoteDialog(
                currentTitle = noteTitle,
                onDismiss = { showRenameDialog = false },
                onConfirm = { newTitle -> viewModel.updateTitle(newTitle) }
            )
        }
    }
}


enum class ActiveTool {
    DRAW,
    IMPORTANT_PEN,
    ERASESTROKE,
    LASSO
}

enum class ResizeHandle { TL, T, TR, L, R, BL, B, BR }



private const val SETTINGS_PREFS = "settings"
private const val PREF_SHOW_RULED_LINES = "show_ruled_lines"
private const val PREF_TOOLBAR_HEIGHT_DP = "toolbar_height_dp"
private val TOOLBAR_MIN_HEIGHT = 110.dp

/** Grab strip on the left toolbar's top/bottom edge: drag to resize the toolbar. */
@Composable
private fun ToolbarResizeHandle(onDrag: (dy: Float) -> Unit, onDragEnd: () -> Unit) {
    Box(
        modifier = Modifier
            .width(48.dp)
            .height(16.dp)
            .semantics { contentDescription = "Resize toolbar" }
            .pointerInput(Unit) {
                detectVerticalDragGestures(onDragEnd = onDragEnd) { change, dy ->
                    change.consume()
                    onDrag(dy)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(width = 24.dp, height = 4.dp)
                .background(Color(0xFFBDBDBD), RoundedCornerShape(2.dp))
        )
    }
}

// World-space distance between ruled lines (~100px apart at the default 0.5x zoom)
private const val RULED_LINE_SPACING = 200f
private val RULED_LINE_COLOR = Color(0xFFB3CDE0)

/** Whether an element is drawn into the raster chunks. Text boxes are drawn by Compose instead. */
private fun CanvasElement.isRasterized() = this !is com.nvemuri.parallelnotes.data.entities.TextElement

@Composable
fun DrawingCanvas(
    currentTool: ActiveTool,
    thickness: Float,
    pencolor: Color,
    penStyle: PenStyle,
    arcSmoothing: Boolean,
    smoothCurrentStroke: Boolean,
    removeJitterAmount: Float,
    viewModel: NoteViewModel,
    shouldOpenImagePicker: Boolean = false,
    onImagePickerConsumed: () -> Unit = {},
    shouldAddTextBox: Boolean = false,
    onTextBoxConsumed: () -> Unit = {},
    showRuledLines: Boolean = false
) {
    //Bitmap States
    // state integer to force Compose to redraw when we mutate the bitmap
    var cacheVersion by remember { mutableIntStateOf(0) }
    var activeChunks by remember { mutableStateOf(mutableMapOf<String, CanvasChunk>()) }
    // Free the tiles when the note closes. Left to the GC, each open of a big note stacked
    // another few hundred MB of tile bitmaps (and their GPU textures) on the last, until the
    // tablet ran short of memory and drawing crawled.
    DisposableEffect(Unit) {
        onDispose {
            activeChunks.values.forEach { it.recycle() }
            activeChunks = mutableMapOf()
        }
    }
    val CHUNK_SIZE = 512
    // In-session text undo: how many typing bursts to retain, and the pause that ends one.
    val MAX_TEXT_EDIT_STEPS = 10
    // Size of a newly created text box, in world units (the default zoom is ~0.5x, so roughly
    // half this on screen). The height is a floor: the box still grows with its content.
    val DEFAULT_TEXT_BOX_WIDTH = 1600f
    val DEFAULT_TEXT_BOX_MIN_HEIGHT = 500f
    val TEXT_EDIT_BURST_PAUSE_MS = 1000L
    // Helper function for rebuilding chunks
    val rebuildTargetedChunks: (List<CanvasElement>, List<String>) -> Unit = { allElements, dirtyChunkKeys ->
        dirtyChunkKeys.forEach { key ->
            val parts = key.split(",")
            val gx = parts[0].toInt()
            val gy = parts[1].toInt()
            val keyBounds = Rect(
                (gx * CHUNK_SIZE).toFloat(), (gy * CHUNK_SIZE).toFloat(),
                ((gx + 1) * CHUNK_SIZE).toFloat(), ((gy + 1) * CHUNK_SIZE).toFloat()
            )
            // Text boxes are drawn by Compose, not into chunks, so they don't count.
            val inChunk = allElements.filter { it.isRasterized() && it.boundingBox.overlaps(keyBounds) }
            if (inChunk.isEmpty()) {
                // Nothing left here: drop the tile instead of keeping 1 MB of transparency.
                activeChunks.remove(key)?.recycle()
                return@forEach
            }
            val chunk = activeChunks.getOrPut(key) { CanvasChunk(gx, gy, CHUNK_SIZE) }

            // Clear this specific chunk
            chunk.clear()

            // Redraw every element that overlaps this chunk
            inChunk.forEach { element ->
                // have to shift the canvas negatively by the chunk's starting position so the stroke draws in the right local spot!
                chunk.canvas.save()
                chunk.canvas.translate(-chunk.bounds.left + element.minX, -chunk.bounds.top + element.minY)
                chunk.canvas.drawPicture(element.picture)
                chunk.canvas.restore()
            }
        }
        cacheVersion++ // Trigger Compose to re-render the chunks
    }

    var undoStack by remember { mutableStateOf(emptyList<CanvasAction>()) }
    var redoStack by remember { mutableStateOf(emptyList<CanvasAction>()) }
    val loadedElements by viewModel.currentElements.collectAsState()
    //Drawing States (Vector)
    var canvasElements by remember { mutableStateOf(emptyList<CanvasElement>()) }
    var currentRawStroke by remember { mutableStateOf(emptyList<Point>())}

    //Cursor State
    var cursorPosition by remember { mutableStateOf<Offset?>(null) }

    //Lasso States
    var lassoPath  by remember {mutableStateOf(emptyList<Offset>())}
    var selectedElements by remember { mutableStateOf(emptyList<CanvasElement>()) }
    var isDraggingSelection by remember { mutableStateOf(false) }
    var dragLastPosition by remember { mutableStateOf(Offset.Zero) }
    var lassoTotalDx by remember { mutableFloatStateOf(0f) }
    var lassoTotalDy by remember { mutableFloatStateOf(0f) }



    //Viewport states
    var viewportPan by remember { mutableStateOf(Offset.Zero) }
    // Start zoomed out (0.5x) to give a larger overview by default
    var viewportScale by remember { mutableFloatStateOf(0.5f) }

    val selectedImportantCategory by viewModel.selectedImportantCategory.collectAsState()
    val lastProcessedBounds by viewModel.lastProcessedStrokeBounds.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    // Bounding box confirmation state for Important Pen
    var confirmedBoundingBox by remember { mutableStateOf<Rect?>(null) }
    var confirmedCategoryColor by remember { mutableStateOf<Color?>(null) }
    var boundingBoxJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    // Track the pending bounds from ViewModel
    var pendingBoundsInfo by remember { mutableStateOf<NoteViewModel.StrokeBoundsInfo?>(null) }

    // Canvas size (tracked via onSizeChanged for viewport-center image placement)
    var canvasSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }

    // Long-press delete state for images
    var imageToDelete by remember { mutableStateOf<ImageElement?>(null) }

    // Resize state (only for ImageElement selections)
    var resizingHandle by remember { mutableStateOf<ResizeHandle?>(null) }
    var resizeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var resizePreviewRect by remember { mutableStateOf<Rect?>(null) }
    // Original elements captured at start of resize (for undo)
    var resizeOriginalElements by remember { mutableStateOf(emptyList<CanvasElement>()) }
    // Delta-based resize: anchor point and starting rect
    var resizeStartPos by remember { mutableStateOf(Offset.Zero) }
    var resizeStartRect by remember { mutableStateOf<Rect?>(null) }

    val context = LocalContext.current

    // Screen-to-canvas and canvas-to-screen helpers
    val toScreen: (Offset) -> Offset = { canvasPos ->
        Offset(canvasPos.x * viewportScale + viewportPan.x, canvasPos.y * viewportScale + viewportPan.y)
    }

    // Image picker launcher — processes the picked URI on a background thread
    val imageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        coroutineScope.launch(Dispatchers.IO) {
            val uuid = UUID.randomUUID().toString()
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val ext = mimeType.substringAfter("/").substringBefore(";").ifBlank { "jpg" }
            val imagesDir = File(context.filesDir, "images").also { it.mkdirs() }
            val destFile = File(imagesDir, "$uuid.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            val bitmap = BitmapFactory.decodeFile(destFile.absolutePath) ?: return@launch
            val maxDim = 600f
            val scale = minOf(maxDim / bitmap.width, maxDim / bitmap.height, 1f)
            val displayWidth = bitmap.width * scale
            val displayHeight = bitmap.height * scale
            val picture = createImagePicture(bitmap, displayWidth, displayHeight)
            // Place at canvas center of current viewport
            val screenCenterX = canvasSize.width / 2f
            val screenCenterY = canvasSize.height / 2f
            val canvasCenterX = (screenCenterX - viewportPan.x) / viewportScale
            val canvasCenterY = (screenCenterY - viewportPan.y) / viewportScale
            val element = ImageElement(
                imagePath = "images/$uuid.$ext",
                minX = canvasCenterX - displayWidth / 2f,
                minY = canvasCenterY - displayHeight / 2f,
                displayWidth = displayWidth,
                displayHeight = displayHeight,
                picture = picture
            )
            withContext(Dispatchers.Main) {
                canvasElements = canvasElements + element
                val chunkKeys = getOverlappingChunkKeys(element.boundingBox, CHUNK_SIZE)
                rebuildTargetedChunks(canvasElements, chunkKeys)
                undoStack = undoStack + CanvasAction.AddElements(listOf(element))
                redoStack = emptyList()
            }
        }
    }

    // Trigger the image picker when parent requests it
    LaunchedEffect(shouldOpenImagePicker) {
        if (shouldOpenImagePicker) {
            imageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            onImagePickerConsumed()
        }
    }

    LaunchedEffect(shouldAddTextBox) {
        if (shouldAddTextBox) {
            val centerWorldX = (canvasSize.width / 2f - viewportPan.x) / viewportScale
            val centerWorldY = (canvasSize.height / 2f - viewportPan.y) / viewportScale
            val element = com.nvemuri.parallelnotes.data.entities.TextElement(
                text = "Double tap to edit markdown...",
                minX = centerWorldX - DEFAULT_TEXT_BOX_WIDTH / 2f,
                minY = centerWorldY - DEFAULT_TEXT_BOX_MIN_HEIGHT / 2f,
                displayWidth = DEFAULT_TEXT_BOX_WIDTH,
                displayHeight = DEFAULT_TEXT_BOX_MIN_HEIGHT,
                minHeight = DEFAULT_TEXT_BOX_MIN_HEIGHT
            )
            canvasElements = canvasElements + element
            undoStack = undoStack + CanvasAction.AddElements(listOf(element))
            redoStack = emptyList()
            onTextBoxConsumed()
        }
    }

    // React to ViewModel's bounds updates
    LaunchedEffect(lastProcessedBounds) {
        lastProcessedBounds?.let { boundsInfo ->
            pendingBoundsInfo = boundsInfo
        }
    }

    // screen coord to actual canvas coord
    val screenToWorld: (Offset) -> Offset = { screenPos ->
        (screenPos - viewportPan) / viewportScale
    }
    // viewModel.currentElements is both the note-load *source* and the sink every local
    // edit is pushed into, so it echoes our own writes straight back. Hydrating on an echo
    // is what made text boxes flicker: entering edit mode lifts the box out of
    // canvasElements and into selectedElements, so on a note whose only content is that
    // box canvasElements is legitimately empty — and every keystroke's echo then re-seeded
    // canvasElements with a stale copy that rendered alongside the live one. Remember the
    // exact list instance we pushed and ignore it when it comes back.
    var lastPushedElements by remember { mutableStateOf<List<CanvasElement>?>(null) }

    LaunchedEffect(loadedElements) {
        val isOwnEcho = loadedElements === lastPushedElements
        // Identity alone isn't enough: two pushes in quick succession (the sync effect and a
        // keystroke) can echo back out of order, so an older list arrives after
        // lastPushedElements has moved on. A real note load never happens with something
        // selected or open, so an empty canvas with a live selection is always mid-edit.
        if (!isOwnEcho && loadedElements.isNotEmpty() && canvasElements.isEmpty() && selectedElements.isEmpty()) {
            canvasElements = loadedElements
        }
    }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(feedbackMessage, feedbackTrigger) {
        if (feedbackMessage != null) {
            delay(1500)
            feedbackMessage = null
        }
    }

    // Breathing room between a text element's bounds — which is what the selection rect and
    // resize handles are drawn from — and the text itself. In world units, like displayWidth,
    // and applied identically to the editor and the idle view so the two measure the same.
    val textElementInsetPx = 24f
    val textElementFontSize = 32.sp

    var editingTextElementId by remember { mutableStateOf<String?>(null) }

    // Only one editor exists at a time, so one requester serves every box. Focusing on entry
    // means the box is ready to type into straight away (and brings up the soft keyboard when
    // no hardware keyboard is attached) instead of needing another tap inside it.
    val textEditFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(editingTextElementId) {
        if (editingTextElementId != null) {
            // Let the BasicTextField compose and attach the requester first.
            withFrameNanos { }
            try { textEditFocusRequester.requestFocus() } catch (_: IllegalStateException) { }
        }
    }

    // The box's text as it stood when this editing session began. Typing is an activity:
    // without an undo entry for it, an undo straight after typing skipped over the edit and
    // applied whatever came before — the box's resize, or its creation — wiping the text or
    // the box itself.
    var textEditOriginal by remember { mutableStateOf<com.nvemuri.parallelnotes.data.entities.TextElement?>(null) }

    // The open editor's value, hoisted out of the BasicTextField so undo/redo can drive it.
    // Only one box is editable at a time, so one slot is enough.
    var editingTextValue by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue("")) }
    // The open box's value at the moment a format-bar button was pressed. Not state.
    val formatPressSnapshot = remember { arrayOfNulls<androidx.compose.ui.text.input.TextFieldValue>(1) }
    // The open box's format bar: [0] the bar, [1] the window root, [2] the drag pill. Used to keep
    // the system selection menu off the bar (AvoidingTextToolbar) and the stylus-on-text-box
    // interception off the bar and pill. Not state: only read on demand.
    val formatToolbarCoords = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(3) }
    // The canvas's root box, which the format bar coordinates are compared against.
    val canvasRootCoords = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(1) }

    // While a box is open, undo walks back through recent typing bursts instead of throwing
    // the whole session away. A burst ends at a word boundary or a typing pause, so the ten
    // retained steps cover roughly the last ten words. Once they run out undo restores the
    // text the session started with, and past that it falls through to the canvas stack.
    var textEditSteps by remember { mutableStateOf(emptyList<String>()) }
    var textEditRedoSteps by remember { mutableStateOf(emptyList<String>()) }
    var textEditLastKeystrokeAt by remember { mutableLongStateOf(0L) }

    val applyEditingText: (String) -> Unit = { newText ->
        val id = editingTextElementId
        if (id != null) {
            // Cursor to the end: the restored text rarely lines up with where the caret was.
            editingTextValue = androidx.compose.ui.text.input.TextFieldValue(newText, androidx.compose.ui.text.TextRange(newText.length))
            canvasElements = canvasElements.map { if (it.id == id && it is com.nvemuri.parallelnotes.data.entities.TextElement) it.copy(text = newText) else it }
            selectedElements = selectedElements.map { if (it.id == id && it is com.nvemuri.parallelnotes.data.entities.TextElement) it.copy(text = newText) else it }
        }
    }

    // Snapshot the pre-change text when this keystroke opens a new burst.
    val recordTextEditCheckpoint: (androidx.compose.ui.text.input.TextFieldValue, androidx.compose.ui.text.input.TextFieldValue) -> Unit = { old, new ->
        val prev = old.text
        val next = new.text
        val now = System.currentTimeMillis()
        val insertedAt = new.selection.start - 1
        val insertedChar = if (next.length > prev.length && insertedAt in next.indices) next[insertedAt] else null
        // A burst starts on the first non-space character after whitespace...
        val startsWord = insertedChar != null && !insertedChar.isWhitespace() &&
            (insertedAt == 0 || prev.getOrNull(insertedAt - 1)?.isWhitespace() == true)
        // ...or on any edit that follows a pause, which also covers long deletions.
        val afterPause = textEditLastKeystrokeAt != 0L &&
            now - textEditLastKeystrokeAt > TEXT_EDIT_BURST_PAUSE_MS
        if ((startsWord || afterPause) && prev != textEditSteps.lastOrNull() && prev != textEditOriginal?.text) {
            textEditSteps = (textEditSteps + prev).takeLast(MAX_TEXT_EDIT_STEPS)
        }
        textEditRedoSteps = emptyList()
        textEditLastKeystrokeAt = now
    }

    // Apply a toolbar formatting action to the open text box. Each one is its own in-session
    // undo step, unlike typing, which is grouped into bursts.
    // [old] is normally editingTextValue; the format bar passes the value from when its button
    // was pressed (see formatPressSnapshot).
    val applyTextFormatting: (androidx.compose.ui.text.input.TextFieldValue, (androidx.compose.ui.text.input.TextFieldValue) -> androidx.compose.ui.text.input.TextFieldValue) -> Unit = { old, op ->
        val id = editingTextElementId
        if (id != null) {
            val new = op(old)
            if (new.text != old.text || new.selection != old.selection) {
                if (new.text != old.text && old.text != textEditSteps.lastOrNull() && old.text != textEditOriginal?.text) {
                    textEditSteps = (textEditSteps + old.text).takeLast(MAX_TEXT_EDIT_STEPS)
                }
                textEditRedoSteps = emptyList()
                textEditLastKeystrokeAt = System.currentTimeMillis()
                editingTextValue = new
                canvasElements = canvasElements.map { if (it.id == id && it is com.nvemuri.parallelnotes.data.entities.TextElement) it.copy(text = new.text) else it }
                selectedElements = selectedElements.map { if (it.id == id && it is com.nvemuri.parallelnotes.data.entities.TextElement) it.copy(text = new.text) else it }
                val pushed = canvasElements + selectedElements
                lastPushedElements = pushed
                viewModel.updateCurrentElements(pushed)
            }
            // Keep typing where you left off after pressing a button.
            try { textEditFocusRequester.requestFocus() } catch (_: IllegalStateException) { }
        }
    }

    // Returns true when it consumed the gesture, so the caller leaves the canvas stack alone.
    val performTextEditUndo: () -> Boolean = {
        val original = textEditOriginal
        if (editingTextElementId == null || original == null) {
            false
        } else {
            val current = editingTextValue.text
            val target = textEditSteps.lastOrNull() ?: original.text.takeIf { it != current }
            if (target == null) {
                false
            } else {
                if (textEditSteps.isNotEmpty()) textEditSteps = textEditSteps.dropLast(1)
                textEditRedoSteps = textEditRedoSteps + current
                applyEditingText(target)
                feedbackMessage = "Undo: Typing"
                feedbackTrigger++
                true
            }
        }
    }

    val performTextEditRedo: () -> Boolean = {
        if (editingTextElementId == null || textEditRedoSteps.isEmpty()) {
            false
        } else {
            val current = editingTextValue.text
            val target = textEditRedoSteps.last()
            textEditRedoSteps = textEditRedoSteps.dropLast(1)
            textEditSteps = (textEditSteps + current).takeLast(MAX_TEXT_EDIT_STEPS)
            applyEditingText(target)
            feedbackMessage = "Redo: Typing"
            feedbackTrigger++
            true
        }
    }

    // Collapse one editing session into a single undo entry. Called on every path that
    // leaves edit mode, and when edit moves straight to another box.
    val commitTextEdit: () -> Unit = {
        val before = textEditOriginal
        if (before != null) {
            val after = (canvasElements + selectedElements)
                .filterIsInstance<com.nvemuri.parallelnotes.data.entities.TextElement>()
                .firstOrNull { it.id == before.id }
            if (after != null && before.text.isBlank() && after.text.isBlank()) {
                // A box opened (e.g. by a mouse click) and left without typing anything would
                // otherwise linger as an invisible element. Drop it, along with the history
                // entries that only concern it, so undo never resurrects an empty box.
                canvasElements = canvasElements.filterNot { it.id == before.id }
                selectedElements = selectedElements.filterNot { it.id == before.id }
                fun onlyThisBox(els: List<CanvasElement>) = els.isNotEmpty() && els.all { it.id == before.id }
                undoStack = undoStack.filterNot { action ->
                    when (action) {
                        is CanvasAction.AddElements -> onlyThisBox(action.elements)
                        is CanvasAction.MoveElements -> onlyThisBox(action.elements)
                        is CanvasAction.ResizeElements -> onlyThisBox(action.originalElements)
                        else -> false
                    }
                }
            } else if (after != null && after.text != before.text) {
                undoStack = undoStack + CanvasAction.EditTextElement(before.id, before.text, after.text)
                redoStack = emptyList()
            }
        }
        textEditOriginal = null
        textEditSteps = emptyList()
        textEditRedoSteps = emptyList()
        textEditLastKeystrokeAt = 0L
    }

    // Return a text box that's open for editing (lifted into selectedElements) to the canvas,
    // before another box is opened. Text elements aren't rasterized, so no chunk work is
    // needed. Lasso selections are left alone — the canvas handlers own those.
    val releaseOpenTextBox: () -> Unit = {
        if (selectedElements.isNotEmpty() && selectedElements.all { it is com.nvemuri.parallelnotes.data.entities.TextElement }) {
            if (lassoTotalDx != 0f || lassoTotalDy != 0f) {
                undoStack = undoStack + CanvasAction.MoveElements(selectedElements, lassoTotalDx, lassoTotalDy)
                redoStack = emptyList()
            }
            canvasElements = canvasElements + selectedElements
            selectedElements = emptyList()
            lassoTotalDx = 0f
            lassoTotalDy = 0f
        }
    }

    // Create an empty text box with its first line at worldPos and open it for typing.
    val spawnTextBoxAt: (Offset, Float) -> Unit = { worldPos, halfLinePx ->
        releaseOpenTextBox()
        commitTextEdit()
        val element = com.nvemuri.parallelnotes.data.entities.TextElement(
            text = "",
            // Offset by the inset (and half a line) so the caret lands where the user clicked.
            minX = worldPos.x - textElementInsetPx,
            minY = worldPos.y - textElementInsetPx - halfLinePx,
            displayWidth = DEFAULT_TEXT_BOX_WIDTH,
            displayHeight = DEFAULT_TEXT_BOX_MIN_HEIGHT,
            minHeight = DEFAULT_TEXT_BOX_MIN_HEIGHT
        )
        // Straight into edit mode: lifted into selectedElements like a double-tapped box.
        selectedElements = listOf(element)
        lassoPath = emptyList()
        lassoTotalDx = 0f
        lassoTotalDy = 0f
        textEditOriginal = element
        editingTextValue = androidx.compose.ui.text.input.TextFieldValue("")
        editingTextElementId = element.id
        undoStack = undoStack + CanvasAction.AddElements(listOf(element))
        redoStack = emptyList()
    }

    val performUndo: () -> Unit = {
        if (performTextEditUndo()) {
            // Handled inside the open text box.
        } else if (undoStack.isNotEmpty()) {
            val action = undoStack.last()
            undoStack = undoStack.dropLast(1)
            redoStack = redoStack + action

            val dirtyChunkKeys = mutableSetOf<String>()
            when (action) {
                is CanvasAction.AddElements -> {
                    action.elements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    val actionIds = action.elements.map { it.id }.toSet()
                    canvasElements = canvasElements.filterNot { it.id in actionIds }
                    // A freshly spawned text box is still open in edit mode, lifted into
                    // selectedElements — take it out of there too and close the editor.
                    if (selectedElements.any { it.id in actionIds }) {
                        selectedElements = selectedElements.filterNot { it.id in actionIds }
                    }
                    if (editingTextElementId in actionIds) {
                        textEditOriginal = null
                        textEditSteps = emptyList()
                        textEditRedoSteps = emptyList()
                        editingTextElementId = null
                    }
                    feedbackMessage = "Undo: Stroke"
                }
                is CanvasAction.RemoveElements -> {
                    action.elements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    canvasElements = canvasElements + action.elements
                    feedbackMessage = "Undo: Erase"
                }
                is CanvasAction.MoveElements -> {
                    val actionIds = action.elements.map { it.id }.toSet()
                    val unmodified = canvasElements.filterNot { it.id in actionIds }
                    val translatedBack = action.elements.map { it.translate(-action.dx, -action.dy) }
                    action.elements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    translatedBack.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    canvasElements = unmodified + translatedBack
                    feedbackMessage = "Undo: Lasso"
                }
                is CanvasAction.EditTextElement -> {
                    // Leaving edit mode by tapping outside keeps the box in selectedElements,
                    // so the target can live in either list — patch both.
                    canvasElements = canvasElements.map { el ->
                        if (el.id == action.elementId && el is com.nvemuri.parallelnotes.data.entities.TextElement) el.copy(text = action.before) else el
                    }
                    selectedElements = selectedElements.map { el ->
                        if (el.id == action.elementId && el is com.nvemuri.parallelnotes.data.entities.TextElement) el.copy(text = action.before) else el
                    }
                    feedbackMessage = "Undo: Text"
                }
                is CanvasAction.ResizeElements -> {
                    val resizedIds = action.resizedElements.map { it.id }.toSet()
                    action.resizedElements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    action.originalElements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    canvasElements = canvasElements.filterNot { it.id in resizedIds } + action.originalElements
                    feedbackMessage = "Undo: Resize"
                }
            }
            feedbackTrigger++
            rebuildTargetedChunks(canvasElements, dirtyChunkKeys.toList())
        }
    }

    val performRedo: () -> Unit = {
        if (performTextEditRedo()) {
            // Handled inside the open text box.
        } else if (redoStack.isNotEmpty()) {
            val action = redoStack.last()
            redoStack = redoStack.dropLast(1)
            undoStack = undoStack + action

            val dirtyChunkKeys = mutableSetOf<String>()
            when (action) {
                is CanvasAction.AddElements -> {
                    action.elements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    canvasElements = canvasElements + action.elements
                    feedbackMessage = "Redo: Stroke"
                }
                is CanvasAction.RemoveElements -> {
                    action.elements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    val actionIds = action.elements.map { it.id }.toSet()
                    canvasElements = canvasElements.filterNot { it.id in actionIds }
                    feedbackMessage = "Redo: Erase"
                }
                is CanvasAction.MoveElements -> {
                    val actionIds = action.elements.map { it.id }.toSet()
                    val unmodified = canvasElements.filterNot { it.id in actionIds }
                    val translatedBack = action.elements.map { it.translate(-action.dx, -action.dy) }
                    translatedBack.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    action.elements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    canvasElements = unmodified + action.elements
                    feedbackMessage = "Redo: Lasso"
                }
                is CanvasAction.EditTextElement -> {
                    canvasElements = canvasElements.map { el ->
                        if (el.id == action.elementId && el is com.nvemuri.parallelnotes.data.entities.TextElement) el.copy(text = action.after) else el
                    }
                    selectedElements = selectedElements.map { el ->
                        if (el.id == action.elementId && el is com.nvemuri.parallelnotes.data.entities.TextElement) el.copy(text = action.after) else el
                    }
                    feedbackMessage = "Redo: Text"
                }
                is CanvasAction.ResizeElements -> {
                    val originalIds = action.originalElements.map { it.id }.toSet()
                    action.originalElements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    action.resizedElements.forEach { dirtyChunkKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                    canvasElements = canvasElements.filterNot { it.id in originalIds } + action.resizedElements
                    feedbackMessage = "Redo: Resize"
                }
            }
            feedbackTrigger++
            rebuildTargetedChunks(canvasElements, dirtyChunkKeys.toList())
        }
    }
    // Keep the ViewModel in sync with everything on the canvas, including elements
    // temporarily lifted into selectedElements (a text box being edited, or a lasso
    // selection). Without this, leaving the screen mid-edit saves a list missing those
    // elements and the in-progress work is lost.
    LaunchedEffect(canvasElements, selectedElements) {
        val all = canvasElements + selectedElements
        lastPushedElements = all
        viewModel.updateCurrentElements(all)
    }

    LaunchedEffect(canvasElements) {
        // If we just loaded an existing note (elements exist but chunks don't yet), build the chunks!
        if (canvasElements.isNotEmpty() && activeChunks.isEmpty()) {
            val elementsToRender = canvasElements
            // Rasterizing a large note takes a while, so do it off the main thread (keeps the
            // loading spinner animating) into a fresh map, then swap it in.
            // Declared out here so a cancelled build (note closed mid-load) can free what it made.
            val chunks = mutableMapOf<String, CanvasChunk>()
            val builtChunks = try { withContext(Dispatchers.Default) {
                elementsToRender.filter { it.isRasterized() }.forEach { element ->
                    getOverlappingChunkKeys(element.boundingBox, CHUNK_SIZE).forEach { key ->
                        val chunk = chunks.getOrPut(key) {
                            val parts = key.split(",")
                            CanvasChunk(parts[0].toInt(), parts[1].toInt(), CHUNK_SIZE)
                        }
                        chunk.canvas.save()
                        chunk.canvas.translate(-chunk.bounds.left + element.minX, -chunk.bounds.top + element.minY)
                        chunk.canvas.drawPicture(element.picture)
                        chunk.canvas.restore()
                    }
                }
                chunks
            } } catch (e: kotlinx.coroutines.CancellationException) {
                // This effect restarts whenever the elements change, which can land mid-build.
                // withContext only throws once its block has finished, so nothing still draws here.
                chunks.values.forEach { it.recycle() }
                throw e
            }
            if (activeChunks.isEmpty()) {
                activeChunks = builtChunks
                cacheVersion++
            } else {
                builtChunks.values.forEach { it.recycle() }
            }
        }
        // Wait for the frame showing the chunks to actually be drawn before dropping the
        // loading overlay: the first await lands on the frame that draws them, the second
        // only resumes once that frame has finished. This sits outside the build branch: an
        // edit landing mid-wait (e.g. a table box widening itself on load) restarts the effect
        // after the chunks exist, and skipping the signal then left the overlay up forever.
        if (canvasElements.isNotEmpty()) {
            withFrameNanos { }
            withFrameNanos { }
            viewModel.onNoteRendered()
        }
    }


    // The pen / lasso / selection gesture, from its first down. It runs in two places: on the
    // canvas (Main pass), and on the root box for a stylus that lands on a closed text box
    // (Initial pass, consuming as it goes so the box never sees the pen). That second path is
    // what lets you draw, erase and lasso on top of text boxes.
    suspend fun androidx.compose.ui.input.pointer.AwaitPointerEventScope.canvasGesture(
        down: androidx.compose.ui.input.pointer.PointerInputChange,
        pass: PointerEventPass
    ) {
        // check if its a stylus and get pressure
        val isStylus = down.type == PointerType.Stylus
        val hasSelection = selectedElements.isNotEmpty()
        // Drawing and lasso are both stylus-only. With nothing selected a finger has
        // no job here at all — it pans the viewport instead (handled upstream).
        // With a selection, a finger may still drag or resize it.
        if (!isStylus && !hasSelection) return
        val startPressure = down.pressure

        // Streamline stuff (position)
        var virtualBrush = screenToWorld(down.position)
        val stringLength = removeJitterAmount

        //streamline stuff (velocity)
        var lastTime = down.uptimeMillis
        var lastHardwarePos = screenToWorld(down.position)

        val maxVelo = 5.0f // may need to be tweaked

        // Cancel bounding box display when user starts drawing
        if (currentTool == ActiveTool.IMPORTANT_PEN) {
            boundingBoxJob?.cancel()
            confirmedBoundingBox = null
            confirmedCategoryColor = null
        }

        //make a single dot if just tapped
        if ((currentTool == ActiveTool.DRAW || currentTool == ActiveTool.IMPORTANT_PEN) && !hasSelection) {
            currentRawStroke = listOf(Point(screenToWorld(down.position), startPressure, down.uptimeMillis))

        }

        //determining what theyre doing if its lasso or there's an active selection to interact with
        val isTextOnlySelection = selectedElements.isNotEmpty() && selectedElements.all { it is com.nvemuri.parallelnotes.data.entities.TextElement }
        if (currentTool == ActiveTool.LASSO || hasSelection) {
            // Check for resize handle hit (image-only selections, in screen space)
            val allResizable = selectedElements.isNotEmpty() && selectedElements.all { it is ImageElement || it is com.nvemuri.parallelnotes.data.entities.TextElement }
            val hitHandle: ResizeHandle? = if (allResizable) {
                val selBounds = selectedElements.drop(1).fold(selectedElements.first().boundingBox) { acc, el ->
                    Rect(minOf(acc.left, el.minX), minOf(acc.top, el.minY), maxOf(acc.right, el.maxX), maxOf(acc.bottom, el.maxY))
                }
                val htl = toScreen(Offset(selBounds.left, selBounds.top))
                val hbr = toScreen(Offset(selBounds.right, selBounds.bottom))
                val isTextOnly = selectedElements.all { it is com.nvemuri.parallelnotes.data.entities.TextElement }
                val handleMap = if (isTextOnly) mapOf(
                    ResizeHandle.L to Offset(htl.x, (htl.y + hbr.y) / 2f),
                    ResizeHandle.R to Offset(hbr.x, (htl.y + hbr.y) / 2f)
                ) else mapOf(
                    ResizeHandle.TL to htl,
                    ResizeHandle.T  to Offset((htl.x + hbr.x) / 2f, htl.y),
                    ResizeHandle.TR to Offset(hbr.x, htl.y),
                    ResizeHandle.L  to Offset(htl.x, (htl.y + hbr.y) / 2f),
                    ResizeHandle.R  to Offset(hbr.x, (htl.y + hbr.y) / 2f),
                    ResizeHandle.BL to Offset(htl.x, hbr.y),
                    ResizeHandle.B  to Offset((htl.x + hbr.x) / 2f, hbr.y),
                    ResizeHandle.BR to hbr
                )
                handleMap.entries.firstOrNull { (_, pos) -> (down.position - pos).getDistance() < 30f }?.key
            } else null

            if (hitHandle != null) {
                // Enter resize mode — decode bitmap now so we only do it once
                resizingHandle = hitHandle
                resizeOriginalElements = selectedElements.toList()
                val firstElement = selectedElements.first()
                if (firstElement is ImageElement) {
                    resizeBitmap = BitmapFactory.decodeFile(File(context.filesDir, firstElement.imagePath).absolutePath)
                } else {
                    resizeBitmap = null
                }
                val selBounds = selectedElements.drop(1).fold(selectedElements.first().boundingBox) { acc, el ->
                    Rect(minOf(acc.left, el.minX), minOf(acc.top, el.minY), maxOf(acc.right, el.maxX), maxOf(acc.bottom, el.maxY))
                }
                resizePreviewRect = selBounds
                resizeStartRect = selBounds
                resizeStartPos = screenToWorld(down.position)
            } else if (selectedElements.isNotEmpty() && !isTextOnlySelection && isPointInPolygon(virtualBrush, lassoPath)) {
                // Check if they tapped inside an active selection for dragging
                isDraggingSelection = true
                dragLastPosition = virtualBrush
            }
        }
        // clear lasso if they tapped outside regardless of what tool is selected
        // (but not if we just started a resize gesture on a handle)
        val isOutsideSelection = if (isTextOnlySelection) {
            val sb = selectedElements.drop(1).fold(selectedElements.first().boundingBox) { acc, el ->
                Rect(minOf(acc.left, el.minX), minOf(acc.top, el.minY), maxOf(acc.right, el.maxX), maxOf(acc.bottom, el.maxY))
            }
            !sb.contains(virtualBrush)
        } else {
            !isPointInPolygon(virtualBrush, lassoPath)
        }
        if (resizingHandle == null && selectedElements.isNotEmpty() && isOutsideSelection) {

            // tapped outside, commit ink back to the chunks
            if (selectedElements.isNotEmpty()) {

                selectedElements.filter { it.isRasterized() }.forEach { element ->
                    // Find the chunks this specific element overlaps
                    val affectedKeys = getOverlappingChunkKeys(element.boundingBox, CHUNK_SIZE)

                    // Fast append it to those chunks
                    affectedKeys.forEach { key ->
                        val chunk = activeChunks.getOrPut(key) {
                            val parts = key.split(",")
                            CanvasChunk(parts[0].toInt(), parts[1].toInt(), CHUNK_SIZE)
                        }

                        chunk.canvas.save()
                        chunk.canvas.translate(-chunk.bounds.left + element.minX, -chunk.bounds.top + element.minY)
                        chunk.canvas.drawPicture(element.picture)
                        chunk.canvas.restore()
                    }
                }
                cacheVersion++ // Trigger UI update

                if (lassoTotalDx != 0f || lassoTotalDy != 0f) {
                    undoStack = undoStack + CanvasAction.MoveElements(selectedElements, lassoTotalDx, lassoTotalDy)
                    redoStack = emptyList()
                    lassoTotalDx = 0f
                    lassoTotalDy = 0f
                }
                canvasElements = canvasElements + selectedElements
                commitTextEdit()
                selectedElements = emptyList()
                editingTextElementId = null
            }
            // Start a fresh lasso path
            isDraggingSelection = false
            if (currentTool == ActiveTool.LASSO){
                lassoPath = listOf(virtualBrush)
            } else {
                lassoPath = emptyList()
            }
        }

        // while pen is on screen
        do {
            val event: PointerEvent = awaitPointerEvent(pass)
            val change = event.changes.first()

            if (change.pressed) {
                change.consume()
                val stylusPos = screenToWorld(change.position) //position of actual pointer
                if ((currentTool == ActiveTool.DRAW || currentTool == ActiveTool.IMPORTANT_PEN) && isStylus) {
                    val movePressure = if (change.type == PointerType.Stylus) change.pressure else 1.0f

                    val currentTime = change.uptimeMillis

                    //streamline logic, velocity
                    val dt = (currentTime - lastTime).toFloat()
                    val hardwareDx = stylusPos.x - lastHardwarePos.x
                    val hardwareDy = stylusPos.y - lastHardwarePos.y
                    val hardwareDistance = sqrt((hardwareDx * hardwareDx) + (hardwareDy * hardwareDy))
                    val velocity = if (dt > 0f) hardwareDistance / dt else 0f //instantaneous velocity of the pen
                    val velocityScalar = (velocity / maxVelo).coerceIn(0.1f, 1.0f)

                    val dynamicStringLength = stringLength * velocityScalar

                    //streamline logic, position
                    val dx = virtualBrush.x - stylusPos.x
                    val dy = virtualBrush.y - stylusPos.y
                    val distance = sqrt((dx * dx) + (dy * dy))

                    if (distance > dynamicStringLength) {
                        val newBrushX = stylusPos.x + (dx / distance) * dynamicStringLength
                        val newBrushY = stylusPos.y + (dy / distance) * dynamicStringLength

                        virtualBrush = Offset(newBrushX, newBrushY)

                        // Only save the virtual brush's coordinates to the stroke array
                        currentRawStroke = currentRawStroke + Point(
                            virtualBrush,
                            movePressure,
                            currentTime
                        )
                    }
                }
                else if (currentTool == ActiveTool.ERASESTROKE && isStylus) {

                    val eraserRadius = 50f
                    // Create the bounding box for the eraser touch
                    val touchRect = Rect(
                        left = stylusPos.x - eraserRadius,
                        top = stylusPos.y - eraserRadius,
                        right = stylusPos.x + eraserRadius,
                        bottom = stylusPos.y + eraserRadius
                    )

                    // 1. Find the elements the user just touched
                    val toErase = canvasElements.filter { element ->
                        // Fast bounding box check first
                        if (!element.boundingBox.overlaps(touchRect)) return@filter false

                        // check precisely if first is true
                        when (element) {
                            is PenStroke -> element.points.any {
                                (it.offset - stylusPos).getDistance() < eraserRadius
                            }
                            is ImageElement -> false // images are deleted via long press only
                            is com.nvemuri.parallelnotes.data.entities.TextElement -> false // same
                        }
                    }

                    if (toErase.isNotEmpty()) {
                        // Remove them from the main list immediately
                        canvasElements = canvasElements.filterNot { it in toErase }
                        undoStack = undoStack + CanvasAction.RemoveElements(toErase)
                        redoStack = emptyList()

                        // Notify ViewModel to remove from important strokes
                        viewModel.removeImportantStrokes(toErase)

                        // Figure out which chunks need to be redrawn
                        val dirtyChunkKeys = mutableSetOf<String>()
                        toErase.forEach { erasedElement ->
                            dirtyChunkKeys.addAll(getOverlappingChunkKeys(erasedElement.boundingBox, CHUNK_SIZE))
                        }

                        // Trigger the targeted rebuild
                        rebuildTargetedChunks(canvasElements, dirtyChunkKeys.toList())
                    }

                } else if (currentTool == ActiveTool.LASSO || selectedElements.isNotEmpty()) {
                    if (resizingHandle != null) {
                        // Delta-based resize: apply drag delta to the original rect captured at resize-start.
                        // This prevents snapping when the touch lands slightly off the handle corner,
                        // and allows the box to grow beyond any initial offset.
                        val start = resizeStartRect ?: resizePreviewRect ?: selectedElements.drop(1).fold(selectedElements.first().boundingBox) { acc, el ->
                            Rect(minOf(acc.left, el.minX), minOf(acc.top, el.minY), maxOf(acc.right, el.maxX), maxOf(acc.bottom, el.maxY))
                        }
                        val dx = stylusPos.x - resizeStartPos.x
                        val dy = stylusPos.y - resizeStartPos.y
                        // A text box has to stay wider than its own inset or the text
                        // gets no width at all and wraps one character per line.
                        val isTextSel = selectedElements.isNotEmpty() &&
                            selectedElements.all { it is com.nvemuri.parallelnotes.data.entities.TextElement }
                        val minDim = if (isTextSel) textElementInsetPx * 2f + 60f else 20f
                        resizePreviewRect = when (resizingHandle) {
                            ResizeHandle.BR -> Rect(start.left, start.top, maxOf(start.left + minDim, start.right + dx), maxOf(start.top + minDim, start.bottom + dy))
                            ResizeHandle.BL -> Rect(minOf(start.right - minDim, start.left + dx), start.top, start.right, maxOf(start.top + minDim, start.bottom + dy))
                            ResizeHandle.TR -> Rect(start.left, minOf(start.bottom - minDim, start.top + dy), maxOf(start.left + minDim, start.right + dx), start.bottom)
                            ResizeHandle.TL -> Rect(minOf(start.right - minDim, start.left + dx), minOf(start.bottom - minDim, start.top + dy), start.right, start.bottom)
                            ResizeHandle.R  -> Rect(start.left, start.top, maxOf(start.left + minDim, start.right + dx), start.bottom)
                            ResizeHandle.L  -> Rect(minOf(start.right - minDim, start.left + dx), start.top, start.right, start.bottom)
                            ResizeHandle.B  -> Rect(start.left, start.top, start.right, maxOf(start.top + minDim, start.bottom + dy))
                            ResizeHandle.T  -> Rect(start.left, minOf(start.bottom - minDim, start.top + dy), start.right, start.bottom)
                            null -> start
                        }
                    } else if (isDraggingSelection) {
                        // Calculate the distance moved since the last frame
                        val dx = stylusPos.x - dragLastPosition.x
                        val dy = stylusPos.y - dragLastPosition.y
                        lassoTotalDx += dx
                        lassoTotalDy += dy

                        // Translate all selected strokes to new location
                        selectedElements = selectedElements.map { element ->
                            element.translate(dx, dy)
                        }

                        // Translate the lasso path so the lasso moves with the ink
                        lassoPath = lassoPath.map { offset ->
                            Offset(offset.x + dx, offset.y + dy)
                        }

                        dragLastPosition = stylusPos
                    } else if (currentTool == ActiveTool.LASSO) {
                        // Just drawing the lasso loop
                        lassoPath = lassoPath + stylusPos
                    }
                }
            }
        } while (event.changes.any { it.pressed })

        // Commit resize on pointer release — auto-commits element back to canvas so undo works cleanly
        if (resizingHandle != null) {
            val finalRect = resizePreviewRect
            val bitmap = resizeBitmap
            if (finalRect != null && finalRect.width > 0f && finalRect.height > 0f) {
                val resized = resizeOriginalElements.map { el ->
                    if (el is ImageElement && bitmap != null) {
                        val newPicture = createImagePicture(bitmap, finalRect.width, finalRect.height)
                        el.copy(minX = finalRect.left, minY = finalRect.top, displayWidth = finalRect.width, displayHeight = finalRect.height, picture = newPicture)
                    } else if (el is com.nvemuri.parallelnotes.data.entities.TextElement) {
                        // Height is auto-managed by content; only update position and width.
                        el.copy(minX = finalRect.left, minY = el.minY, displayWidth = finalRect.width)
                    } else el
                }
                // Auto-commit: put resized elements back into canvas and rebuild chunks
                val dirtyKeys = mutableSetOf<String>()
                resizeOriginalElements.forEach { dirtyKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                resized.forEach { dirtyKeys.addAll(getOverlappingChunkKeys(it.boundingBox, CHUNK_SIZE)) }
                canvasElements = canvasElements + resized
                commitTextEdit()
                selectedElements = emptyList()
                editingTextElementId = null
                lassoPath = emptyList()
                isDraggingSelection = false
                lassoTotalDx = 0f
                lassoTotalDy = 0f
                rebuildTargetedChunks(canvasElements, dirtyKeys.toList())
                undoStack = undoStack + CanvasAction.ResizeElements(resizeOriginalElements, resized)
                redoStack = emptyList()
            }
            resizingHandle = null
            resizeBitmap = null
            resizePreviewRect = null
            resizeOriginalElements = emptyList()
            resizeStartRect = null
            resizeStartPos = Offset.Zero
        }

        // FOR LASSO, CHECK IF THE USER CAPTURED ANYTHING
        if (currentTool == ActiveTool.LASSO && lassoPath.isNotEmpty()) {
            val newlySelected = mutableListOf<CanvasElement>()
            val unselected = mutableListOf<CanvasElement>()

            for (element in canvasElements) {
                val isSelected = when (element) {
                    is PenStroke -> element.points.any { isPointInPolygon(it.offset, lassoPath) }
                    is ImageElement -> listOf(
                        Offset(element.minX, element.minY),
                        Offset(element.maxX, element.minY),
                        Offset(element.maxX, element.maxY),
                        Offset(element.minX, element.maxY),
                        element.boundingBox.center
                    ).any { isPointInPolygon(it, lassoPath) }
                    is com.nvemuri.parallelnotes.data.entities.TextElement -> false
                }

                if (isSelected) {
                    newlySelected.add(element)
                } else {
                    unselected.add(element)
                }
            }

            selectedElements = selectedElements + newlySelected
            canvasElements = unselected

            // If we successfully picked something up, rebuild ONLY the chunks it came from
            if (newlySelected.isNotEmpty()) {
                val dirtyChunkKeys = mutableSetOf<String>()
                newlySelected.forEach { pickedUpElement ->
                    dirtyChunkKeys.addAll(getOverlappingChunkKeys(pickedUpElement.boundingBox, CHUNK_SIZE))
                }

                rebuildTargetedChunks(canvasElements, dirtyChunkKeys.toList())
            }

            if (selectedElements.isEmpty()){
                lassoPath = emptyList()
            }
        }

        // IF DRAW, ADD LAST STROKE TO COMPLETED
        if ((currentTool == ActiveTool.DRAW || currentTool == ActiveTool.IMPORTANT_PEN) && currentRawStroke.isNotEmpty()) {
            //Convert new strokes to pictures so they can be displayed and moved efficiently
            //first find the size of the picture
            var minX = Float.MAX_VALUE
            var minY = Float.MAX_VALUE
            var maxX = -Float.MAX_VALUE
            var maxY = -Float.MAX_VALUE

            // Loop through all points to find the extreme edges
            for (point in currentRawStroke) {
                val x = point.offset.x
                val y = point.offset.y

                if (x < minX) minX = x
                if (y < minY) minY = y
                if (x > maxX) maxX = x
                if (y > maxY) maxY = y
            }

            val strokePenStyle = if (currentTool == ActiveTool.IMPORTANT_PEN) PenStyle.SOLID else penStyle
            val maxWidth = if (strokePenStyle == PenStyle.HIGHLIGHTER) thickness * 1.5f else thickness
            val padding = maxWidth / 2f

            minX -= padding
            minY -= padding
            maxX += padding
            maxY += padding
            val picture = Picture()
            val width = (maxX - minX).toInt() + 1
            val height = (maxY - minY).toInt() + 1
            val nativeCanvas: NativeCanvas = picture.beginRecording(width, height)

            //actually draw and take the picture
            val actualColor = if (currentTool == ActiveTool.IMPORTANT_PEN) {
                if (selectedImportantCategory != null) Color(selectedImportantCategory!!.colorArgb) else Color(0xFFFFD700)
            } else pencolor

            val nativePaint = NativePaint().apply {
                color = actualColor.toArgb()
                isAntiAlias = true
                style = NativePaint.Style.STROKE
                strokeJoin = Join.ROUND
            }
            val pointsToSave = if (arcSmoothing) {
                bezierSmoothStroke(currentRawStroke)
            } else {
                currentRawStroke
            }

            when (strokePenStyle) {
                PenStyle.SOLID -> {
                    nativePaint.strokeCap = Cap.ROUND
                    if (pointsToSave.size == 1) {
                        val p = pointsToSave.first()
                        nativePaint.strokeWidth = (0.2f + (p.pressure * 0.8f)) * thickness
                        nativeCanvas.drawPoint(p.offset.x - minX, p.offset.y - minY, nativePaint)
                    } else {
                        for (i in 0 until pointsToSave.size - 1) {
                            val start = pointsToSave[i]
                            val end = pointsToSave[i + 1]
                            nativePaint.strokeWidth = (0.2f + (end.pressure * 0.8f)) * thickness
                            nativeCanvas.drawLine(
                                start.offset.x - minX, start.offset.y - minY,
                                end.offset.x - minX, end.offset.y - minY,
                                nativePaint
                            )
                        }
                    }
                }
                PenStyle.DASHED -> {
                    val avgPressure = pointsToSave.map { 0.2f + it.pressure * 0.8f }.average().toFloat()
                    nativePaint.strokeWidth = avgPressure * thickness
                    nativePaint.strokeCap = Cap.ROUND
                    nativePaint.pathEffect = android.graphics.DashPathEffect(
                        floatArrayOf(thickness * 1.5f, thickness * 1f), 0f
                    )
                    val path = android.graphics.Path().apply {
                        moveTo(pointsToSave.first().offset.x - minX, pointsToSave.first().offset.y - minY)
                        for (i in 1 until pointsToSave.size) {
                            lineTo(pointsToSave[i].offset.x - minX, pointsToSave[i].offset.y - minY)
                        }
                    }
                    nativeCanvas.drawPath(path, nativePaint)
                }
                PenStyle.HIGHLIGHTER -> {
                    nativePaint.alpha = 100
                    nativePaint.strokeWidth = thickness * 1.5f
                    nativePaint.strokeCap = Cap.SQUARE
                    if (pointsToSave.size == 1) {
                        val p = pointsToSave.first()
                        nativeCanvas.drawPoint(p.offset.x - minX, p.offset.y - minY, nativePaint)
                    } else {
                        val path = android.graphics.Path().apply {
                            moveTo(pointsToSave.first().offset.x - minX, pointsToSave.first().offset.y - minY)
                            for (i in 1 until pointsToSave.size) {
                                lineTo(pointsToSave[i].offset.x - minX, pointsToSave[i].offset.y - minY)
                            }
                        }
                        nativeCanvas.drawPath(path, nativePaint)
                    }
                }
            }
            picture.endRecording()

            //create the data representation
            val newStroke = PenStroke(
                id = UUID.randomUUID().toString(),
                zIndex = 0f,
                rawPoints = currentRawStroke,
                points = pointsToSave,
                arcSmoothing = arcSmoothing,
                picture = picture,
                thickness = thickness,
                color = actualColor,
                penStyle = strokePenStyle,
                minX = minX, minY = minY, maxX = maxX, maxY = maxY
            )
            //find the chunk keys that need to be updated
            val affectedKeys = getOverlappingChunkKeys(newStroke.boundingBox, CHUNK_SIZE)

            // fast append to those specific chunks
            affectedKeys.forEach { key ->
                val chunk = activeChunks.getOrPut(key) {
                    val parts = key.split(",")
                    CanvasChunk(parts[0].toInt(), parts[1].toInt(), CHUNK_SIZE)
                }

                chunk.canvas.save()
                // Shift the canvas backward so the chunk's top-left is 0,0 locally
                chunk.canvas.translate(-chunk.bounds.left, -chunk.bounds.top)

                // translate to the stroke's actual coordinates and draw it
                chunk.canvas.translate(newStroke.minX, newStroke.minY)
                chunk.canvas.drawPicture(newStroke.picture)

                chunk.canvas.restore()
            }

            // 3. Update states
            cacheVersion++
            canvasElements = canvasElements + newStroke
            undoStack = undoStack + CanvasAction.AddElements(listOf(newStroke))
            redoStack = emptyList()

            if (currentTool == ActiveTool.IMPORTANT_PEN) {
                viewModel.processImportantStroke(newStroke)

                // Cancel any existing timer
                boundingBoxJob?.cancel()

                // Launch debounce timer
                boundingBoxJob = coroutineScope.launch {
                    // Debounce: wait 300ms for user to stop drawing
                    kotlinx.coroutines.delay(300)

                    // Use the latest pending bounds (from ViewModel)
                    pendingBoundsInfo?.let { boundsInfo ->
                        confirmedBoundingBox = Rect(boundsInfo.minX, boundsInfo.minY, boundsInfo.maxX, boundsInfo.maxY)
                        confirmedCategoryColor = Color(boundsInfo.colorArgb)

                        // Auto-hide after 1 second
                        kotlinx.coroutines.delay(1000)
                        confirmedBoundingBox = null
                        confirmedCategoryColor = null
                        pendingBoundsInfo = null
                    }
                }
            }

            currentRawStroke = emptyList()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { canvasRootCoords[0] = it }
            .pointerInput(currentTool, removeJitterAmount, smoothCurrentStroke, arcSmoothing, pencolor, thickness, penStyle, selectedImportantCategory) {
                // A stylus landing on a closed text box draws on it (or erases, lassoes) rather
                // than reaching the box: take it here, before the box sees it. Fingers and mice
                // still reach boxes (double-tap / click to edit), and the box being edited keeps
                // the pen so you can still place the cursor or select text with it.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (down.type != PointerType.Stylus || down.isConsumed) return@awaitEachGesture
                    // Leave the format bar and its drag pill alone.
                    val rootCoords = canvasRootCoords[0]
                    val onFormatUi = rootCoords != null && listOf(formatToolbarCoords[0], formatToolbarCoords[2]).any { c ->
                        c != null && c.isAttached && rootCoords.localBoundingBoxOf(c).contains(down.position)
                    }
                    if (onFormatUi) return@awaitEachGesture
                    val world = screenToWorld(down.position)
                    val onClosedBox = (canvasElements + selectedElements).any {
                        it is com.nvemuri.parallelnotes.data.entities.TextElement &&
                            it.id != editingTextElementId && it.boundingBox.contains(world)
                    }
                    if (!onClosedBox) return@awaitEachGesture
                    down.consume()
                    canvasGesture(down, PointerEventPass.Initial)
                }
            }
            .pointerInput(Unit) {
                // Stylus hover cursor. On the root box, not the canvas, so it keeps tracking over text boxes.
                awaitPointerEventScope {
                    while(true){
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue
                        if (change.type == PointerType.Stylus){
                            when (event.type){
                                PointerEventType.Move,
                                PointerEventType.Press,
                                PointerEventType.Release -> {
                                    cursorPosition = change.position
                                }
                                PointerEventType.Exit -> {
                                    cursorPosition = null
                                }
                            }
                        }
                    }
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                // If they tap outside an editing box, close it.
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue
                        if (change.pressed && editingTextElementId != null) {
                            commitTextEdit()
                            editingTextElementId = null
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                // External mouse / trackpad: a primary click on empty canvas opens a new text
                // box at that spot, ready to type. (Clicks on an existing box are handled by
                // the box itself and never reach here.) Touchpads count too; see isFromMouseOrTouchpad.
                // Right/middle clicks are ignored; the primary button isn't required outright
                // because some trackpads report tap-to-click with no button state.
                //
                // Listens on the Initial pass so it sees the selection state *before* the
                // handlers below clear it on this same press, and never consumes anything.
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (!currentEvent.isFromMouseOrTouchpad() || currentEvent.buttons.isSecondaryPressed || currentEvent.buttons.isTertiaryPressed) return@awaitEachGesture
                    // A click that dismisses something — a lasso selection or an open text box —
                    // should only dismiss it; a new box takes a second click.
                    val dismissingSelection = selectedElements.isNotEmpty() || editingTextElementId != null
                    val slop = viewConfiguration.touchSlop
                    var isClick = true
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if ((change.position - down.position).getDistance() > slop) isClick = false
                        if (!change.pressed) break
                    }
                    if (isClick && !dismissingSelection) {
                        spawnTextBoxAt(screenToWorld(down.position), textElementFontSize.toPx() / 2f)
                    }
                }
            }
            .pointerInput(Unit){
                // Pan/zoom and the undo/redo taps share one gesture loop on purpose — as two
                // separate pointerInput blocks they fought over the stream and the 3-finger tap
                // was never seen as more than 2 fingers.
                detectTransformAndMultiFingerTap(
                    onTransform = { centroid, pan, zoom ->
                        // save the old scale before mutating it
                        val oldScale = viewportScale
                        // apply the new zoom
                        viewportScale = (viewportScale * zoom).coerceIn(0.1f, 5.0f)
                        // calculate the scale ratio
                        val scaleRatio = viewportScale / oldScale
                        // apply the true focal point math
                        viewportPan = (viewportPan - centroid) * scaleRatio + centroid + pan
                    },
                    onTwoFingerTap = {
                        performUndo()
                    },
                    onThreeFingerTap = {
                        performRedo()
                    },
                    allowSingleFingerPan = { downPos ->
                        // Drawing AND lasso are stylus-only, so with nothing selected the finger is
                        // always free to pan. With a selection it pans only when it lands clear of
                        // that selection — on or near it, the finger drags or resizes instead.
                        val isTextOnlySel = selectedElements.isNotEmpty() &&
                            selectedElements.all { it is com.nvemuri.parallelnotes.data.entities.TextElement }
                        if (selectedElements.isEmpty()) {
                            true
                        } else if (lassoPath.size > 2 && !isTextOnlySel) {
                            // A lasso selection is grabbed by its loop, not its bounding box, and
                            // that loop is what's drawn on screen — gate on the same polygon so the
                            // visible outline is exactly the boundary between panning and dragging.
                            !isPointInPolygon(screenToWorld(downPos), lassoPath)
                        } else {
                            val world = screenToWorld(downPos)
                            val bounds = selectedElements.drop(1)
                                .fold(selectedElements.first().boundingBox) { acc, el ->
                                    Rect(
                                        minOf(acc.left, el.minX), minOf(acc.top, el.minY),
                                        maxOf(acc.right, el.maxX), maxOf(acc.bottom, el.maxY)
                                    )
                                }
                            // Resize handles sit ~30px outside the box in screen space; keep that
                            // margin pannable-free so grabbing a handle never pans.
                            val margin = 30f / viewportScale
                            !bounds.inflate(margin).contains(world)
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                // Long-press on ImageElement or TextElement to trigger delete menu (finger touch only)
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (down.type != PointerType.Stylus) {
                        val canvasPos = screenToWorld(down.position)
                        val hitElement = canvasElements.firstOrNull {
                            (it is ImageElement || it is com.nvemuri.parallelnotes.data.entities.TextElement) && it.boundingBox.contains(canvasPos)
                        }
                        if (hitElement != null) {
                            val longPressResult = withTimeoutOrNull(500L) {
                                // Wait for pointer up or significant movement — either cancels long press
                                var pressed = true
                                while (pressed) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if ((change.position - down.position).getDistance() > 20f) return@withTimeoutOrNull Unit
                                    pressed = event.changes.any { it.pressed }
                                }
                                Unit // pointer released before timeout → not a long press
                            }
                            if (longPressResult == null) {
                                // Timeout elapsed = long press confirmed
                                if (hitElement is ImageElement) {
                                    imageToDelete = hitElement
                                } else if (hitElement is com.nvemuri.parallelnotes.data.entities.TextElement) {
                                    // Instantly delete text elements for now, or show a prompt.
                                    // Wait, let's just delete it directly since there's no menu.
                                    canvasElements = canvasElements.filterNot { it.id == hitElement.id }
                                    undoStack = undoStack + CanvasAction.RemoveElements(listOf(hitElement))
                                    redoStack = emptyList()
                                }
                            }
                        }
                    }
                }
            }
            .pointerInput(currentTool, removeJitterAmount, smoothCurrentStroke, arcSmoothing, pencolor, thickness, penStyle, selectedImportantCategory){
                awaitEachGesture {
                    // A stylus on a closed text box was already taken (and consumed) by the root box.
                    val down = awaitFirstDown()
                    down.consume()
                    canvasGesture(down, PointerEventPass.Main)
                }
            }
    ) {
        //draw the strokes and canvas elements with transform
        withTransform({
            translate(viewportPan.x, viewportPan.y)
            scale(viewportScale, viewportScale, Offset.Zero)
        }) {
            // Ruled lines go first so everything else draws on top of them.
            // Only the rows inside the visible viewport are drawn, since the canvas is unbounded.
            if (showRuledLines && RULED_LINE_SPACING * viewportScale >= 4f) {
                val worldLeft = -viewportPan.x / viewportScale
                val worldRight = (size.width - viewportPan.x) / viewportScale
                val worldTop = -viewportPan.y / viewportScale
                val worldBottom = (size.height - viewportPan.y) / viewportScale
                // keep lines a constant thickness on screen regardless of zoom
                val lineWidth = 1.dp.toPx() / viewportScale
                var y = floor(worldTop / RULED_LINE_SPACING) * RULED_LINE_SPACING
                while (y <= worldBottom) {
                    drawLine(
                        color = RULED_LINE_COLOR,
                        start = Offset(worldLeft, y),
                        end = Offset(worldRight, y),
                        strokeWidth = lineWidth
                    )
                    y += RULED_LINE_SPACING
                }
            }

            // Draw the strokes
            // efficient displaying with bitmap for completed strokes
            // bitmap chunked so for easier rerendering and expansion
            val trigger = cacheVersion
            // Only the tiles in view: drawing the rest keeps the whole note's tiles resident
            // on the GPU, which on a big note is hundreds of MB.
            val visibleWorld = Rect(
                -viewportPan.x / viewportScale, -viewportPan.y / viewportScale,
                (size.width - viewportPan.x) / viewportScale, (size.height - viewportPan.y) / viewportScale
            )
            activeChunks.values.forEach { chunk ->
                if (!chunk.bounds.overlaps(visibleWorld)) return@forEach
                drawImage(
                    image = chunk.bitmap.asImageBitmap(),
                    topLeft = Offset(chunk.bounds.left, chunk.bounds.top)
                )
            }

            // less efficient drawing with points for current stroke
            if (currentRawStroke.isNotEmpty()) {
                val strokeToDraw = if (smoothCurrentStroke && arcSmoothing) {
                    bezierSmoothStroke(currentRawStroke)
                } else {
                    currentRawStroke
                }
                val actualColor = if (currentTool == ActiveTool.IMPORTANT_PEN) {
                    if (selectedImportantCategory != null) Color(selectedImportantCategory!!.colorArgb) else Color(0xFFFFD700)
                } else pencolor

                val currentStroke = PenStroke(
                    id = "temp",
                    zIndex = 0f,
                    rawPoints = currentRawStroke,
                    points = strokeToDraw,
                    arcSmoothing = arcSmoothing,
                    thickness = thickness,
                    color = actualColor,
                    penStyle = if (currentTool == ActiveTool.IMPORTANT_PEN) PenStyle.SOLID else penStyle,
                    picture = Picture(),
                    minX = 0f,
                    minY = 0f,
                    maxX = 0f,
                    maxY = 0f
                ) //create temp stroke with empty pic to pass to drawStroke
                drawStroke(currentStroke, thickness)
            }
            //selected elements use more optimized picture movement
            drawIntoCanvas { canvas ->
                selectedElements.forEach { element ->
                    canvas.save()
                    canvas.translate(element.minX, element.minY)
                    canvas.nativeCanvas.drawPicture(element.picture)
                    canvas.restore()
                }
            }

            // Draw the lasso loop both while it is being drawn AND while the selection it made
            // is still held: the loop is literally the hit region for dragging the selection
            // (see the isPointInPolygon check at touch-down), so leaving it on screen shows
            // where you can grab. It travels with the ink, since drags translate lassoPath too.
            if (lassoPath.size > 1) {
                val path = Path().apply {
                    moveTo(lassoPath.first().x, lassoPath.first().y)
                    lassoPath.drop(1).forEach { lineTo(it.x, it.y) }
                    close() // Connect the end back to the start
                }

                val holdingSelection = selectedElements.isNotEmpty()

                // Draw a dashed line — tinted and a touch heavier once it marks a live selection.
                drawPath(
                    path = path,
                    color = if (holdingSelection) Color(0xFF1E88E5) else Color.Gray,
                    style = Stroke(
                        width = if (holdingSelection) 4f else 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )
                )
            }

            // Draw bounding box confirmation for Important Pen
            confirmedBoundingBox?.let { box ->
                val boxColor = confirmedCategoryColor ?: Color(0xFFFFD700)
                val threshold = 300f
                val padding = 8f

                // Draw outer threshold box (shows proximity area)
                drawRect(
                    color = boxColor.copy(alpha = 0.2f),
                    topLeft = Offset(box.left - threshold - padding, box.top - threshold - padding),
                    size = Size(box.width + threshold * 2 + padding * 2, box.height + threshold * 2 + padding * 2),
                    style = Stroke(
                        width = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                    )
                )

                // Draw inner bounding box (around actual stroke group with padding)
                drawRect(
                    color = boxColor,
                    topLeft = Offset(box.left - padding, box.top - padding),
                    size = Size(box.width + padding * 2, box.height + padding * 2),
                    style = Stroke(
                        width = 15f, //want this to be this thickness and to be solid
                    )
                )
            }
        }
        // non transformed things

        // Resize handles for image-only selections (drawn in screen space for constant visual size)
        if (selectedElements.isNotEmpty() && selectedElements.all { it is ImageElement || it is com.nvemuri.parallelnotes.data.entities.TextElement }) {
            val selBounds = selectedElements.drop(1).fold(selectedElements.first().boundingBox) { acc, el ->
                Rect(
                    minOf(acc.left, el.minX), minOf(acc.top, el.minY),
                    maxOf(acc.right, el.maxX), maxOf(acc.bottom, el.maxY)
                )
            }
            // During active resize, use the live preview rect so handles track the drag
            val displayBounds = if (resizingHandle != null && resizePreviewRect != null) resizePreviewRect!! else selBounds
            val tl = toScreen(Offset(displayBounds.left, displayBounds.top))
            val br = toScreen(Offset(displayBounds.right, displayBounds.bottom))
            val tm = Offset((tl.x + br.x) / 2f, tl.y)
            val bm = Offset((tl.x + br.x) / 2f, br.y)
            val ml = Offset(tl.x, (tl.y + br.y) / 2f)
            val mr = Offset(br.x, (tl.y + br.y) / 2f)
            val tr = Offset(br.x, tl.y)
            val bl = Offset(tl.x, br.y)

            // Selection outline
            drawRect(
                color = Color.Black,
                topLeft = tl,
                size = Size(br.x - tl.x, br.y - tl.y),
                style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f))
            )

            // Circular handles — text-only selections get only L/R since height is auto-managed
            val handleRadius = 14f
            val isTextOnlySelection = selectedElements.all { it is com.nvemuri.parallelnotes.data.entities.TextElement }
            val handlesToShow = if (isTextOnlySelection) listOf(ml, mr) else listOf(tl, tm, tr, ml, mr, bl, bm, br)
            handlesToShow.forEach { pos ->
                drawCircle(color = Color.White, radius = handleRadius, center = pos)
                drawCircle(color = Color.Black, radius = handleRadius, center = pos, style = Stroke(width = 3.5f))
            }
        }

        // move the cursor
        cursorPosition?.let { pos ->
            if (currentTool == ActiveTool.DRAW || currentTool == ActiveTool.IMPORTANT_PEN) {
                val cursorColor = if (currentTool == ActiveTool.IMPORTANT_PEN) {
                    if (selectedImportantCategory != null) Color(selectedImportantCategory!!.colorArgb) else Color(0xFFFFD700)
                } else Color.Black

                // A small, solid black dot
                drawCircle(
                    color = cursorColor,
                    radius = 5f,
                    center = pos,
                    style = Stroke(width = 2f)
                )
            } else if (currentTool == ActiveTool.ERASESTROKE) {
                // A large, semi-transparent circle matching your eraser radius in world units
                drawCircle(
                    color = Color.Gray,
                    radius = 50f * viewportScale, // Correctly scaled with viewport
                    center = pos,
                    alpha = 0.5f
                )
            }
        }
    }

    // Compose Text Element Overlay
    // Shared by the editor and the idle view — text elements must measure identically in both.
    val tableFont = com.nvemuri.parallelnotes.utils.tableMonospace()
    val textElementTextStyle = androidx.compose.ui.text.TextStyle(
        color = Color.Black,
        fontSize = textElementFontSize,
        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
    )
    val allTextElements = (canvasElements + selectedElements).filterIsInstance<com.nvemuri.parallelnotes.data.entities.TextElement>()
    val textMeasurer = androidx.compose.ui.text.rememberTextMeasurer()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = viewportPan.x
                translationY = viewportPan.y
                scaleX = viewportScale
                scaleY = viewportScale
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
            }
    ) {
        allTextElements.forEach { textEl ->
            val density = androidx.compose.ui.platform.LocalDensity.current
            // During an active resize drag, use the live preview rect so text reflows immediately
            val activeResize = resizingHandle != null && resizePreviewRect != null && resizeOriginalElements.any { it.id == textEl.id }
            val renderMinX = if (activeResize) resizePreviewRect!!.left else textEl.minX
            val renderWidth = if (activeResize) resizePreviewRect!!.width else textEl.displayWidth

            // A wrapped table row loses its column alignment, so the box widens to fit its
            // widest table line. Grow-only, like the auto-managed height, so a hand-resized
            // box is never shrunk. Measured in px, which is what world units are here.
            val tableWidth = remember(textEl.text) {
                textEl.text.lines()
                    .filter { com.nvemuri.parallelnotes.utils.isTableLine(it) }
                    .maxOfOrNull { line ->
                        textMeasurer.measure(
                            com.nvemuri.parallelnotes.utils.buildMarkdownAnnotatedString(line, tableFont),
                            textElementTextStyle,
                            softWrap = false
                        ).size.width
                    }
            }
            LaunchedEffect(tableWidth) {
                val needed = (tableWidth ?: return@LaunchedEffect) + 2 * textElementInsetPx + 8f
                val current = (canvasElements + selectedElements).firstOrNull { it.id == textEl.id }
                    as? com.nvemuri.parallelnotes.data.entities.TextElement ?: return@LaunchedEffect
                if (needed > current.displayWidth) {
                    val widened = current.copy(displayWidth = needed)
                    canvasElements = canvasElements.map { if (it.id == widened.id) widened else it }
                    selectedElements = selectedElements.map { if (it.id == widened.id) widened else it }
                }
            }
            val beginEdit: () -> Unit = {
                // Opening one box straight from another ends the
                // previous session, so it gets its own undo entry.
                if (editingTextElementId != textEl.id) {
                    // Without this the previous box was dropped from selectedElements below
                    // without ever going back into canvasElements.
                    if (selectedElements.none { it.id == textEl.id }) releaseOpenTextBox()
                    commitTextEdit()
                }
                editingTextElementId = textEl.id
                // Re-read the element instead of using the captured textEl. This
                // block is keyed on the id alone, so Compose never restarts it as
                // the text changes and textEl stays frozen at whatever it held on
                // first composition — seeding the editor from it reopened every
                // box showing its original placeholder text.
                val live = (canvasElements + selectedElements)
                    .filterIsInstance<com.nvemuri.parallelnotes.data.entities.TextElement>()
                    .firstOrNull { it.id == textEl.id }
                textEditOriginal = live
                val liveText = live?.text ?: textEl.text
                editingTextValue = androidx.compose.ui.text.input.TextFieldValue(
                    liveText,
                    androidx.compose.ui.text.TextRange(liveText.length)
                )
                // Move element into selectedElements so resize/drag handles appear
                val current = canvasElements.firstOrNull { it.id == textEl.id }
                if (current != null) {
                    canvasElements = canvasElements.filterNot { it.id == current.id }
                    selectedElements = listOf(current)
                    lassoTotalDx = 0f
                    lassoTotalDy = 0f
                }
            }
            Box(
                modifier = Modifier
                    .offset { androidx.compose.ui.unit.IntOffset(renderMinX.toInt(), textEl.minY.toInt()) }
                    // requiredWidth (not width) so the box can exceed the screen-width
                    // constraint and stay in sync with the canvas-drawn selection bounds.
                    // The Start-aligned unbounded wrap in front matters: on its own,
                    // requiredWidth *centers* a box wider than the screen within that
                    // constraint, shifting the text left of the selection rect by half the
                    // overflow.
                    .wrapContentWidth(align = Alignment.Start, unbounded = true)
                    .requiredWidth(with(density) { renderWidth.toDp() })
                    // Alignment.Top matters: wrapContentHeight defaults to CenterVertically.
                    // unbounded lets the *content* measure past the parent's max height, but
                    // this node's own height is still coerced back into that constraint, and
                    // the overflow is then split evenly above and below the center. So once a
                    // text box grew taller than the screen, its text drifted up out of the
                    // selection rect (which spans minY..minY+displayHeight) by half the
                    // overflow, leaving matching dead space at the bottom. Top-aligning pins
                    // the content's top to minY at any height.
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    // After wrapContentHeight so it floors the *content*, which is what
                    // onSizeChanged measures and what displayHeight (the selection rect) tracks.
                    .heightIn(min = with(density) { textEl.minHeight.toDp() })
                    .onSizeChanged { size ->
                        val newHeight = size.height.toFloat()
                        if (kotlin.math.abs(newHeight - textEl.displayHeight) > 1f) {
                            val updated = textEl.copy(displayHeight = newHeight)
                            canvasElements = canvasElements.map { if (it.id == textEl.id) updated else it }
                            selectedElements = selectedElements.map { if (it.id == textEl.id) updated else it }
                        }
                    }
                    .pointerInput(textEl.id) {
                        detectTapGestures(onDoubleTap = { beginEdit() })
                    }
                    .pointerInput(textEl.id + "_mouse") {
                        // A mouse / trackpad click edits the box directly — one click, like a
                        // text editor. Fingers and stylus keep the double tap.
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            if (!currentEvent.isFromMouseOrTouchpad() || currentEvent.buttons.isSecondaryPressed || currentEvent.buttons.isTertiaryPressed) return@awaitEachGesture
                            if (editingTextElementId == textEl.id) return@awaitEachGesture
                            val up = waitForUpOrCancellation(PointerEventPass.Initial)
                            if (up != null) beginEdit()
                        }
                    }
            ) {
                if (editingTextElementId == textEl.id) {
                    // The system selection menu is told to stay clear of the format bar.
                    val baseTextToolbar = androidx.compose.ui.platform.LocalTextToolbar.current
                    val avoidingTextToolbar = remember(baseTextToolbar) {
                        AvoidingTextToolbar(baseTextToolbar, root = { formatToolbarCoords[1] }, avoid = { formatToolbarCoords[0] })
                    }
                    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalTextToolbar provides avoidingTextToolbar) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = editingTextValue,
                        onValueChange = { newValue ->
                            val processedValue = com.nvemuri.parallelnotes.utils.handleMarkdownTextEdit(editingTextValue, newValue)
                            recordTextEditCheckpoint(editingTextValue, processedValue)
                            editingTextValue = processedValue
                            val updated = textEl.copy(text = processedValue.text)
                            canvasElements = canvasElements.map { if (it.id == textEl.id) updated else it }
                            selectedElements = selectedElements.map { if (it.id == textEl.id) updated else it }
                            // Record the exact list pushed so its echo back through
                            // loadedElements is recognised and ignored (see lastPushedElements).
                            // Without that, editing the only box in a note — canvasElements is
                            // empty while it's lifted — re-seeded a stale copy: a duplicate box.
                            val pushed = canvasElements + selectedElements
                            lastPushedElements = pushed
                            viewModel.updateCurrentElements(pushed)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(unbounded = true)
                            // Fill the box's minimum height so tapping its empty lower area
                            // still lands in the editor.
                            .heightIn(min = with(density) { textEl.minHeight.toDp() })
                            .focusRequester(textEditFocusRequester)
                            .background(Color.Transparent)
                            .padding(with(density) { textElementInsetPx.toDp() })
                            .onPreviewKeyEvent { event ->
                                if (event.key == Key.Tab && event.type == KeyEventType.KeyDown) {
                                    // Tab accepts a grey \command completion; in a table it moves between
                                    // cells instead of indenting.
                                    val newTextFieldValue = (if (event.isShiftPressed) null else com.nvemuri.parallelnotes.utils.acceptLatexSuggestion(editingTextValue))
                                        ?: com.nvemuri.parallelnotes.utils.moveToTableCell(editingTextValue, event.isShiftPressed)
                                        ?: com.nvemuri.parallelnotes.utils.handleTabIndent(editingTextValue, event.isShiftPressed)
                                    if (newTextFieldValue != null) {
                                        recordTextEditCheckpoint(editingTextValue, newTextFieldValue)
                                        editingTextValue = newTextFieldValue
                                        val updated = textEl.copy(text = newTextFieldValue.text)
                                        canvasElements = canvasElements.map { if (it.id == textEl.id) updated else it }
                                        selectedElements = selectedElements.map { if (it.id == textEl.id) updated else it }
                                        val pushed = canvasElements + selectedElements
                                        lastPushedElements = pushed
                                        viewModel.updateCurrentElements(pushed)
                                        return@onPreviewKeyEvent true
                                    }
                                }
                                false
                            },
                        textStyle = textElementTextStyle,
                        // Carries the grey \command completion, if one applies at the cursor.
                        visualTransformation = com.nvemuri.parallelnotes.utils.MarkdownVisualTransformation(
                            tableFont,
                            com.nvemuri.parallelnotes.utils.latexSuggestion(editingTextValue)
                        )
                    )
                    }
                } else {
                    // Idle rendering is the *same* AnnotatedString the editor shows, drawn with
                    // the same style and modifiers, so exiting edit mode changes nothing visually
                    // and the measured height stays stable.
                    Text(
                        text = com.nvemuri.parallelnotes.utils.buildMarkdownAnnotatedString(textEl.text, tableFont),
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(unbounded = true)
                            .background(Color.Transparent)
                            .padding(with(density) { textElementInsetPx.toDp() }),
                        style = textElementTextStyle
                    )
                }
            }
        }
    }

    // Drag handle + formatting toolbar for the open text box. Drawn in *screen* space (outside
    // the zoomed overlay above) so the buttons stay finger-sized at any zoom, and pinned just
    // above the box's top-left corner, kept on screen.
    val editingTextEl = selectedElements.firstOrNull { it.id == editingTextElementId }
        as? com.nvemuri.parallelnotes.data.entities.TextElement
    if (editingTextEl != null) {
        val boxScreenLeft = editingTextEl.minX * viewportScale + viewportPan.x
        val boxScreenTop = editingTextEl.minY * viewportScale + viewportPan.y
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.layout { measurable, constraints ->
                val placeable = measurable.measure(androidx.compose.ui.unit.Constraints())
                val gap = 8.dp.roundToPx()
                val maxX = (constraints.maxWidth - placeable.width - gap).coerceAtLeast(gap)
                val x = boxScreenLeft.roundToInt().coerceIn(gap, maxX)
                val y = (boxScreenTop.roundToInt() - placeable.height - gap).coerceAtLeast(gap)
                // Report a size that reaches the placed content, so it stays inside this
                // node's bounds for hit testing. The empty area has no pointer input.
                layout(
                    constraints.constrainWidth(x + placeable.width),
                    constraints.constrainHeight(y + placeable.height)
                ) { placeable.place(x, y) }
            }
        ) {
            // Pill drag handle — sized for a fingertip; this is the only way to move an open box.
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(22.dp)
                    .background(Color.DarkGray.copy(alpha = 0.7f), RoundedCornerShape(50))
                    .onGloballyPositioned { formatToolbarCoords[2] = it }
                    .pointerInput(editingTextEl.id + "_drag") {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            // The handle lives in screen space; the box moves in world space.
                            val dx = dragAmount.x / viewportScale
                            val dy = dragAmount.y / viewportScale
                            val id = editingTextElementId
                            selectedElements = selectedElements.map { el ->
                                if (el.id == id) el.translate(dx, dy) else el
                            }
                            lassoTotalDx += dx
                            lassoTotalDy += dy
                        }
                    }
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray),
                modifier = Modifier.onGloballyPositioned {
                    formatToolbarCoords[0] = it
                    formatToolbarCoords[1] = it.findRootCoordinates()
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    @Composable
                    fun FormatButton(
                        icon: androidx.compose.ui.graphics.vector.ImageVector,
                        label: String,
                        op: (androidx.compose.ui.text.input.TextFieldValue) -> androidx.compose.ui.text.input.TextFieldValue
                    ) {
                        IconButton(
                            onClick = {
                                // A mouse/trackpad press makes the text field collapse its
                                // selection before the click lands; use the value as it was
                                // when the button was pressed, if the text hasn't changed since.
                                val pressed = formatPressSnapshot[0]
                                formatPressSnapshot[0] = null
                                applyTextFormatting(
                                    pressed?.takeIf { it.text == editingTextValue.text } ?: editingTextValue,
                                    op
                                )
                            },
                            // Never take focus from the text field, or the keyboard drops.
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                        formatPressSnapshot[0] = editingTextValue
                                    }
                                }
                                .size(40.dp)
                                .focusProperties { canFocus = false }
                        ) {
                            Icon(icon, contentDescription = label, tint = Color.Black)
                        }
                    }
                    FormatButton(Icons.Filled.FormatBold, "Bold") { com.nvemuri.parallelnotes.utils.toggleInlineMarker(it, "**") }
                    FormatButton(Icons.Filled.FormatItalic, "Italic") { com.nvemuri.parallelnotes.utils.toggleInlineMarker(it, "*") }
                    FormatButton(Icons.Filled.FormatStrikethrough, "Strikethrough") { com.nvemuri.parallelnotes.utils.toggleInlineMarker(it, "~~") }
                    FormatButton(Icons.Filled.Code, "Code") { com.nvemuri.parallelnotes.utils.toggleInlineMarker(it, "`") }
                    FormatButton(Icons.Filled.Title, "Heading") { com.nvemuri.parallelnotes.utils.cycleHeading(it) }
                    FormatButton(Icons.AutoMirrored.Filled.FormatListBulleted, "Bulleted list") { com.nvemuri.parallelnotes.utils.toggleBulletList(it) }
                    FormatButton(Icons.Filled.FormatListNumbered, "Numbered list") { com.nvemuri.parallelnotes.utils.toggleNumberedList(it) }
                    // In a table these step between cells — the soft keyboard has no Tab key.
                    FormatButton(Icons.AutoMirrored.Filled.FormatIndentDecrease, "Outdent") {
                        com.nvemuri.parallelnotes.utils.moveToTableCell(it, backwards = true)
                            ?: com.nvemuri.parallelnotes.utils.indentLines(it, outdent = true)
                    }
                    FormatButton(Icons.AutoMirrored.Filled.FormatIndentIncrease, "Indent") {
                        com.nvemuri.parallelnotes.utils.moveToTableCell(it, backwards = false)
                            ?: com.nvemuri.parallelnotes.utils.indentLines(it, outdent = false)
                    }
                    // Inserts a table, or adds a row when the cursor is already in one.
                    FormatButton(Icons.Filled.TableChart, "Table") {
                        if (com.nvemuri.parallelnotes.utils.isInTable(it)) com.nvemuri.parallelnotes.utils.addTableRow(it) ?: it
                        else com.nvemuri.parallelnotes.utils.insertTable(it)
                    }
                    // Column buttons, only while the cursor is in a table.
                    if (com.nvemuri.parallelnotes.utils.isInTable(editingTextValue)) {
                        FormatButton(TableIcons.AddColumn, "Add column") {
                            com.nvemuri.parallelnotes.utils.addTableColumn(it) ?: it
                        }
                        // Hidden for a one-column table, which can't lose its last column.
                        if (com.nvemuri.parallelnotes.utils.tableColumnCount(editingTextValue) > 1) {
                            FormatButton(TableIcons.DeleteColumn, "Delete column") {
                                com.nvemuri.parallelnotes.utils.deleteTableColumn(it) ?: it
                            }
                        }
                    }
                }
            }
        }
    }

    AnimatedVisibility(
        visible = feedbackMessage != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 64.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.7f),
            shadowElevation = 4.dp
        ) {
            Text(
                text = feedbackMessage ?: "",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }

    // Delete image dialog (triggered by long press)
    imageToDelete?.let { image ->
        AlertDialog(
            onDismissRequest = { imageToDelete = null },
            title = { Text("Delete Image") },
            text = { Text("Remove this image from the canvas?") },
            confirmButton = {
                TextButton(onClick = {
                    val dirtyKeys = getOverlappingChunkKeys(image.boundingBox, CHUNK_SIZE)
                    canvasElements = canvasElements.filterNot { it.id == image.id }
                    undoStack = undoStack + CanvasAction.RemoveElements(listOf(image))
                    redoStack = emptyList()
                    rebuildTargetedChunks(canvasElements, dirtyKeys)
                    imageToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { imageToDelete = null }) { Text("Cancel") }
            }
        )
    }
}
}

@Composable
fun ImportantPenMenu(viewModel: NoteViewModel) {
    val categories by viewModel.importantCategories.collectAsState()
    val selectedCategory by viewModel.selectedImportantCategory.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(3.dp, Color.Black),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier.width(300.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Categories", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            // Default "Important" category (pseudo-category)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectImportantCategory(null) }
                    .background(if (selectedCategory == null) Color.LightGray else Color.Transparent)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(24.dp).background(Color(0xFFFFD700), CircleShape))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Default")
            }

            categories.forEach { category ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectImportantCategory(category) }
                        .background(if (selectedCategory?.name == category.name) Color.LightGray else Color.Transparent)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(24.dp).background(Color(category.colorArgb), CircleShape))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(category.name, modifier = Modifier.weight(1f))
                    IconButton(onClick = { viewModel.deleteImportantCategory(category) }) {
                        Icon(painterResource(Res.drawable.erase), contentDescription = "Delete", modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("Create New Category")
            }
        }
    }

    if (showCreateDialog) {
        CreateCategoryDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, color ->
                viewModel.createImportantCategory(name, color.toArgb())
            }
        )
    }
}

@Composable
fun CreateCategoryDialog(onDismiss: () -> Unit, onConfirm: (String, Color) -> Unit) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(Color.Red) }
    val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Cyan, Color.Magenta, Color.Yellow, Color.Gray, Color.Black)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Category") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                Spacer(modifier = Modifier.height(16.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.height(100.dp)) {
                    items(colors) { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .padding(4.dp)
                                .background(color, CircleShape)
                                .border(if (selectedColor == color) 2.dp else 0.dp, Color.Black, CircleShape)
                                .clickable { selectedColor = color }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, selectedColor); onDismiss() }) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PenCustomizationPanel(
    style: PenStyle, onStyleChange: (PenStyle) -> Unit,
    thickness: Float, onThicknessChange: (Float) -> Unit,
    arcSmoothing: Boolean, onArcSmoothingChange: (Boolean) -> Unit,
    jitterAmount: Float, onJitterChange: (Float) -> Unit,
    onColorPickerClick: () -> Unit,
    smoothCurrentStroke: Boolean,
    onSmoothChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(3.dp, Color.Black),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier.padding(start = 16.dp) // Space between toolbar and menu[p

    ) {
        Row(modifier = Modifier.padding(24.dp)) {

            // --- LEFT SIDE: Pen Styles ---
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(end = 32.dp)
            ) {
                // TODO: Swap these basic Text buttons with your SVG Icon buttons
                Button(
                    onClick = { onStyleChange(PenStyle.SOLID) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (style == PenStyle.SOLID) Color.LightGray else Color.Transparent,
                        contentColor = Color.Black
                    )
                ) { Text("Solid") }

                Button(
                    onClick = { onStyleChange(PenStyle.DASHED) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (style == PenStyle.DASHED) Color.LightGray else Color.Transparent,
                        contentColor = Color.Black
                    )
                ) { Text("Dash") }

                Button(
                    onClick = { onStyleChange(PenStyle.HIGHLIGHTER) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (style == PenStyle.HIGHLIGHTER) Color.LightGray else Color.Transparent,
                        contentColor = Color.Black
                    )
                ) { Text("Highlighter") }
            }

            // --- RIGHT SIDE: Settings ---
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                // Thickness Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Thickness", modifier = Modifier.width(130.dp), fontWeight = FontWeight.Bold)
                    Slider(
                        value = thickness,
                        onValueChange = onThicknessChange,
                        valueRange = 10f..80f, // Expanded range for zoomed out view
                        modifier = Modifier.width(120.dp)
                    )
                    Text(
                        thickness.roundToInt().toString(),
                        modifier = Modifier.width(32.dp).padding(start = 8.dp)
                    )
                }

                // Color Picker Icon
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Color", modifier = Modifier.width(130.dp), fontWeight = FontWeight.Bold)
                    // Draws a rainbow circle using a sweep gradient
                    Canvas(
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { onColorPickerClick() }
                    ) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                            )
                        )
                    }
                }

                // Arc Smoothing Toggle
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Arc Smoothing", modifier = Modifier.width(130.dp), fontWeight = FontWeight.Bold)
                    Switch(
                        checked = arcSmoothing,
                        onCheckedChange = onArcSmoothingChange,
                        colors = SwitchDefaults.colors(checkedTrackColor = Color.Black)
                    )
                }

                //smoothing for current stroke
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Smooth Current Stroke", modifier = Modifier.width(130.dp), fontWeight = FontWeight.Bold)
                    Switch(
                        checked = smoothCurrentStroke && arcSmoothing,
                        onCheckedChange = onSmoothChange,
                        colors = SwitchDefaults.colors(checkedTrackColor = Color.Black)
                    )
                }

                // Remove Jitter Slider
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Remove Jitter", modifier = Modifier.width(130.dp), fontWeight = FontWeight.Bold)
                    Slider(
                        value = jitterAmount,
                        onValueChange = onJitterChange,
                        valueRange = 0f..50f,
                        modifier = Modifier.width(120.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ColorToolbar(
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = listOf(
        Color.Black, Color.Blue, Color.Red, Color.Green, Color.Yellow, Color.DarkGray, Color.LightGray, Color.White,
        Color(0xFFE91E63), // Pink
        Color(0xFFFF9800), // Orange
        Color(0xFF4CAF50), // Lighter Green
        Color.Cyan, Color.Magenta, Color(0xFF9C27B0) // Purple
    )

    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    // Auto-scroll to keep the active color visible when it changes (e.g. on pen style switch).
    LaunchedEffect(currentColor) {
        val index = colors.indexOf(currentColor)
        if (index >= 0) {
            with(density) {
                val itemPx = (28.dp + 6.dp).toPx()       // item height + spacing
                val paddingPx = 6.dp.toPx()               // Column top padding
                val itemCenterPx = paddingPx + index * itemPx + 14.dp.toPx()
                val viewportPx = 150.dp.toPx()
                val target = (itemCenterPx - viewportPx / 2f).coerceAtLeast(0f).toInt()
                scrollState.animateScrollTo(target)
            }
        }
    }

    Surface(
        modifier = modifier
            .width(72.dp)
            .height(150.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        border = BorderStroke(2.dp, Color.Black)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 6.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (currentColor == color) 3.dp else 1.dp,
                            color = if (currentColor == color) Color.Black else Color.Gray,
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(color) }
                )
            }
        }
    }
}

@Composable
fun PresetColorPickerDialog(
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit
) {
    // Define your curated palette here
    val presetColors = listOf(
        Color.Black, Color.Blue, Color.Red, Color.Green, Color.Yellow, Color.DarkGray, Color.LightGray, Color.White,
         Color(0xFFE91E63), // Pink
        Color(0xFFFF9800), // Orange
          Color(0xFF4CAF50), // Lighter Green
         Color.Cyan, Color.Magenta, Color(0xFF9C27B0) // Purple
    )

    AlertDialog(
        onDismissRequest = onDismiss, // Closes if the user taps outside the dialog
        title = { Text("Select Pen Color") },
        text = {
            // Creates a grid with exactly 4 columns
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items(presetColors) { color ->
                    // Each color is a simple circular Box
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape) // Makes the square Box a perfect circle
                            .background(color)
                            .clickable {
                                onColorSelected(color)
                                onDismiss() // Close the dialog after selection
                            }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun RenameNoteDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(currentTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Note") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text("Note Title") }
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(text)
                    onDismiss()
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
