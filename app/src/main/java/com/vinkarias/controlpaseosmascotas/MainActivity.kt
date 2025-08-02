package com.vinkarias.controlpaseosmascotas


import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vinkarias.controlpaseosmascotas.datos.BaseDeDatosPaseos
import com.vinkarias.controlpaseosmascotas.datos.EntidadPaseoMascota
import com.vinkarias.controlpaseosmascotas.modelovista.ModeloVistaPaseos
import com.vinkarias.controlpaseosmascotas.repositorio.RepositorioPaseosMascotas
import com.vinkarias.controlpaseosmascotas.ui.theme.ControlPaseosMascotasTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


// Clase principal de la actividad
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ControlPaseosMascotasTheme {
                // Un contenedor de superficie que usa el color de fondo del tema [cite: 191]
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Aquí se inicia la aplicación principal [cite: 191]
                    AplicacionPaseosMascotas()
                }
            }
        }
    }
}

// Composable principal de la aplicación [cite: 191]
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AplicacionPaseosMascotas() {
    // Obtención del contexto para la base de datos [cite: 310]
    val context = LocalContext.current
    // Inicialización de la base de datos (patrón Singleton) [cite: 311]
    val baseDeDatos = BaseDeDatosPaseos.obtenerBaseDeDatos(context)
    // Inicialización del repositorio, inyectando el DAO de la base de datos [cite: 312]
    val repositorio = RepositorioPaseosMascotas(baseDeDatos.accesoDatosPaseos())
    // Inicialización del ViewModel, inyectando el repositorio [cite: 313]
    val viewModel: ModeloVistaPaseos = viewModel { ModeloVistaPaseos(repositorio) }

    // Estado para controlar la visibilidad del formulario de nuevo paseo
    var mostrarFormulario by remember { mutableStateOf(false) }

    Scaffold( // Estructura base de la pantalla
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("🐾 Control de Paseos") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarFormulario = true }) { //
                Icon(Icons.Filled.Add, "Agregar nuevo paseo")
            }
        }
    )
    { paddingValues -> // paddingValues para asegurar que el contenido no se superponga con la barra superior
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()), // Permite el desplazamiento de todo el contenido
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sección de estadísticas [cite: 220]
            EstadisticasCard(viewModel = viewModel)
            Spacer(modifier = Modifier.height(16.dp))

            // Lista de paseos
            ListaDePaseos(viewModel = viewModel, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp))
        }

        // Muestra el formulario si 'mostrarFormulario' es true
        if (mostrarFormulario) {
            FormularioNuevoPaseo(
                viewModel = viewModel,
                onDismiss = { mostrarFormulario = false } // Función para cerrar el diálogo
            )
        }
    }
}

// Composable para mostrar las estadísticas de ganancias [cite: 220]
@Composable
fun EstadisticasCard(viewModel: ModeloVistaPaseos) {
    // Recolecta el total ganado del ViewModel reactivamente [cite: 221]
    val totalGanado by viewModel.totalGanado.collectAsState()

    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AttachMoney,
                contentDescription = "Total Ganado",
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Total Ganado:",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatearDinero(totalGanado ?: 0.0), // Muestra 0.0 si es null [cite: 222]
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}


// Composable para la lista de paseos
@Composable
fun ListaDePaseos(viewModel: ModeloVistaPaseos, contentPadding: PaddingValues) {

        // Recolecta la lista de paseos del ViewModel reactivamente [cite: 156]
    val paseos by viewModel.paseos.collectAsState()

    if (paseos.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "No hay paseos",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "¡Todavía no tienes paseos registrados!",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Usa el botón '+' para añadir tu primer paseo.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding, // Usas el parámetro que recibes
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(paseos) { paseo ->
                TarjetaPaseo(paseo = paseo, viewModel = viewModel)
            }
        }
    }
}

