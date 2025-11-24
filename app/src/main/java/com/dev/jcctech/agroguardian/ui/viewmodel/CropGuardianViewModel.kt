package com.dev.jcctech.agroguardian.ui.viewmodel

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import org.json.JSONArray
import java.nio.ByteOrder
import androidx.core.graphics.scale
import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecordEntity
import com.dev.jcctech.agroguardian.data.repository.cropguardian.CropGuardianRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CropGuardianViewModel(
    private val context: Context,
    private val repository: CropGuardianRepository
) : ViewModel() {

    private val interpreter: Interpreter by lazy {
        val modelBuffer = FileUtil.loadMappedFile(context, "model_int8.tflite")
        Interpreter(modelBuffer)
    }

    private val labels: List<String> by lazy {
        val jsonString = context.assets.open("labels.json").bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(jsonString)
        List(jsonArray.length()) { i -> jsonArray.getString(i) }
    }

    private val _liveResult = MutableStateFlow("Analizando...")
    val liveResult: StateFlow<String> = _liveResult

    val history: StateFlow<List<DiagnosisRecordEntity>> =
        repository.getDiagnosisHistory()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun analyzeFrame(bytes: ByteArray) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                runInference(bytes)
            }
            _liveResult.value = result
        }
    }

    fun analyzeImageUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: return@withContext "Error leyendo imagen"
                runInference(bytes)
            }
            _liveResult.value = result
        }
    }

    private fun runInference(bytes: ByteArray): String {
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            ?: return "Error: imagen inválida"
        val scaled = bitmap.scale(224, 224)

        val inputSize = 224 * 224 * 3
        val inputBuffer = ByteBuffer.allocateDirect(inputSize).order(ByteOrder.nativeOrder())

        val pixels = IntArray(224 * 224)
        scaled.getPixels(pixels, 0, 224, 0, 0, 224, 224)

        var idx = 0
        for (y in 0 until 224) {
            for (x in 0 until 224) {
                val pixel = pixels[idx++]
                val r = (pixel shr 16 and 0xFF)
                val g = (pixel shr 8 and 0xFF)
                val b = (pixel and 0xFF)

                // Para int8 se meten directamente como bytes 0–255
                inputBuffer.put(r.toByte())
                inputBuffer.put(g.toByte())
                inputBuffer.put(b.toByte())
            }
        }
        inputBuffer.rewind()

        val outputBuffer = ByteBuffer.allocateDirect(labels.size)
            .order(ByteOrder.nativeOrder())

        interpreter.run(inputBuffer, outputBuffer)

        val outputArray = ByteArray(labels.size)
        outputBuffer.rewind()
        outputBuffer.get(outputArray)

        val probs = outputArray.map { it.toInt() and 0xFF }
        val maxIndex = probs.indices.maxByOrNull { probs[it] } ?: -1
        val score = probs[maxIndex]

        val scorePercent = score / 255f * 100

        return "Detectado: ${labels[maxIndex]} (score=${"%.2f".format(scorePercent)}%)"
    }

    fun saveDiagnosis(uri: Uri, result: String) {
        val record = DiagnosisRecordEntity(
            imageUri = uri.toString(),
            diagnosis = result,
            timestamp = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.insertDiagnosis(record)
        }
    }
}