package com.jrodart.puentesjuarez

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            textSize = 18f
            setPadding(48, 64, 48, 48)
            text = "Cargando tiempos de CBP..."
        }
        setContentView(tv)

        thread {
            val texto = try {
                val url = "https://raw.githubusercontent.com/Jrodart1/Puente-Zaragoza/main/data.json"
                val historial = JSONArray(URL(url).readText())
                val ultimo = historial.getJSONObject(historial.length() - 1)
                val fecha = ultimo.optString("fecha", "")
                val puentesObj = ultimo.getJSONObject("puentes")

                val sb = StringBuilder("Puentes Juárez - El Paso\nActualizado: $fecha\n\n")
                val nombres = listOf(
                    "zaragoza" to "Zaragoza (Ysleta)",
                    "libre" to "Libre (Córdova)",
                    "santafe" to "Santa Fe",
                    "stanton" to "Stanton (Lerdo)"
                )
                for ((clave, nombre) in nombres) {
                    if (puentesObj.has(clave)) {
                        val p = puentesObj.getJSONObject(clave)
                        val std = p.optJSONObject("standard")
                        val rdy = p.optJSONObject("ready")
                        val stdTxt = std?.let { if (it.isNull("minutos")) it.optString("estado", "Cerrado") else "${it.optInt("minutos")} min" } ?: "N/A"
                        val rdyTxt = rdy?.let { if (it.isNull("minutos")) it.optString("estado", "Cerrado") else "${it.optInt("minutos")} min" } ?: "N/A"
                        sb.append("$nombre\n  Estándar: $stdTxt | Ready: $rdyTxt\n\n")
                    }
                }
                sb.toString()
            } catch (e: Exception) {
                "Error al cargar datos:\n${e.message}"
            }
            runOnUiThread { tv.text = texto }
        }
    }
}
