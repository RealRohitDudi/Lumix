package com.lumix.app

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.transformer.ClippingConfiguration
import com.google.android.exoplayer2.transformer.EditedMediaItem
import com.google.android.exoplayer2.transformer.TransformationException
import com.google.android.exoplayer2.transformer.Transformer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val app: Application
) : ViewModel() {
    val startMs = MutableLiveData<Long>(0L)
    val endMs = MutableLiveData<Long>(0L)
    val exportState = MutableLiveData<ExportState>()

    fun exportTrimmed(context: Context, sourceUri: Uri, startMs: Long, endMs: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                exportState.postValue(ExportState.InProgress(0f))

                val editedItem = EditedMediaItem.Builder(MediaItem.fromUri(sourceUri))
                    .setClippingConfiguration(
                        ClippingConfiguration.Builder()
                            .setRelativeToDefaultPosition(true)
                            .setStartUs(TimeUnit.MILLISECONDS.toMicros(startMs))
                            .setEndUs(TimeUnit.MILLISECONDS.toMicros(endMs))
                            .build()
                    ).build()

                val outputFile = File(context.getExternalFilesDir(null), "lumix_export_${System.currentTimeMillis()}.mp4")
                val transformer = Transformer.Builder(context).build()

                val listener = object : Transformer.Listener {
                    override fun onCompleted() { exportState.postValue(ExportState.Success(outputFile.absolutePath)) }
                    override fun onError(exception: TransformationException) { exportState.postValue(ExportState.Failed(exception)) }
                    override fun onProgress(progress: Float) { exportState.postValue(ExportState.InProgress(progress)) }
                }

                transformer.startTransformation(editedItem, outputFile, listener)
            } catch (e: Exception) {
                exportState.postValue(ExportState.Failed(e))
            }
        }
    }
}

sealed class ExportState {
    data class InProgress(val progress: Float): ExportState()
    data class Success(val file: String): ExportState()
    data class Failed(val error: Throwable): ExportState()
}
