package com.nvemuri.parallelnotes

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import com.nvemuri.parallelnotes.data.AppDatabase
import com.nvemuri.parallelnotes.data.entities.PenStroke
import com.nvemuri.parallelnotes.data.entities.SerializableElement
import com.nvemuri.parallelnotes.data.toCanvasElement
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Standalone test for ML Kit Digital Ink Recognition.
 *
 * Run via: ./gradlew connectedAndroidTest --tests "*.InkRecognitionTest"
 * Or run the single test method from Android Studio.
 *
 * Results are printed to logcat (tag: InkRecognitionTest) and to test stdout.
 * Requires network on first run to download the en-US recognition model (~5 MB).
 */
@RunWith(AndroidJUnit4::class)
class InkRecognitionTest {

    companion object {
        private const val TAG = "InkRecognitionTest"

        // Set to a specific noteId to test that note, or leave empty to use the most recent note.
        private const val TARGET_NOTE_ID = ""

        // How many recognition candidates to print.
        private const val TOP_N = 10

        // BCP-47 language tag for the recognition model.
        private const val LANGUAGE_TAG = "en-US"
    }

    @Test
    fun recognizeHandwritingInNote() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // ── 1. List available notes ──────────────────────────────────────────
        val db = AppDatabase.getDatabase(context)
        val allNotes = db.noteDao().getAllNotes().first() // sorted by lastModified DESC

        if (allNotes.isEmpty()) {
            println("=== No notes found. Open the app and draw something first. ===")
            Log.w(TAG, "No notes found in database.")
            return@runBlocking
        }

        println("\n=== Available Notes ===")
        allNotes.forEach { note ->
            println("  id=${note.noteId.take(8)}…  \"${note.title}\"  folder=${note.folder}")
        }

        val targetNote = if (TARGET_NOTE_ID.isNotEmpty()) {
            allNotes.find { it.noteId == TARGET_NOTE_ID }
                ?: run {
                    println("=== Note '$TARGET_NOTE_ID' not found ===")
                    Log.e(TAG, "Note '$TARGET_NOTE_ID' not found.")
                    return@runBlocking
                }
        } else {
            allNotes.first()
        }

        println("\nTesting note: \"${targetNote.title}\"  (id=${targetNote.noteId})")
        Log.i(TAG, "Testing note: \"${targetNote.title}\" id=${targetNote.noteId}")

        // ── 2. Load strokes from the JSON canvas file ────────────────────────
        val canvasFile = File(context.filesDir, "${targetNote.noteId}.json")
        if (!canvasFile.exists()) {
            println("=== Canvas file not found: ${canvasFile.absolutePath} ===")
            Log.e(TAG, "Canvas file not found: ${canvasFile.absolutePath}")
            return@runBlocking
        }

        val canvasElements = run {
            val json = canvasFile.readText()
            val serialized = Json.decodeFromString<List<SerializableElement>>(json)
            serialized.map { it.toCanvasElement(context) }
        }

        val penStrokes = canvasElements.filterIsInstance<PenStroke>()
        if (penStrokes.isEmpty()) {
            println("=== No pen strokes found in this note ===")
            Log.w(TAG, "No pen strokes in note ${targetNote.noteId}")
            return@runBlocking
        }

        println("Loaded ${penStrokes.size} pen stroke(s), " +
            "${penStrokes.sumOf { it.points.size }} total smoothed points")
        Log.i(TAG, "${penStrokes.size} strokes, ${penStrokes.sumOf { it.points.size }} points")

        // ── 3. Convert to ML Kit Ink ─────────────────────────────────────────
        val ink = buildInk(penStrokes)

        // ── 4. Download the recognition model if needed ──────────────────────
        val modelIdentifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag(LANGUAGE_TAG)
            ?: run {
                println("=== No model found for language tag: $LANGUAGE_TAG ===")
                Log.e(TAG, "No model identifier for $LANGUAGE_TAG")
                return@runBlocking
            }

        val model = DigitalInkRecognitionModel.builder(modelIdentifier).build()
        val modelManager = RemoteModelManager.getInstance()

        val alreadyDownloaded = Tasks.await(modelManager.isModelDownloaded(model))
        if (!alreadyDownloaded) {
            println("Downloading $LANGUAGE_TAG model (requires network, ~5 MB)…")
            Log.i(TAG, "Downloading model…")
            Tasks.await(
                modelManager.download(model, DownloadConditions.Builder().build()),
                120, TimeUnit.SECONDS
            )
            println("Model downloaded.")
            Log.i(TAG, "Model downloaded.")
        } else {
            println("Model already on device.")
        }

        // ── 5. Run recognition ───────────────────────────────────────────────
        println("Running recognition…")
        Log.i(TAG, "Running recognition…")

        val recognizer = DigitalInkRecognition.getClient(
            DigitalInkRecognizerOptions.builder(model).build()
        )
        val result = Tasks.await(recognizer.recognize(ink), 60, TimeUnit.SECONDS)
        recognizer.close()

        // ── 6. Print results ─────────────────────────────────────────────────
        println("\n══════════════ RECOGNITION RESULTS ══════════════")
        println("Note : \"${targetNote.title}\"")
        println("Model: $LANGUAGE_TAG")
        println("Strokes: ${penStrokes.size}  |  Points: ${ink.strokes.sumOf { it.points.size }}")
        println()

        if (result.candidates.isEmpty()) {
            println("  ⚠  No candidates returned — model may not be confident.")
            println("     Tips: draw on a white background, use clear letterforms,")
            println("     and ensure strokes have correct temporal ordering.")
            Log.w(TAG, "No candidates returned.")
        } else {
            println("Top ${minOf(TOP_N, result.candidates.size)} candidates:")
            result.candidates.take(TOP_N).forEachIndexed { i, candidate ->
                val score = candidate.score?.let { "%.4f".format(it) } ?: "N/A"
                val line = "  ${i + 1}. \"${candidate.text}\"  (score: $score)"
                println(line)
                Log.i(TAG, line)
            }
        }
        println("═════════════════════════════════════════════════\n")
    }

    /**
     * Converts a list of PenStrokes to an ML Kit Ink object.
     *
     * Strokes are kept in their original canvas coordinate space — ML Kit
     * normalizes coordinates internally, so the scale does not affect accuracy.
     *
     * For strokes loaded from disk (timestampMs == 0), synthetic monotonic
     * timestamps are assigned so ML Kit can determine stroke ordering.
     */
    private fun buildInk(strokes: List<PenStroke>): Ink {
        val inkBuilder = Ink.builder()
        var syntheticBase = 1_000L // non-zero start so 0-check below is clean

        strokes.sortedBy { it.zIndex }.forEach { penStroke ->
            val strokeBuilder = Ink.Stroke.builder()
            val hasRealTimestamps = penStroke.points.any { it.timestampMs > 0L }

            penStroke.points.forEachIndexed { idx, point ->
                val t = when {
                    hasRealTimestamps && point.timestampMs > 0L -> point.timestampMs
                    hasRealTimestamps -> syntheticBase + idx * 10L  // fill gaps
                    else -> syntheticBase + idx * 10L                // all synthetic
                }
                strokeBuilder.addPoint(Ink.Point.create(point.offset.x, point.offset.y, t))
            }

            if (!hasRealTimestamps) {
                syntheticBase += penStroke.points.size * 10L + 200L // gap between strokes
            } else {
                val lastTs = penStroke.points.maxOf { it.timestampMs }
                if (lastTs > syntheticBase) syntheticBase = lastTs + 200L
            }

            inkBuilder.addStroke(strokeBuilder.build())
        }

        return inkBuilder.build()
    }
}