// Composable para una tarjeta individual de paseo
@Composable
fun TarjetaPaseo(paseo: EntidadPaseoMascota, viewModel: ModeloVistaPaseos) {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL"))
    val timeFormatter = SimpleDateFormat("HH:mm", Locale("es", "CL"))

    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable {
                // Puedes añadir lógica para editar o ver detalles del paseo aquí
                viewModel.cambiarEstadoPago(paseo) // Alternar estado de pago al hacer click [cite: 250]
            }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${paseo.nombreMascota} (${paseo.tipoMascota})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Cliente: ${paseo.nombreCliente}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Duración: ${paseo.duracionHoras} horas", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Tarifa/hora: ${formatearDinero(paseo.tarifaPorHora)}", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Monto Total: ${formatearDinero(paseo.montoTotal)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Fecha: ${dateFormatter.format(paseo.fecha)} - ${timeFormatter.format(paseo.fecha)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (paseo.notas.isNotBlank()) {
                Text(text = "Notas: ${paseo.notas}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Chip de estado de pago
            AssistChip(
                onClick = { viewModel.cambiarEstadoPago(paseo) }, // [cite: 250]
                label = {
                    Text(
                        text = if (paseo.estaPagado) "Pagado" else "Pendiente",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (paseo.estaPagado) Icons.Filled.CheckCircle else Icons.Filled.HourglassEmpty,
                        contentDescription = if (paseo.estaPagado) "Pagado" else "Pendiente"
                    )
                },
                colors = AssistChipDefaults.assistChipColors( // <--- Asegúrate de usar AssistChipDefaults
                    containerColor = if (paseo.estaPagado) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                    labelColor = if (paseo.estaPagado) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                    leadingIconContentColor = if (paseo.estaPagado) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                )
            )
        }
    }
}


// Composable para el formulario de agregar/editar paseo
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioNuevoPaseo(viewModel: ModeloVistaPaseos, onDismiss: () -> Unit) {
    // Obtener estados del ViewModel [cite: 208]
    val nombreMascota by viewModel.nombreMascota.collectAsState()
    val tipoMascota by viewModel.tipoMascota.collectAsState()
    val nombreCliente by viewModel.nombreCliente.collectAsState()
    val duracionHoras by viewModel.duracionHoras.collectAsState()
    val tarifaPorHora by viewModel.tarifaPorHora.collectAsState()
    val notas by viewModel.notas.collectAsState()
    val fechaPaseo by viewModel.fechaPaseo.collectAsState()

    val contexto = LocalContext.current

    // Lista de tipos de mascota (ejemplo)
    val tiposMascota = listOf("Perro", "Gato", "Pájaro", "Conejo", "Otro")
    var expandedTipoMascota by remember { mutableStateOf(false) } // Estado local para el dropdown

    // Para el DatePicker
    val year: Int
    val month: Int
    val day: Int
    val calendar = Calendar.getInstance()
    year = calendar.get(Calendar.YEAR)
    month = calendar.get(Calendar.MONTH)
    day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        contexto,
        { _: Any?, selectedYear: Int, selectedMonth: Int, selectedDayOfMonth: Int -> // <-- Aquí el primer parámetro es Any?
            val currentCalendar = Calendar.getInstance().apply { time = fechaPaseo }
            val newCalendar = Calendar.getInstance()
            newCalendar.set(selectedYear, selectedMonth, selectedDayOfMonth)
            newCalendar.set(Calendar.HOUR_OF_DAY, currentCalendar.get(Calendar.HOUR_OF_DAY))
            newCalendar.set(Calendar.MINUTE, currentCalendar.get(Calendar.MINUTE))
            newCalendar.set(Calendar.SECOND, 0)
            newCalendar.set(Calendar.MILLISECOND, 0)
            viewModel.actualizarFechaPaseo(newCalendar.time)
        }, year, month, day
    )
    // Para el TextField que abre el DatePicker
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState().value
    if (isPressed) {
        datePickerDialog.show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo Paseo de Mascota") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()), // Permite desplazamiento en el formulario
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Campo Nombre Mascota
                OutlinedTextField(
                    value = nombreMascota,
                    onValueChange = { viewModel.actualizarNombreMascota(it) },
                    label = { Text("Nombre Mascota") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Dropdown Tipo Mascota
                ExposedDropdownMenuBox(
                    expanded = expandedTipoMascota,
                    onExpandedChange = { expandedTipoMascota = !expandedTipoMascota },
                    modifier = Modifier.fillMaxWidth() // <--- Modificador para el Box
                ) {
                    OutlinedTextField(
                        value = tipoMascota,
                        onValueChange = { viewModel.actualizarTipoMascota(it) },
                        readOnly = true, // No editable, solo seleccionable
                        label = { Text("Tipo Mascota") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTipoMascota) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(), //

                    )
                    DropdownMenu(
                        expanded = expandedTipoMascota,
                        onDismissRequest = { expandedTipoMascota = false },
                        modifier = Modifier.exposedDropdownSize() // Se ajusta al tamaño del TextField
                    )

                    {
                        tiposMascota.forEach { tipo -> DropdownMenuItem(   text = { Text(tipo) },     onClick = {
                                    viewModel.actualizarTipoMascota(tipo)
                                    expandedTipoMascota = false
                                }
                            )
                        }
                    }
                }

                // Campo Nombre Cliente
                OutlinedTextField(
                    value = nombreCliente,
                    onValueChange = { viewModel.actualizarNombreCliente(it) },
                    label = { Text("Nombre Cliente") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo Duración Horas
                OutlinedTextField(
                    value = duracionHoras,
                    onValueChange = { viewModel.actualizarDuracionHoras(it) },
                    label = { Text("Duración (horas)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo Tarifa Por Hora
                OutlinedTextField(
                    value = tarifaPorHora,
                    onValueChange = { viewModel.actualizarTarifaPorHora(it) },
                    label = { Text("Tarifa por Hora ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo de fecha (clicable para abrir DatePicker)
                OutlinedTextField(
                    value = SimpleDateFormat("dd/MM/yyyy", Locale("es", "CL")).format(fechaPaseo),
                    onValueChange = {}, // No se edita directamente
                    readOnly = true,
                    label = { Text("Fecha del Paseo") },
                    trailingIcon = { Icon(Icons.Filled.DateRange, "Seleccionar fecha") },
                    modifier = Modifier
                        .fillMaxWidth(),
                    interactionSource = interactionSource // Asocia el interactionSource
                )

                // Monto Total (se actualiza automáticamente)
                Text(
                    text = "💰 Total: ${formatearDinero(viewModel.calcularMontoTotal())}", // [cite: 241]
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Campo Notas
                OutlinedTextField(
                    value = notas,
                    onValueChange = { viewModel.actualizarNotas(it) },
                    label = { Text("Notas (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.agregarPaseo() // Llama a la función del ViewModel para guardar [cite: 401]
                    onDismiss() // Cierra el diálogo después de guardar
                },
                enabled = viewModel.formularioEsValido() // Habilita el botón solo si el formulario es válido
            ) {
                Text("Guardar Paseo")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Cancelar")
            }
        }
    )
}

// Función para formatear dinero en moneda chilena
fun formatearDinero(cantidad: Double): String {
    val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
    return formato.format(cantidad)
}


// Composable de Previsualización (solo para diseño en Android Studio)
@Preview(showBackground = true, widthDp = 320)
@Composable
fun AplicacionPaseosMascotasPreview() {
    ControlPaseosMascotasTheme {
        AplicacionPaseosMascotas()
    }
}

