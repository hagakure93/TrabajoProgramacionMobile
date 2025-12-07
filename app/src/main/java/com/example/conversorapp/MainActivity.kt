package com.example.conversorapp

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.conversorapp.databinding.ActivityMainBinding
import kotlin.math.roundToInt // Importante para la función de redondear

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences("ConversorPrefs", Context.MODE_PRIVATE)

        // Configurar listeners de los botones
        setupListeners()
    }

    private fun setupListeners() {
        // Botón Calcular
        binding.btnCalcular.setOnClickListener {
            calcularConversion()
        }

        // Botón Borrar
        binding.btnBorrar.setOnClickListener {
            limpiarCampos()
        }

        // Botón Guardar
        binding.btnGuardar.setOnClickListener {
            guardarResultado()
        }

        // Botón Mostrar
        binding.btnMostrar.setOnClickListener {
            mostrarResultadoGuardado()
        }
    }

    private fun calcularConversion() {
        // Validar que el campo no esté vacío
        val valorTexto = binding.editTextValor.text.toString()

        if (valorTexto.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese un valor", Toast.LENGTH_SHORT).show()
            binding.editTextValor.error = "Campo requerido"
            return
        }

        try {
            val valor = valorTexto.toDouble()
            var resultado = 0.0
            var tipoConversion = ""

            // Verificamos si el checkbox de redondear está marcado
            val redondear = binding.checkBoxRedondear.isChecked

            // Determinar qué conversión realizar según el RadioButton seleccionado
            when (binding.radioGroupConversion.checkedRadioButtonId) {
                binding.radioMetrosKm.id -> {
                    resultado = valor / 1000
                    tipoConversion = "Metros a Kilómetros"

                    if (redondear) {
                        val resRedondo = resultado.roundToInt()
                        binding.textViewResultado.text = "$valor metros = $resRedondo kilómetros (Aprox)"
                    } else {
                        binding.textViewResultado.text = String.format("%.2f metros = %.4f kilómetros", valor, resultado)
                    }
                }
                binding.radioGramosKg.id -> {
                    resultado = valor / 1000
                    tipoConversion = "Gramos a Kilogramos"

                    if (redondear) {
                        val resRedondo = resultado.roundToInt()
                        binding.textViewResultado.text = "$valor gramos = $resRedondo kilogramos (Aprox)"
                    } else {
                        binding.textViewResultado.text = String.format("%.2f gramos = %.4f kilogramos", valor, resultado)
                    }
                }
                binding.radioCelsiusFahr.id -> {
                    resultado = (valor * 9/5) + 32
                    tipoConversion = "Celsius a Fahrenheit"

                    if (redondear) {
                        val resRedondo = resultado.roundToInt()
                        binding.textViewResultado.text = "$valor °C = $resRedondo °F (Aprox)"
                    } else {
                        binding.textViewResultado.text = String.format("%.2f °C = %.2f °F", valor, resultado)
                    }
                }
                else -> {
                    Toast.makeText(this, "Seleccione un tipo de conversión", Toast.LENGTH_SHORT).show()
                }
            }

            // Guardar temporalmente para la función Guardar (no afecta a lo visual)
            sharedPreferences.edit().apply {
                putString("ultimo_tipo", tipoConversion)
                putFloat("ultimo_valor", valor.toFloat())
                putFloat("ultimo_resultado", resultado.toFloat())
                apply()
            }

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Por favor ingrese un número válido", Toast.LENGTH_SHORT).show()
            binding.editTextValor.error = "Número inválido"
        }
    }

    private fun limpiarCampos() {
        binding.editTextValor.text?.clear()
        binding.textViewResultado.text = "El resultado aparecerá aquí"
        binding.radioMetrosKm.isChecked = true
        binding.checkBoxRedondear.isChecked = false // También reseteamos el checkbox
        binding.editTextValor.error = null
        Toast.makeText(this, "Campos limpiados", Toast.LENGTH_SHORT).show()
    }

    private fun guardarResultado() {
        val resultadoActual = binding.textViewResultado.text.toString()

        if (resultadoActual == "El resultado aparecerá aquí" || resultadoActual.isEmpty()) {
            Toast.makeText(this, "No hay resultado para guardar. Calcule primero.",
                Toast.LENGTH_SHORT).show()
            return
        }

        // Guardar el resultado actual en SharedPreferences
        sharedPreferences.edit().apply {
            putString("resultado_guardado", resultadoActual)
            putLong("fecha_guardado", System.currentTimeMillis())
            apply()
        }

        Toast.makeText(this, "Resultado guardado exitosamente", Toast.LENGTH_SHORT).show()
    }

    private fun mostrarResultadoGuardado() {
        val resultadoGuardado = sharedPreferences.getString("resultado_guardado", null)

        if (resultadoGuardado != null) {
            binding.textViewResultado.text = "Último guardado:\n$resultadoGuardado"

            // Obtener información adicional para el Toast
            val tipo = sharedPreferences.getString("ultimo_tipo", "")

            Toast.makeText(
                this,
                "Recuperado conversión de: $tipo",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(this, "No hay resultados guardados", Toast.LENGTH_SHORT).show()
            binding.textViewResultado.text = "No hay datos guardados"
        }
    }
}