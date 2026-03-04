package com.comunidad.mobile.presentation.ui.events

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.comunidad.mobile.databinding.ActivityEventsBinding
import com.comunidad.mobile.presentation.ui.events.adapter.EventsAdapter
import com.example.comunidadfrontmobile.data.repository.EventRepositoryImpl
import com.example.comunidadfrontmobile.domain.model.Event
import com.example.comunidadfrontmobile.domain.usecase.event.GetAllEventsUseCase
import kotlinx.coroutines.launch

class EventsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventsBinding
    private lateinit var eventsAdapter: EventsAdapter
    private lateinit var getAllEventsUseCase: GetAllEventsUseCase

    companion object {
        private const val TAG = "EventsActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar dependencias
        val eventRepository = EventRepositoryImpl(this)
        getAllEventsUseCase = GetAllEventsUseCase(eventRepository)

        setupRecyclerView()
        setupListeners()
        loadEvents()
    }

    private fun setupRecyclerView() {
        eventsAdapter = EventsAdapter { event, isConfirming ->
            handleEventConfirmation(event, isConfirming)
        }

        binding.rvEvents.apply {
            layoutManager = LinearLayoutManager(this@EventsActivity)
            adapter = eventsAdapter
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadEvents() {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            val result = getAllEventsUseCase()

            result.onSuccess { events ->
                Log.d(TAG, "Eventos cargados: ${events.size}")
                binding.progressBar.visibility = View.GONE

                if (events.isEmpty()) {
                    binding.tvNoEvents.visibility = View.VISIBLE
                    binding.rvEvents.visibility = View.GONE
                } else {
                    binding.tvNoEvents.visibility = View.GONE
                    binding.rvEvents.visibility = View.VISIBLE
                    eventsAdapter.submitList(events)
                }
            }.onFailure { error ->
                Log.e(TAG, "Error al cargar eventos: ${error.message}")
                binding.progressBar.visibility = View.GONE
                Toast.makeText(
                    this@EventsActivity,
                    "Error al cargar eventos: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun handleEventConfirmation(event: Event, isConfirming: Boolean) {
        // TODO: Implementar confirmación de asistencia al evento
        val message = if (isConfirming) {
            "Asistencia confirmada para: ${event.title}"
        } else {
            "Asistencia cancelada para: ${event.title}"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}




