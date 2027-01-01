package com.adrireydev.ancla.avisos

import com.adrireydev.ancla.data.RepositorioTareas
import com.adrireydev.ancla.data.Tarea
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

//============ PIEZAS DE MENTIRA ============
// Cumplen los mismos contratos que Room y las alarmas, pero guardan todo en la RAM.
// Así se prueban las reglas sin móvil ni base de datos.

private class TareasDeMentira(vararg iniciales: Tarea) : RepositorioTareas {
    val guardadas = iniciales.associateBy { it.id }.toMutableMap()
    override val tareas: Flow<List<Tarea>> get() = flowOf(guardadas.values.toList())

    override suspend fun guardar(tarea: Tarea): Long {
        guardadas[tarea.id] = tarea
        return tarea.id
    }

    override suspend fun cambiarVersionMinima(id: Long, minima: String?) {
        guardadas[id] = guardadas.getValue(id).copy(versionMinima = minima)
    }

    override suspend fun cambiarRecordatorio(id: Long, cuando: Long?) {
        guardadas[id] = guardadas.getValue(id).copy(recordatorio = cuando)
    }

    override suspend fun conAvisoPendiente(ahora: Long): List<Tarea> =
        guardadas.values.filter { tarea -> tarea.recordatorio?.let { it > ahora } ?: false }
}

private class DespertadorDeMentira : Despertador {
    // Id de la tarea y hora de su alarma.
    val alarmas = mutableMapOf<Long, Long>()

    override fun programar(tarea: Tarea, cuando: Long) {
        alarmas[tarea.id] = cuando
    }

    override fun cancelar(tarea: Tarea) {
        alarmas.remove(tarea.id)
    }
}

//============ PRUEBAS DE LOS RECORDATORIOS ============
class RecordatoriosTest {
    // Una hora fija: la prueba da siempre lo mismo.
    private val zona = ZoneId.systemDefault()
    private val hoy = LocalDate.of(2027, 1, 1)
    private val ahora = hoy.atTime(22, 0).atZone(zona).toInstant().toEpochMilli()

    private val cocina = Tarea(id = 1, texto = "Limpiar cocina")
    private val despertador = DespertadorDeMentira()

    @Test
    fun `en 10 minutos guarda la hora y pone la alarma`() = runBlocking {
        val tareas = TareasDeMentira(cocina)
        Recordatorios(tareas, despertador) { ahora }.enMinutos(cocina, 10)

        val esperada = ahora + 600_000
        assertEquals(esperada, tareas.guardadas.getValue(1).recordatorio)
        assertEquals(esperada, despertador.alarmas[1])
    }

    @Test
    fun `manana pone el aviso a las nueve`() = runBlocking {
        val tareas = TareasDeMentira(cocina)
        Recordatorios(tareas, despertador) { ahora }.manana(cocina)

        val esperada = hoy.plusDays(1).atTime(9, 0).atZone(zona).toInstant().toEpochMilli()
        assertEquals(esperada, despertador.alarmas[1])
    }

    @Test
    fun `quitar borra la hora y la alarma`() = runBlocking {
        val tareas = TareasDeMentira(cocina)
        val recordatorios = Recordatorios(tareas, despertador) { ahora }
        recordatorios.enMinutos(cocina, 10)
        recordatorios.quitar(cocina)

        assertNull(tareas.guardadas.getValue(1).recordatorio)
        assertNull(despertador.alarmas[1])
    }

    @Test
    fun `tras reiniciar solo vuelven los avisos que no han llegado`() = runBlocking {
        val futura = Tarea(id = 1, texto = "Futura", recordatorio = ahora + 1)
        val pasada = Tarea(id = 2, texto = "Pasada", recordatorio = ahora - 1)
        val sinAviso = Tarea(id = 3, texto = "Sin aviso")
        Recordatorios(TareasDeMentira(futura, pasada, sinAviso), despertador) { ahora }.recuperar()

        assertEquals(mapOf(1L to ahora + 1), despertador.alarmas.toMap())
    }
}
