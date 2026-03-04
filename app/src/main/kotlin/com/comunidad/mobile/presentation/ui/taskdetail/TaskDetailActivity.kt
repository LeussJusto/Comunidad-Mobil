package com.comunidad.mobile.presentation.ui.taskdetail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.comunidad.mobile.databinding.ActivityTaskDetailBinding
import com.comunidad.mobile.presentation.ui.evidencelist.EvidenceListActivity
import com.comunidad.mobile.presentation.ui.taskdetail.adapter.EvidencesAdapter
import com.comunidad.mobile.presentation.ui.taskdetail.adapter.IncidentsAdapter
import com.comunidad.mobile.presentation.ui.taskdetail.adapter.PendingEvidencesAdapter
import com.example.comunidadfrontmobile.core.network.RetrofitClient
import com.example.comunidadfrontmobile.core.util.MediaCaptureHelper
import com.example.comunidadfrontmobile.data.local.LocalTaskRepository
import com.example.comunidadfrontmobile.data.local.database.AppDatabase
import com.example.comunidadfrontmobile.data.remote.api.TaskApiService
import com.example.comunidadfrontmobile.data.repository.TaskRepositoryImpl
import com.example.comunidadfrontmobile.domain.model.TaskDetail
import com.example.comunidadfrontmobile.domain.model.TaskStatus
import com.example.comunidadfrontmobile.domain.usecase.task.GetTaskDetailUseCase
import com.example.comunidadfrontmobile.domain.usecase.task.GetTaskEvidencesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityTaskDetailBinding
    private lateinit var evidencesAdapter: EvidencesAdapter
    private lateinit var pendingEvidencesAdapter: PendingEvidencesAdapter
    private lateinit var pendingIncidentsAdapter: PendingEvidencesAdapter
    private lateinit var incidentsAdapter: IncidentsAdapter
    private lateinit var getTaskDetailUseCase: GetTaskDetailUseCase
    private lateinit var getTaskEvidencesUseCase: GetTaskEvidencesUseCase
    private lateinit var taskApiService: TaskApiService
    private lateinit var mediaCaptureHelper: MediaCaptureHelper
    private lateinit var localTaskRepository: LocalTaskRepository
    private var taskId: String? = null
    private var currentTask: TaskDetail? = null
    private val pendingEvidences = mutableListOf<PendingEvidence>()
    private val pendingIncidents = mutableListOf<PendingEvidence>()
    private var isCapturingVoucher = false
    
    companion object {
        private const val TAG = "TaskDetailActivity"
    }
    
    // Activity Result Launchers
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        mediaCaptureHelper.onCameraResult(success)
    }
    
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        mediaCaptureHelper.onCameraPermissionResult(granted)
    }
    
    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        mediaCaptureHelper.onAudioPermissionsResult(permissions)
    }
    
    private val videoLauncher = registerForActivityResult(
        ActivityResultContracts.CaptureVideo()
    ) { success ->
        mediaCaptureHelper.onVideoResult(success)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Inicializar dependencias
        val taskRepository = TaskRepositoryImpl(this)
        getTaskDetailUseCase = GetTaskDetailUseCase(taskRepository)
        getTaskEvidencesUseCase = GetTaskEvidencesUseCase(taskRepository)
        taskApiService = RetrofitClient.getAuthenticatedClient(this).create(TaskApiService::class.java)
        
        // Inicializar Room Database y LocalTaskRepository
        val database = AppDatabase.getDatabase(this)
        localTaskRepository = LocalTaskRepository(
            pendingEvidenceDao = database.pendingEvidenceDao(),
            taskCacheDao = database.taskCacheDao()
        )
        
        // Inicializar MediaCaptureHelper
        mediaCaptureHelper = MediaCaptureHelper(
            activity = this,
            onPhotoCapture = { uri, file -> handlePhotoCapture(uri, file) },
            onAudioCapture = { file -> handleAudioCapture(file) },
            onVideoCapture = { uri, file -> handleVideoCapture(uri, file) },
            onError = { error -> showError(error) }
        )
        
        // Registrar launchers
        mediaCaptureHelper.registerLaunchers(
            cameraLauncher,
            cameraPermissionLauncher,
            audioPermissionLauncher,
            videoLauncher
        )
        
        // Obtener ID de la tarea
        taskId = intent.getStringExtra("TASK_ID")
        
        if (taskId == null) {
            Log.e(TAG, "No se recibió el ID de la tarea")
            Toast.makeText(this, "Error: No se pudo cargar la tarea", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        
        setupRecyclerViews()
        setupListeners()
        
        // Cargar en orden: primero progreso guardado, luego datos de la tarea
        lifecycleScope.launch {
            loadSavedProgress()
            loadTaskDetail()
        }
    }
    
    private fun handlePhotoCapture(uri: Uri, file: File) {
        val id = taskId ?: return
        
        try {
            val type = "PHOTO"
            val category = if (isCapturingVoucher) "VOUCHER" else "EVIDENCE"
            val evidenceId = UUID.randomUUID().toString()
            val evidence = PendingEvidence(
                id = evidenceId,
                type = type,
                category = category,
                file = file,
                uri = uri,
                timestamp = System.currentTimeMillis()
            )
            pendingEvidences.add(evidence)
            
            // Guardar en base de datos local
            lifecycleScope.launch {
                localTaskRepository.savePendingEvidence(
                    taskId = id,
                    id = evidenceId,
                    type = type,
                    category = category,
                    file = file,
                    uri = uri
                )
            }
            
            displayPendingEvidences()
            
            val message = if (isCapturingVoucher) "Voucher capturado" else "Foto capturada"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            
            // Resetear flag
            isCapturingVoucher = false
        } catch (e: Exception) {
            showError("Error al procesar foto: ${e.message}")
            isCapturingVoucher = false
        }
    }
    
    private fun handleAudioCapture(file: File) {
        val id = taskId ?: return
        
        try {
            val evidenceId = UUID.randomUUID().toString()
            val evidence = PendingEvidence(
                id = evidenceId,
                type = "AUDIO",
                category = "EVIDENCE",
                file = file,
                uri = Uri.fromFile(file),
                timestamp = System.currentTimeMillis()
            )
            pendingEvidences.add(evidence)
            
            // Guardar en base de datos local
            lifecycleScope.launch {
                localTaskRepository.savePendingEvidence(
                    taskId = id,
                    id = evidenceId,
                    type = "AUDIO",
                    category = "EVIDENCE",
                    file = file,
                    uri = Uri.fromFile(file)
                )
            }
            
            displayPendingEvidences()
            Toast.makeText(this, "Audio grabado", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            showError("Error al procesar audio: ${e.message}")
        }
    }
    
    private fun handleVideoCapture(uri: Uri, file: File) {
        val id = taskId ?: return
        
        try {
            val incidentId = UUID.randomUUID().toString()
            val incident = PendingEvidence(
                id = incidentId,
                type = "VIDEO",
                category = "INCIDENT",
                file = file,
                uri = uri,
                timestamp = System.currentTimeMillis()
            )
            pendingIncidents.add(incident)
            
            // Guardar en base de datos local
            lifecycleScope.launch {
                localTaskRepository.savePendingEvidence(
                    taskId = id,
                    id = incidentId,
                    type = "VIDEO",
                    category = "INCIDENT",
                    file = file,
                    uri = uri
                )
            }
            
            displayPendingIncidents()
            Toast.makeText(this, "Video de incidencia capturado", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            showError("Error al procesar video: ${e.message}")
        }
    }
    
    private suspend fun uploadEvidence(file: File, type: String) {
        val id = taskId ?: return
        
        try {
            val requestFile = file.asRequestBody(
                when (type) {
                    "PHOTO" -> "image/jpeg".toMediaTypeOrNull()
                    "AUDIO" -> "audio/3gpp".toMediaTypeOrNull()
                    else -> "application/octet-stream".toMediaTypeOrNull()
                }
            )
            
            val multipartBody = MultipartBody.Part.createFormData(
                "file",
                file.name,
                requestFile
            )
            
            val categoryBody = "evidence".toRequestBody("text/plain".toMediaTypeOrNull())
            val descriptionBody = "Evidencia de tipo $type".toRequestBody("text/plain".toMediaTypeOrNull())
            
            val response = taskApiService.uploadEvidence(
                taskId = id,
                category = categoryBody,
                description = descriptionBody,
                amount = null,
                file = multipartBody
            )
            
            binding.progressBar.visibility = View.GONE
            
            if (response.isSuccessful) {
                Toast.makeText(this, "Evidencia subida exitosamente", Toast.LENGTH_SHORT).show()
                loadEvidences() // Recargar lista
            } else {
                showError("Error al subir evidencia: ${response.code()}")
            }
        } catch (e: Exception) {
            binding.progressBar.visibility = View.GONE
            showError("Error al subir evidencia: ${e.message}")
        }
    }
    
    private fun displayPendingEvidences() {
        if (pendingEvidences.isEmpty()) {
            binding.rvPendingEvidences.visibility = View.GONE
            binding.tvPendingEvidencesLabel.visibility = View.GONE
        } else {
            binding.rvPendingEvidences.visibility = View.VISIBLE
            binding.tvPendingEvidencesLabel.visibility = View.VISIBLE
            
            // Convertir a formato de visualización
            val items = pendingEvidences.map { pending ->
                PendingEvidenceItem(
                    id = pending.id,
                    type = pending.type,                    category = pending.category,                    fileName = pending.file.name,
                    timestamp = formatTimestamp(pending.timestamp),
                    uri = pending.uri,
                    filePath = pending.file.absolutePath,
                    onDelete = { deletePendingEvidence(pending.id) }
                )
            }
            
            // Actualizar adapter
            pendingEvidencesAdapter.submitList(items)
        }
    }
    
    private fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    private fun deletePendingEvidence(id: String) {
        pendingEvidences.removeAll { it.id == id }
        
        // Eliminar de la base de datos local
        lifecycleScope.launch {
            localTaskRepository.deletePendingEvidence(id)
        }
        
        displayPendingEvidences()
        Toast.makeText(this, "Evidencia eliminada", Toast.LENGTH_SHORT).show()
    }
    
    private fun displayPendingIncidents() {
        if (pendingIncidents.isEmpty()) {
            binding.rvPendingIncidents.visibility = View.GONE
            binding.tvPendingIncidentsLabel.visibility = View.GONE
        } else {
            binding.rvPendingIncidents.visibility = View.VISIBLE
            binding.tvPendingIncidentsLabel.visibility = View.VISIBLE
            
            val items = pendingIncidents.map { pending ->
                PendingEvidenceItem(
                    id = pending.id,
                    type = pending.type,                    category = pending.category,                    fileName = pending.file.name,
                    timestamp = formatTimestamp(pending.timestamp),
                    uri = pending.uri,
                    filePath = pending.file.absolutePath,
                    onDelete = { deletePendingIncident(pending.id) }
                )
            }
            
            pendingIncidentsAdapter.submitList(items)
        }
    }
    
    private fun deletePendingIncident(id: String) {
        pendingIncidents.removeAll { it.id == id }
        
        // Eliminar de la base de datos local
        lifecycleScope.launch {
            localTaskRepository.deletePendingEvidence(id)
        }
        
        displayPendingIncidents()
        Toast.makeText(this, "Video de incidencia eliminado", Toast.LENGTH_SHORT).show()
    }
    
    private fun showLoading(message: String) {
        binding.progressBar.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    
    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        Log.e(TAG, message)
    }
    
    private suspend fun loadTaskDetail() {
        val id = taskId ?: return
        
        // Intentar cargar desde caché primero
        val cachedTask = localTaskRepository.getTaskFromCache(id)
        if (cachedTask != null) {
            Log.d(TAG, "Tarea cargada desde caché: ${cachedTask.title}")
            withContext(Dispatchers.Main) {
                displayTaskDetail(cachedTask)
            }
            loadEvidences()
            
            // Verificar si el caché es reciente (menos de 5 minutos)
            val isRecent = localTaskRepository.isTaskCacheValid(id)
            
            if (isRecent) {
                Log.d(TAG, "Caché reciente, no se actualiza desde BD")
                return
            } else {
                Log.d(TAG, "Caché antiguo, actualizando desde BD en segundo plano...")
            }
        }
        
        // Cargar desde BD (solo si no hay caché o es antiguo)
        withContext(Dispatchers.Main) {
            binding.progressBar.visibility = View.VISIBLE
        }
        
        val result = getTaskDetailUseCase(id)
        
        result.onSuccess { taskDetail ->
            Log.d(TAG, "Detalle de tarea cargado desde BD: ${taskDetail.title}")
            
            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE
                displayTaskDetail(taskDetail)
            }
            
            // Guardar en caché
            localTaskRepository.saveTaskToCache(taskDetail)
            
            loadEvidences()
        }.onFailure { error ->
            Log.e(TAG, "Error al cargar detalle de tarea: ${error.message}")
            
            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE
                
                // Si falla y no había caché, mostrar error
                if (cachedTask == null) {
                    Toast.makeText(
                        this@TaskDetailActivity,
                        "Error al cargar tarea: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    // Si había caché, solo informar que no se pudo actualizar
                    Toast.makeText(
                        this@TaskDetailActivity,
                        "No se pudo actualizar desde el servidor",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
    
    private fun displayTaskDetail(taskDetail: TaskDetail) {
        currentTask = taskDetail
        
        binding.apply {
            tvTaskTitle.text = taskDetail.title
            tvStatusBadge.text = taskDetail.status.displayName
            tvDate.text = formatDateTime(taskDetail.scheduledDate)
            tvLocation.text = taskDetail.location ?: "Sin ubicación especificada"
            tvAssigned.text = taskDetail.assignedTo?.name ?: "Sin asignar"
            tvDescription.text = taskDetail.description ?: "Sin descripción"
        }
        
        // Configurar UI según el estado
        updateUIForTaskStatus(taskDetail.status)
    }
    
    private fun formatDateTime(scheduledDate: String?): String {
        if (scheduledDate == null) return "Sin fecha programada"
        
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault())
            val date = inputFormat.parse(scheduledDate)
            date?.let { outputFormat.format(it) } ?: scheduledDate
        } catch (e: Exception) {
            scheduledDate
        }
    }
    
    private fun setupRecyclerViews() {
        // Adapter de evidencias
        evidencesAdapter = EvidencesAdapter()
        binding.rvEvidences.apply {
            layoutManager = LinearLayoutManager(this@TaskDetailActivity)
            adapter = evidencesAdapter
        }
        
        // Adapter de evidencias pendientes
        pendingEvidencesAdapter = PendingEvidencesAdapter()
        binding.rvPendingEvidences.apply {
            layoutManager = LinearLayoutManager(this@TaskDetailActivity)
            adapter = pendingEvidencesAdapter
        }
        
        // Adapter de videos de incidencias pendientes
        pendingIncidentsAdapter = PendingEvidencesAdapter()
        binding.rvPendingIncidents.apply {
            layoutManager = LinearLayoutManager(this@TaskDetailActivity)
            adapter = pendingIncidentsAdapter
        }
        
        // Adapter de incidencias
        incidentsAdapter = IncidentsAdapter()
        binding.rvIncidents.apply {
            layoutManager = LinearLayoutManager(this@TaskDetailActivity)
            adapter = incidentsAdapter
        }
    }
    
    private fun loadEvidences() {
        val id = taskId ?: return
        
        // No cargar evidencias si la tarea está completada (se ven desde EvidenceListActivity)
        if (currentTask?.status == TaskStatus.COMPLETED) {
            return
        }
        
        lifecycleScope.launch {
            val result = getTaskEvidencesUseCase(id)
            
            result.onSuccess { evidences ->
                Log.d(TAG, "Evidencias cargadas: ${evidences.size}")
                if (evidences.isEmpty()) {
                    binding.tvNoEvidences.visibility = View.VISIBLE
                    binding.rvEvidences.visibility = View.GONE
                } else {
                    binding.tvNoEvidences.visibility = View.GONE
                    binding.rvEvidences.visibility = View.VISIBLE
                    evidencesAdapter.submitList(evidences)
                }
            }.onFailure { error ->
                Log.e(TAG, "Error al cargar evidencias: ${error.message}")
                binding.tvNoEvidences.visibility = View.VISIBLE
                binding.tvNoEvidences.text = "Error al cargar evidencias"
            }
        }
    }
    
    private fun setupListeners() {
        // Botón volver
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        // Los listeners de captura se configuran después de cargar la tarea
        // para saber si es una tarea completada o no
    }
    
    private fun updateUIForTaskStatus(status: TaskStatus) {
        if (status == TaskStatus.COMPLETED) {
            // Ocultar botón de completar tarea
            binding.btnCompleteTask.visibility = View.GONE
            
            // Ocultar secciones de evidencias y pendientes (no se necesitan para tareas completadas)
            binding.rvEvidences.visibility = View.GONE
            binding.tvNoEvidences.visibility = View.GONE
            binding.rvPendingEvidences.visibility = View.GONE
            binding.tvPendingEvidencesLabel.visibility = View.GONE
            binding.rvPendingIncidents.visibility = View.GONE
            binding.tvPendingIncidentsLabel.visibility = View.GONE
            
            // Cambiar texto del botón de incidencias
            binding.btnCaptureIncidentVideo.text = "Incidencias"
            binding.btnCaptureIncidentVideo.icon = null
            
            // Configurar botones para VER evidencias en lugar de capturar
            setupViewEvidenceButtons()
        } else {
            // Mostrar botón de completar tarea
            binding.btnCompleteTask.visibility = View.VISIBLE
            
            // Asegurar que las secciones estén visibles para captura
            binding.tvNoEvidences.visibility = View.GONE
            
            // Restaurar texto del botón de incidencias
            binding.btnCaptureIncidentVideo.text = "Grabar video de incidencia"
            
            // Configurar botones para CAPTURAR evidencias
            setupCaptureButtons()
        }
    }
    
    private fun setupCaptureButtons() {
        // Botón capturar foto
        binding.btnCapturePhoto.setOnClickListener {
            isCapturingVoucher = false
            mediaCaptureHelper.capturePhoto()
        }
        
        // Botón capturar voucher
        binding.btnCaptureVoucher.setOnClickListener {
            isCapturingVoucher = true
            mediaCaptureHelper.capturePhoto()
        }
        
        // Botón grabar audio
        binding.btnRecordAudio.setOnClickListener {
            if (mediaCaptureHelper.isCurrentlyRecording()) {
                Toast.makeText(this, "Deteniendo grabación...", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Iniciando grabación...", Toast.LENGTH_SHORT).show()
            }
            mediaCaptureHelper.recordAudio()
        }
        
        // Botón capturar video de incidencia
        binding.btnCaptureIncidentVideo.setOnClickListener {
            mediaCaptureHelper.captureVideo()
        }
        
        // Botón completar tarea
        binding.btnCompleteTask.setOnClickListener {
            showCompleteTaskDialog()
        }
    }
    
    private fun setupViewEvidenceButtons() {
        val id = taskId ?: return
        
        // Botón ver fotos
        binding.btnCapturePhoto.setOnClickListener {
            openEvidenceList(id, "EVIDENCE")
        }
        
        // Botón ver vouchers
        binding.btnCaptureVoucher.setOnClickListener {
            openEvidenceList(id, "VOUCHER")
        }
        
        // Botón ver audios
        binding.btnRecordAudio.setOnClickListener {
            openEvidenceList(id, "AUDIO")
        }
        
        // Botón ver incidencias
        binding.btnCaptureIncidentVideo.setOnClickListener {
            openEvidenceList(id, "INCIDENT")
        }
    }
    
    private fun openEvidenceList(taskId: String, category: String) {
        val intent = Intent(this, EvidenceListActivity::class.java).apply {
            putExtra(EvidenceListActivity.EXTRA_TASK_ID, taskId)
            putExtra(EvidenceListActivity.EXTRA_CATEGORY, category)
        }
        startActivity(intent)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        mediaCaptureHelper.cleanup()
        pendingEvidencesAdapter.releaseMediaPlayer()
        pendingIncidentsAdapter.releaseMediaPlayer()
    }
    
    // ==================== PERSISTENCIA LOCAL ====================
    
    private fun showCompleteTaskDialog() {
        val totalEvidences = pendingEvidences.size + pendingIncidents.size
        
        val message = if (totalEvidences > 0) {
            "¿Estás seguro de completar esta tarea?\n\nSe subirán:\n• ${pendingEvidences.size} evidencias\n• ${pendingIncidents.size} videos de incidencias"
        } else {
            "¿Estás seguro de completar esta tarea?\n\nNo hay evidencias pendientes por subir."
        }
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Completar Tarea")
            .setMessage(message)
            .setPositiveButton("Sí, completar") { _, _ ->
                completeTask()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    
    private fun completeTask() {
        val id = taskId ?: return
        
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                
                // 1. Subir todas las evidencias pendientes
                val allPending = pendingEvidences + pendingIncidents
                var successCount = 0
                var failCount = 0
                
                for (evidence in allPending) {
                    try {
                        uploadEvidenceToServer(evidence.file, evidence.type, evidence.category)
                        successCount++
                        
                        // Eliminar de Room DB después de subir exitosamente
                        localTaskRepository.deletePendingEvidence(evidence.id)
                    } catch (e: Exception) {
                        failCount++
                        Log.e(TAG, "Error subiendo evidencia ${evidence.file.name}: ${e.message}")
                    }
                }
                
                // 2. Actualizar estado de la tarea a COMPLETED
                val updateResult = updateTaskStatusToCompleted(id)
                
                binding.progressBar.visibility = View.GONE
                
                if (updateResult) {
                    // Limpiar listas locales
                    pendingEvidences.clear()
                    pendingIncidents.clear()
                    
                    Toast.makeText(
                        this@TaskDetailActivity,
                        "Tarea completada exitosamente\n$successCount evidencias subidas",
                        Toast.LENGTH_LONG
                    ).show()
                    
                    // Notificar a TasksActivity que hubo cambios
                    setResult(RESULT_OK)
                    
                    // Volver a la lista de tareas
                    finish()
                } else {
                    Toast.makeText(
                        this@TaskDetailActivity,
                        "Error al actualizar el estado de la tarea",
                        Toast.LENGTH_LONG
                    ).show()
                }
                
                if (failCount > 0) {
                    Toast.makeText(
                        this@TaskDetailActivity,
                        "Advertencia: $failCount evidencias no se pudieron subir",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                
            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                showError("Error al completar tarea: ${e.message}")
            }
        }
    }
    
    private suspend fun uploadEvidenceToServer(file: File, type: String, category: String): Boolean {
        return withContext(Dispatchers.IO) {
            val id = taskId ?: return@withContext false
            
            try {
                val requestFile = file.asRequestBody(
                    when (type) {
                        "PHOTO" -> "image/jpeg".toMediaTypeOrNull()
                        "AUDIO" -> "audio/3gpp".toMediaTypeOrNull()
                        "VIDEO" -> "video/mp4".toMediaTypeOrNull()
                        else -> "application/octet-stream".toMediaTypeOrNull()
                    }
                )
                
                val multipartBody = MultipartBody.Part.createFormData(
                    "file",
                    file.name,
                    requestFile
                )
                
                val categoryBody = category.toLowerCase().toRequestBody("text/plain".toMediaTypeOrNull())
                val descriptionBody = "Evidencia - $category".toRequestBody("text/plain".toMediaTypeOrNull())
                val amountBody = if (category == "VOUCHER") {
                    "0.00".toRequestBody("text/plain".toMediaTypeOrNull())
                } else null
                
                val response = taskApiService.uploadEvidence(
                    taskId = id,
                    category = categoryBody,
                    description = descriptionBody,
                    amount = amountBody,
                    file = multipartBody
                )
                
                response.isSuccessful
            } catch (e: Exception) {
                Log.e(TAG, "Error en uploadEvidenceToServer: ${e.message}")
                false
            }
        }
    }
    
    private suspend fun updateTaskStatusToCompleted(taskId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val response = taskApiService.updateTaskStatus(
                    taskId = taskId,
                    body = mapOf("status" to "completed")
                )
                
                if (response.isSuccessful) {
                    // Invalidar caché de la tarea
                    localTaskRepository.invalidateTaskCache(taskId)
                }
                
                response.isSuccessful
            } catch (e: Exception) {
                Log.e(TAG, "Error actualizando estado: ${e.message}")
                false
            }
        }
    }
    
    private suspend fun loadSavedProgress() {
        val id = taskId ?: return
        
        try {
            // Cargar evidencias desde Room
            val evidenceEntities = localTaskRepository.getPendingEvidences(id)
            evidenceEntities.forEach { entity ->
                val evidence = PendingEvidence(
                    id = entity.id,
                    type = entity.type,
                    category = entity.category,
                    file = File(entity.filePath),
                    uri = Uri.parse(entity.uriString),
                    timestamp = entity.timestamp
                )
                pendingEvidences.add(evidence)
            }
            
            // Cargar incidencias desde Room
            val incidentEntities = localTaskRepository.getPendingIncidents(id)
            incidentEntities.forEach { entity ->
                val incident = PendingEvidence(
                    id = entity.id,
                    type = entity.type,
                    category = entity.category,
                    file = File(entity.filePath),
                    uri = Uri.parse(entity.uriString),
                    timestamp = entity.timestamp
                )
                pendingIncidents.add(incident)
            }
            
            // Actualizar vistas en el hilo principal
            withContext(Dispatchers.Main) {
                if (pendingEvidences.isNotEmpty()) {
                    displayPendingEvidences()
                    Log.d(TAG, "✅ Cargadas ${pendingEvidences.size} evidencias guardadas")
                }
                
                if (pendingIncidents.isNotEmpty()) {
                    displayPendingIncidents()
                    Log.d(TAG, "✅ Cargadas ${pendingIncidents.size} incidencias guardadas")
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error al cargar progreso guardado", e)
        }
    }
    
    private fun clearSavedProgress() {
        val id = taskId ?: return
        
        lifecycleScope.launch {
            localTaskRepository.clearPendingEvidences(id)
            Log.d(TAG, "Progreso guardado eliminado")
        }
    }
    
    private fun loadIncidents() {
        // TODO: Implementar carga de incidencias desde el backend
        val incidents = listOf(
            IncidentItem("Falta de bolsas para b...", "2026-01-24 08:30")
        )
        incidentsAdapter.submitList(incidents)
    }
}

// Data class temporal para incidencias (hasta que se implemente en el backend)
data class IncidentItem(
    val title: String,
    val timestamp: String
)

// Data class para evidencias capturadas localmente (pendientes de subir)
data class PendingEvidence(
    val id: String,
    val type: String, // PHOTO, AUDIO, VIDEO
    val category: String, // EVIDENCE, INCIDENT, VOUCHER
    val file: File,
    val uri: Uri,
    val timestamp: Long
)

data class PendingEvidenceItem(
    val id: String,
    val type: String, // PHOTO, AUDIO, VIDEO
    val category: String, // EVIDENCE, INCIDENT, VOUCHER
    val fileName: String,
    val timestamp: String,
    val uri: Uri? = null,
    val filePath: String? = null,
    val onDelete: () -> Unit
)
