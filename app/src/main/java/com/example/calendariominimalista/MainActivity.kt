package com.example.calendariominimalista

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalendarioApp()
        }
    }
}

@Composable
fun CalendarioApp() {
    val hoy = Calendar.getInstance()
    var ano by remember { mutableStateOf(hoy.get(Calendar.YEAR)) }
    var mes by remember { mutableStateOf(hoy.get(Calendar.MONTH) + 1) }
    var diaSeleccionado by remember { mutableStateOf<Int?>(null) }
    var temaOscuro by remember { mutableStateOf(true) } // Estado para tema oscuro/claro

    val MESES = arrayOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    val DIAS = arrayOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sab", "Dom")
    val DIAS_FULL = arrayOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")

    // Colores según tema
    val bgPrincipal = if (temaOscuro) Color(0xFF1a1a1a) else Color.White
    val colorTexto = if (temaOscuro) Color.White else Color.Black
    val colorBotonFondo = if (temaOscuro) Color(0xFF2d2d2d) else Color(0xFFE0E0E0)
    val colorBorde = if (temaOscuro) Color(0xFF444444) else Color(0xFFCCCCCC)

    fun titularMes(): String = "${MESES[mes - 1]} $ano"

    fun formatearFecha(dia: Int): String {
        val cal = Calendar.getInstance()
        cal.set(ano, mes - 1, dia)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val nombreDia = DIAS_FULL[(dayOfWeek + 5) % 7]
        val nombreMes = MESES[mes - 1].lowercase()
        return "${nombreDia.replaceFirstChar { it.uppercase() }}, $dia $nombreMes $ano"
    }

    fun obtenerDiasDelMes(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        cal.set(ano, mes - 1, 1)
        val primerDia = cal.get(Calendar.DAY_OF_WEEK)
        val diasDelMes = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val offset = (primerDia + 5) % 7
        return Pair(offset, diasDelMes)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgPrincipal)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Botón de cambio de tema
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { temaOscuro = !temaOscuro },
                modifier = Modifier
                    .height(40.dp)
                    .width(120.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorBotonFondo)
            ) {
                Text(
                    text = if (temaOscuro) "☀️ Claro" else "🌙 Oscuro",
                    fontSize = 14.sp,
                    color = if (temaOscuro) Color.White else Color.Black
                )
            }
        }

        // Título del mes
        Text(
            text = titularMes(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colorTexto,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Grid del calendario
        val (offset, diasDelMes) = obtenerDiasDelMes()
        val hoyCalendar = Calendar.getInstance()
        val diaHoy = hoyCalendar.get(Calendar.DAY_OF_MONTH)
        val mesHoy = hoyCalendar.get(Calendar.MONTH) + 1
        val anoHoy = hoyCalendar.get(Calendar.YEAR)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f)
                .padding(8.dp)
        ) {
            // Encabezados días
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DIAS.forEach { dia ->
                    Text(
                        text = dia,
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorTexto,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // Grid de días
            val totalItems = offset + diasDelMes
            val rows = (totalItems + 6) / 7

            repeat(rows) { rowIndex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(7) { colIndex ->
                        val itemIndex = rowIndex * 7 + colIndex
                        val dia = if (itemIndex >= offset) itemIndex - offset + 1 else 0

                        if (dia == 0 || dia > diasDelMes) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            val bgColor = when {
                                dia == diaHoy && mes == mesHoy && ano == anoHoy -> Color(0xFFFF4C4C)
                                dia == diaSeleccionado -> Color(0xFF33CC66)
                                else -> Color.Transparent
                            }

                            Button(
                                onClick = {
                                    diaSeleccionado = dia
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                shape = androidx.compose.foundation.shape.CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = bgColor),
                                border = androidx.compose.foundation.BorderStroke(2.dp, colorBorde),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = dia.toString(),
                                    fontSize = 22.sp,
                                    color = if (dia == diaHoy && mes == mesHoy && ano == anoHoy || dia == diaSeleccionado) Color.White else colorTexto,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fecha seleccionada
        Text(
            text = if (diaSeleccionado != null) formatearFecha(diaSeleccionado!!) else "Selecciona una fecha",
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.15f)
                .padding(10.dp),
            fontSize = 20.sp,
            color = colorTexto,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Botones de navegación de mes (ABAJO)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    mes--
                    if (mes < 1) {
                        mes = 12
                        ano--
                    }
                    diaSeleccionado = null
                },
                modifier = Modifier
                    .weight(0.2f)
                    .fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(containerColor = colorBotonFondo),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text("◀", fontSize = 22.sp, color = colorTexto)
            }

            Spacer(modifier = Modifier.weight(0.6f))

            Button(
                onClick = {
                    mes++
                    if (mes > 12) {
                        mes = 1
                        ano++
                    }
                    diaSeleccionado = null
                },
                modifier = Modifier
                    .weight(0.2f)
                    .fillMaxHeight(),
                colors = ButtonDefaults.buttonColors(containerColor = colorBotonFondo),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text("▶", fontSize = 22.sp, color = colorTexto)
            }
        }
    }
}