package com.comunidad.mobile.presentation.ui.evidencelist

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.comunidad.mobile.databinding.ActivityEvidenceListBinding
import com.example.comunidadfrontmobile.core.network.RetrofitClient
import com.example.comunidadfrontmobile.data.remote.api.TaskApiService
import com.example.comunidadfrontmobile.data.repository.TaskRepositoryImpl
import com.example.comunidadfrontmobile.domain.model.Evidence
import com.example.comunidadfrontmobile.domain.usecase.task.GetTaskEvidencesUseCase
import kotlinx.coroutines.launch

class EvidenceListActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEvidenceListBinding
    private lateinit var evidenceAdapter: EvidenceAdapter
    private lateinit var getTaskEvidencesUseCase: GetTaskEvidencesUseCase
    private var taskId: String? = null
    private var category: String? = null
    
    companion object {
        const val EXTRA_TASK_ID = "taskId"
        const val EXTRA_CATEGORY = "category"
        const val TAG = "EvidenceListActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEvidenceListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Obtener parámetros del intent
        taskId = intent.getStringExtra(EXTRA_TASK_ID)
        category = intent.getStringExtra(EXTRA_CATEGORY)
        
        if (taskId == null || category == null) {
            Log.e(TAG, "Missing taskId or category")
            Toast.makeText(this, "Error: Faltan parámetros", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // Inicializar dependencias
        val taskRepository = TaskRepositoryImpl(this)
        getTaskEvidencesUseCase = GetTaskEvidencesUseCase(taskRepository)
        
        setupUI()
        setupRecyclerView()
        setupListeners()
        loadEvidences()
    }
    
    private fun setupUI() {
        // Configurar título según la categoría
        binding.tvTitle.text = when (category) {
            "EVIDENCE" -> "Fotos"
            "INCIDENT" -> "Incidencias"
            "VOUCHER" -> "Vouchers"
            else -> "Evidencias"
        }
    }
    
    private fun setupRecyclerView() {
        evidenceAdapter = EvidenceAdapter(category ?: "EVIDENCE") { evidence ->
            openEvidence(evidence)
        }
        binding.rvEvidences.apply {
            layoutManager = LinearLayoutManager(this@EvidenceListActivity)
            adapter = evidenceAdapter
        }
    }
    
    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
    
    private fun loadEvidences() {
        val id = taskId ?: return
        
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            val result = getTaskEvidencesUseCase(id)
            
            result.onSuccess { allEvidences ->
                // Filtrar por categoría
                val filteredEvidences = filterEvidencesByCategory(allEvidences)
                
                binding.progressBar.visibility = View.GONE
                
                if (filteredEvidences.isEmpty()) {
                    binding.rvEvidences.visibility = View.GONE
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.tvEmptyState.text = getEmptyStateMessage()
                } else {
                    binding.rvEvidences.visibility = View.VISIBLE
                    binding.tvEmptyState.visibility = View.GONE
                    evidenceAdapter.submitList(filteredEvidences)
                }
            }.onFailure { error ->
                binding.progressBar.visibility = View.GONE
                binding.rvEvidences.visibility = View.GONE
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.tvEmptyState.text = "Error al cargar evidencias"
                
                Log.e(TAG, "Error loading evidences: ${error.message}")
                Toast.makeText(
                    this@EvidenceListActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    private fun openEvidence(evidence: Evidence) {
        val baseUrl = "http://192.168.18.12:3000"
        val fileUrl = "$baseUrl/${evidence.filePath}"
        
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                val uri = Uri.parse(fileUrl)
                
                // Determinar el tipo MIME basado en el tipo de evidencia
                val mimeType = when {
                    evidence.type.equals("PHOTO", ignoreCase = true) -> "image/*"
                    evidence.type.equals("VIDEO", ignoreCase = true) -> "video/*"
                    evidence.type.equals("AUDIO", ignoreCase = true) -> "audio/*"
                    else -> "*/*"
                }
                
                setDataAndType(uri, mimeType)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            
            // Verificar si hay una app que pueda manejar el intent
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(
                    this,
                    "No se encontró ninguna aplicación para abrir este archivo",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error opening evidence: ${e.message}")
            Toast.makeText(
                this,
                "Error al abrir el archivo",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    
    private fun filterEvidencesByCategory(evidences: List<Evidence>): List<Evidence> {
        android.util.Log.d(TAG, "Filtering ${evidences.size} evidences by category: $category")
        evidences.forEach { 
            android.util.Log.d(TAG, "Evidence: type=${it.type}, category=${it.category}, path=${it.filePath}") 
        }
        
        return when (category) {
            "EVIDENCE" -> evidences.filter { it.category.equals("EVIDENCE", ignoreCase = true) }
            "INCIDENT" -> evidences.filter { it.category.equals("INCIDENT", ignoreCase = true) }
            "VOUCHER" -> evidences.filter { it.category.equals("VOUCHER", ignoreCase = true) }
            "AUDIO" -> evidences.filter { it.type.equals("AUDIO", ignoreCase = true) }
            else -> evidences
        }
    }
    
    private fun getEmptyStateMessage(): String {
        return when (category) {
            "EVIDENCE" -> "No hay fotos registradas"
            "INCIDENT" -> "No hay incidencias registradas"
            "VOUCHER" -> "No hay vouchers registrados"
            "AUDIO" -> "No hay audios registrados"
            else -> "No hay evidencias registradas"
        }
    }
}
