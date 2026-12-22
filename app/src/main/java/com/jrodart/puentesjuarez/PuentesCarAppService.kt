package com.jrodart.puentesjuarez

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator
import org.json.JSONArray
import java.net.URL
import kotlin.concurrent.thread

class PuentesCarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator {
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    }

    override fun onCreateSession(): Session {
        return object : Session() {
            override fun onCreateScreen(intent: Intent): Screen {
                return PuentesScreen(carContext)
            }
        }
    }
}

class PuentesScreen(carContext: CarContext) : Screen(carContext) {

    private var listaPuentes: List<Pair<String, String>> = listOf(
        "Cargando..." to "Consultando tiempos de CBP"
    )

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        thread {
            try {
                val url = "https://raw.githubusercontent.com/Jrodart1/Puente-Zaragoza/main/data.json"
                val jsonText = URL(url).readText()
                val historial = JSONArray(jsonText)
                val ultimo = historial.getJSONObject(historial.length() - 1)
                val puentesObj = ultimo.getJSONObject("puentes")

                val nombres = listOf(
                    "zaragoza" to "Zaragoza (Ysleta)",
                    "libre" to "Libre (Córdova)",
                    "santafe" to "Santa Fe",
                    "stanton" to "Stanton (Lerdo)"
                )

                val resultados = mutableListOf<Pair<String, String>>()
                for ((clave, nombre) in nombres) {
                    if (puentesObj.has(clave)) {
                        val p = puentesObj.getJSONObject(clave)
                        val std = p.optJSONObject("standard")
                        val rdy = p.optJSONObject("ready")

                        val stdMin = std?.let {
                            if (it.isNull("minutos")) it.optString("estado", "Cerrado")
                            else "${it.optInt("minutos")} min"
                        } ?: "N/A"

                        val rdyMin = rdy?.let {
                            if (it.isNull("minutos")) it.optString("estado", "Cerrado")
                            else "${it.optInt("minutos")} min"
                        } ?: "N/A"

                        resultados.add(nombre to "Estándar: $stdMin  |  Ready: $rdyMin")
                    }
                }

                if (resultados.isNotEmpty()) {
                    listaPuentes = resultados
                }
            } catch (e: Exception) {
                listaPuentes = listOf("Error de conexión" to "Toca actualizar para reintentar")
            }
            invalidate()
        }
    }

    override fun onGetTemplate(): Template {
        val listBuilder = ItemList.Builder()
        for ((titulo, subtitulo) in listaPuentes) {
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(titulo)
                    .addText(subtitulo)
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setTitle("Puentes Juárez - El Paso")
            .setSingleList(listBuilder.build())
            .setHeaderAction(Action.APP_ICON)
            .build()
    }
}
