package com.comunidad.mobile.presentation.ui.login

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.comunidad.mobile.databinding.ActivityMainBinding
import com.comunidad.mobile.presentation.ui.tasks.TasksActivity
import com.example.comunidadfrontmobile.core.util.NotificationHelper
import com.example.comunidadfrontmobile.core.util.TokenManager
import com.example.comunidadfrontmobile.data.repository.AuthRepositoryImpl
import com.example.comunidadfrontmobile.domain.usecase.auth.LoginUseCase
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var loginUseCase: LoginUseCase
    private lateinit var tokenManager: TokenManager
    
    companion object {
        private const val TAG = "MainActivity"
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Crear canal de notificaciones
        NotificationHelper.createNotificationChannel(this)
        
        // Solicitar permiso de notificaciones en Android 13+
        requestNotificationPermission()
        
        // Inicializar dependencias
        tokenManager = TokenManager(this)
        val authRepository = AuthRepositoryImpl(tokenManager)
        loginUseCase = LoginUseCase(authRepository)
        
        // Verificar si ya está logueado
        if (tokenManager.isLoggedIn()) {
            Log.d(TAG, "Usuario ya está logueado, navegando a TasksActivity")
            val userName = tokenManager.getUserName()
            Log.d(TAG, "UserName obtenido: $userName")
            navigateToTasks()
            return
        }
        
        setupListeners()
    }
    
    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val userCode = binding.etUserCode.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (userCode.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Por favor ingresa código de usuario y contraseña",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            
            performLogin(userCode, password)
        }
    }
    
    private fun performLogin(code: String, password: String) {
        // Mostrar loading
        setLoading(true)
        
        lifecycleScope.launch {
            val result = loginUseCase(code, password)
            
            result.onSuccess { authToken ->
                // Login exitoso
                setLoading(false)
                Log.d(TAG, "Login exitoso: ${authToken.user.name}")
                Toast.makeText(
                    this@MainActivity,
                    "¡Bienvenido ${authToken.user.name}!",
                    Toast.LENGTH_SHORT
                ).show()
                navigateToTasks()
            }.onFailure { error ->
                // Login fallido
                setLoading(false)
                val errorMessage = when {
                    error.message?.contains("401") == true -> "Código o contraseña incorrectos"
                    error.message?.contains("Network") == true -> "Error de conexión. Verifica tu red"
                    error.message?.contains("timeout") == true -> "Tiempo de espera agotado"
                    else -> error.message ?: "Error al iniciar sesión"
                }
                Toast.makeText(
                    this@MainActivity,
                    errorMessage,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    
    private fun setLoading(isLoading: Boolean) {
        binding.btnLogin.isEnabled = !isLoading
        binding.etUserCode.isEnabled = !isLoading
        binding.etPassword.isEnabled = !isLoading
        
        if (isLoading) {
            binding.btnLogin.text = "Iniciando sesión..."
        } else {
            binding.btnLogin.text = "Iniciar Sesión"
        }
    }
    
    private fun navigateToTasks() {
        val userName = tokenManager.getUserName()
        Log.d(TAG, "navigateToTasks - UserName: $userName")
        
        if (userName == null) {
            Log.e(TAG, "ERROR: userName es null!")
            Toast.makeText(this, "Error: No se pudo obtener el nombre de usuario", Toast.LENGTH_LONG).show()
            return
        }
        
        val intent = Intent(this, TasksActivity::class.java)
        intent.putExtra("USER_NAME", userName)
        Log.d(TAG, "Iniciando TasksActivity con userName: $userName")
        startActivity(intent)
        finish()
    }
    
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_REQUEST_CODE
                )
            }
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            NOTIFICATION_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "Permiso de notificaciones concedido")
                } else {
                    Log.d(TAG, "Permiso de notificaciones denegado")
                }
            }
        }
    }
}
