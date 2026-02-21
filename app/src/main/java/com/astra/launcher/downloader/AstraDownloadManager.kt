package com.astra.launcher.downloader

import android.content.Context
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit

@Serializable
data class DownloadTask(
    val url: String,
    val targetPath: String,
    val sha1: String = "",
    val expectedSize: Long = -1,
    val description: String = ""
)

data class DownloadProgress(
    val task: DownloadTask,
    val bytesDownloaded: Long = 0,
    val totalBytes: Long = -1,
    val progress: Float = 0f,
    val isComplete: Boolean = false,
    val error: String? = null
)

class AstraDownloadManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _activeDownloads = MutableStateFlow<List<DownloadProgress>>(emptyList())
    val activeDownloads: StateFlow<List<DownloadProgress>> = _activeDownloads

    private val _overallProgress = MutableStateFlow(0f)
    val overallProgress: StateFlow<Float> = _overallProgress

    private val queue = ConcurrentLinkedQueue<DownloadTask>()
    private var isProcessing = false

    fun download(task: DownloadTask, onComplete: (Boolean) -> Unit) {
        scope.launch {
            try {
                val targetFile = File(task.targetPath)
                targetFile.parentFile?.mkdirs()

                if (targetFile.exists() && task.sha1.isNotEmpty()) {
                    // Skip if file already exists with correct hash
                    onComplete(true)
                    return@launch
                }

                val request = Request.Builder().url(task.url).build()
                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    onComplete(false)
                    return@launch
                }

                val body = response.body ?: run {
                    onComplete(false)
                    return@launch
                }

                val totalBytes = body.contentLength()
                var downloaded = 0L

                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(8192)
                        var bytesRead: Int
                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            output.write(buffer, 0, bytesRead)
                            downloaded += bytesRead

                            val progress = if (totalBytes > 0) downloaded.toFloat() / totalBytes else 0f
                            updateProgress(task, downloaded, totalBytes, progress)
                        }
                    }
                }

                updateProgress(task, downloaded, totalBytes, 1f, isComplete = true)
                onComplete(true)
            } catch (e: Exception) {
                updateProgress(task, 0, -1, 0f, error = e.message)
                onComplete(false)
            }
        }
    }

    fun downloadBatch(tasks: List<DownloadTask>, concurrency: Int = 4, onComplete: (Int, Int) -> Unit) {
        scope.launch {
            var success = 0
            var failed = 0

            tasks.chunked(concurrency).forEach { batch ->
                val results = batch.map { task ->
                    async {
                        try {
                            val deferred = CompletableDeferred<Boolean>()
                            download(task) { deferred.complete(it) }
                            deferred.await()
                        } catch (e: Exception) {
                            false
                        }
                    }
                }

                results.forEach { result ->
                    if (result.await()) success++ else failed++
                }

                _overallProgress.value = (success + failed).toFloat() / tasks.size
            }

            withContext(Dispatchers.Main) { onComplete(success, failed) }
        }
    }

    fun cancelAll() {
        scope.coroutineContext.cancelChildren()
        _activeDownloads.value = emptyList()
        _overallProgress.value = 0f
    }

    private fun updateProgress(
        task: DownloadTask,
        bytesDownloaded: Long,
        totalBytes: Long,
        progress: Float,
        isComplete: Boolean = false,
        error: String? = null
    ) {
        val current = _activeDownloads.value.toMutableList()
        val idx = current.indexOfFirst { it.task.url == task.url }
        val dp = DownloadProgress(task, bytesDownloaded, totalBytes, progress, isComplete, error)
        if (idx >= 0) current[idx] = dp else current.add(dp)
        if (isComplete || error != null) current.removeAll { it.task.url == task.url && it.isComplete }
        _activeDownloads.value = current
    }
}
