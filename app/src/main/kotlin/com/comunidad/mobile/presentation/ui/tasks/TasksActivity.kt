package com.comunidad.mobile.presentation.ui.tasks

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.comunidad.mobile.databinding.ActivityTasksBinding
import com.comunidad.mobile.presentation.ui.tasks.adapter.TasksAdapter
import com.comunidad.mobile.presentation.ui.taskdetail.TaskDetailActivity
import com.comunidad.mobile.presentation.ui.events.EventsActivity
import com.comunidad.mobile.presentation.ui.notifications.NotificationsActivity
import com.comunidad.mobile.presentation.ui.login.MainActivity
import com.example.comunidadfrontmobile.data.repository.AuthRepositoryImpl
import com.example.comunidadfrontmobile.data.repository.TaskRepositoryImpl
import com.example.comunidadfrontmobile.data.repository.NotificationRepositoryImpl
import com.example.comunidadfrontmobile.domain.usecase.auth.LogoutUseCase
import com.example.comunidadfrontmobile.domain.usecase.task.GetMyTasksUseCase
import com.example.comunidadfrontmobile.domain.usecase.notification.GetUnreadCountUseCase
import com.example.comunidadfrontmobile.core.util.TokenManager
import com.example.comunidadfrontmobile.domain.model.Task
import com.example.comunidadfrontmobile.domain.model.TaskStatus
import kotlinx.coroutines.launch

class TasksActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityTasksBinding
    private lateinit var tasksAdapter: TasksAdapter
    private lateinit var completedTasksAdapter: TasksAdapter
    private lateinit var tokenManager: TokenManager
    private lateinit var logoutUseCase: LogoutUseCase
    private lateinit var getMyTasksUseCase: GetMyTasksUseCase
    private lateinit var getUnreadCountUseCase: GetUnreadCountUseCase
    private lateinit var notificationManager: com.example.comunidadfrontmobile.core.util.NotificationManager
    
    companion object {
        private const val TAG = "TasksActivity"
        private const val REQUEST_CODE_TASK_DETAIL = 100
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate iniciado")
        
        binding = ActivityTasksBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Inicializar dependencias
        tokenManager = TokenManager(this)
        val authRepository = AuthRepositoryImpl(tokenManager)
        logoutUseCase = LogoutUseCase(authRepository)
        
        val taskRepository = TaskRepositoryImpl(this)
        
        val notificationRepository = NotificationRepositoryImpl(this)
        getUnreadCountUseCase = GetUnreadCountUseCase(notificationRepository)
        
        // Inicializar notification manager
        notificationManager = com.example.comunidadfrontmobile.core.util.NotificationManager.getInstance(this)
        getMyTasksUseCase = GetMyTasksUseCase(taskRepository)
        
        val userName = intent.getStringExtra("USER_NAME")
        Log.d(TAG, "UserName recibido del Intent: $userName")
        
        if (userName == null) {
            Log.e(TAG, "ERROR: userName es null en TasksActivity!")
            Toast.makeText(this, "Error: No se recibió el nombre de usuario", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        
        binding.tvUserName.text = userName
        Log.d(TAG, "UserName asignado al TextView")
        
        setupRecyclerView()
        setupListeners()
        loadTasks()
        loadUnreadNotificationsCount()
        
        // Conectar WebSocket para notificaciones en tiempo real
        notificationManager.connect(this)
        
        Log.d(TAG, "onCreate completado")
    }
    
    private fun setupRecyclerView() {
        // Adaptador para tareas activas
        tasksAdapter = TasksAdapter { task ->
            openTaskDetail(task)
        }
        
        binding.rvActiveTasks.apply {
            layoutManager = LinearLayoutManager(this@TasksActivity)
            adapter = tasksAdapter
        }
        
        // Adaptador para tareas completadas
        completedTasksAdapter = TasksAdapter { task ->
            openTaskDetail(task)
        }
        
        binding.rvCompletedTasks.apply {
            layoutManager = LinearLayoutManager(this@TasksActivity)
            adapter = completedTasksAdapter
        }
    }
    
    private fun setupListeners() {
        // Pull to refresh
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadTasks()
        }
        
        // Click en "Eventos Próximos"
        binding.cardEventos.setOnClickListener {
            val intent = Intent(this, EventsActivity::class.java)
            startActivity(intent)
        }
        
        // Click en el ícono de usuario para cerrar sesión
        binding.cardLogout.setOnClickListener {
            performLogout()
        }
        
        // Click en el ícono de notificaciones
        binding.cardNotifications.setOnClickListener {
            val intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun performLogout() {
        lifecycleScope.launch {
            try {
                logoutUseCase()
                Toast.makeText(this@TasksActivity, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                navigateToLogin()
            } catch (e: Exception) {
                Toast.makeText(this@TasksActivity, "Error al cerrar sesión", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun navigateToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun loadTasks() {
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            val result = getMyTasksUseCase()
            
            result.onSuccess { tasks ->
                Log.d(TAG, "Tareas cargadas exitosamente: ${tasks.size}")
                binding.progressBar.visibility = View.GONE
                binding.swipeRefreshLayout.isRefreshing = false
                displayTasks(tasks)
            }.onFailure { error ->
                Log.e(TAG, "Error al cargar tareas: ${error.message}")
                binding.progressBar.visibility = View.GONE
                binding.swipeRefreshLayout.isRefreshing = false
                Toast.makeText(
                    this@TasksActivity,
                    "Error al cargar tareas: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    private fun displayTasks(tasks: List<Task>) {
        // Separar tareas activas y completadas
        val activeTasks = tasks.filter { it.status != TaskStatus.COMPLETED }
        val completedTasks = tasks
            .filter { it.status == TaskStatus.COMPLETED }
            .sortedByDescending { it.updatedAt }  // Ordenar por última completada primero
        
        // Mostrar tareas activas
        tasksAdapter.submitList(activeTasks)
        
        // Mostrar tareas completadas
        completedTasksAdapter.submitList(completedTasks)
        
        // Mostrar/ocultar sección de tareas completadas según si hay o no
        if (completedTasks.isEmpty()) {
            binding.tvCompletedTasksTitle.visibility = View.GONE
            binding.rvCompletedTasks.visibility = View.GONE
        } else {
            binding.tvCompletedTasksTitle.visibility = View.VISIBLE
            binding.rvCompletedTasks.visibility = View.VISIBLE
        }
        
        // Actualizar contadores (todos los estados)
        val pendingCount = tasks.count { it.status == TaskStatus.PENDING }
        val inProgressCount = tasks.count { 
            it.status == TaskStatus.IN_PROGRESS || it.status == TaskStatus.EMERGENCY 
        }
        val completedCount = completedTasks.size
        
        binding.tvPendientesCount.text = pendingCount.toString()
        binding.tvEnProgresoCount.text = inProgressCount.toString()
        binding.tvCompletadasCount.text = completedCount.toString()
    }
    
    private fun openTaskDetail(task: Task) {
        val intent = Intent(this, TaskDetailActivity::class.java)
        intent.putExtra("TASK_ID", task.id)
        intent.putExtra("TASK_TITLE", task.title)
        intent.putExtra("TASK_STATUS", task.status.displayName)
        intent.putExtra("TASK_DATE", task.scheduledDate)
        intent.putExtra("TASK_LOCATION", task.location)
        startActivityForResult(intent, REQUEST_CODE_TASK_DETAIL)
    }
    
    private fun loadUnreadNotificationsCount() {
        lifecycleScope.launch {
            val result = getUnreadCountUseCase()
            
            result.onSuccess { count ->
                Log.d(TAG, "Notificaciones no leídas: $count")
                updateNotificationBadge(count)
            }.onFailure { error ->
                Log.e(TAG, "Error al cargar contador de notificaciones: ${error.message}")
            }
        }
    }
    
    private fun updateNotificationBadge(count: Int) {
        if (count > 0) {
            binding.tvNotificationBadge.visibility = View.VISIBLE
            binding.tvNotificationBadge.text = if (count > 99) "99+" else count.toString()
        } else {
            binding.tvNotificationBadge.visibility = View.GONE
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Recargar tareas cuando volvemos a la actividad (por ejemplo, después de completar una tarea)
        loadTasks()
        // Recargar contador cuando volvemos a la actividad
        loadUnreadNotificationsCount()
        // Actualizar actividad actual para notificaciones in-app
        notificationManager.setCurrentActivity(this)
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == REQUEST_CODE_TASK_DETAIL && resultCode == RESULT_OK) {
            // Recargar tareas cuando se vuelve de TaskDetailActivity con cambios
            Log.d(TAG, "Recargando tareas después de cambios en TaskDetail")
            loadTasks()
        }
    }
    
    override fun onPause() {
        super.onPause()
        // Limpiar referencia a la actividad
        notificationManager.setCurrentActivity(null)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Solo desconectar si la actividad se destruye completamente (logout o cierre de app)
        if (isFinishing) {
            notificationManager.disconnect()
        }
    }
}
