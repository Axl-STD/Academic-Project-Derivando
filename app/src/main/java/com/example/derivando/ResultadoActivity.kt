package com.example.derivando

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.derivando.databinding.ActivityResultadoBinding

class ResultadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultadoBinding

    @SuppressLint("SetJavaScriptEnabled")

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding =
            ActivityResultadoBinding.inflate(layoutInflater)

        setContentView(binding.root)

        //configuración para que el diseño respete las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(
            binding.main
        ) { v, insets ->

            val barrasSistema =
                insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                )

            v.setPadding(
                barrasSistema.left,
                barrasSistema.top,
                barrasSistema.right,
                barrasSistema.bottom
            )

            insets
        }

        //recuperamos la función que el usuario escribió en la pantalla anterior
        val funcion =
            intent.getStringExtra("funcion") ?: ""

        //aquí es donde calculamos la derivada, es deicr usamos la funciones del archivo derivador.kt
        val derivador =
            Derivador()

        val derivada =
            derivador.derivar(funcion)

        //mostramos la función original y la derivada con el formato matemático bonito
        binding.txvFuncion.text =
            MathFormatter.format(funcion)

        binding.txvDerivada.text =
            MathFormatter.format(derivada)

        //limpiamos las funciones para que GeoGebra no tenga problemas con espacios o signos raros
        //usamos URLEncoder para que el signo + no se convierta en un espacio (lo que GeoGebra interpreta como multiplicación)
        val funcionLimpia = java.net.URLEncoder.encode(funcion.replace(" ", "").replace("−", "-").replace(Regex("\\^([a-zA-Z0-9.]+)")) { "^(${it.groupValues[1]})" }, "UTF-8")
        val derivadaLimpia = java.net.URLEncoder.encode(derivada.replace(" ", "").replace("−", "-").replace(Regex("\\^([a-zA-Z0-9.]+)")) { "^(${it.groupValues[1]})" }, "UTF-8")

        binding.btnVolver.setOnClickListener {
            finish()
        }

        //configuración del WebView para mostrar la gráfica con geogebra

        binding.progressGrafica.visibility =
            View.VISIBLE

        //limpiamos todo rastro de caché para que no haya problemas al cargar nuevas gráficas
        binding.webViewGrafica.clearCache(true)
        binding.webViewGrafica.clearHistory()
        binding.webViewGrafica.clearFormData()
        binding.webViewGrafica.clearSslPreferences()
        binding.webViewGrafica.clearMatches()

        val configuracion: WebSettings =
            binding.webViewGrafica.settings

        //activamos JavaScript porque GeoGebra lo necesita sí o sí
        configuracion.javaScriptEnabled =
            true

        configuracion.domStorageEnabled =
            false

        configuracion.databaseEnabled =
            false

        configuracion.loadWithOverviewMode =
            true

        configuracion.useWideViewPort =
            true

        configuracion.cacheMode =
            WebSettings.LOAD_NO_CACHE

        configuracion.setSupportZoom(true)

        configuracion.loadsImagesAutomatically =
            true

        configuracion.saveFormData =
            false

        binding.webViewGrafica.setBackgroundColor(
            Color.WHITE
        )

        binding.webViewGrafica.webChromeClient =
            WebChromeClient()

        binding.webViewGrafica.webViewClient =
            object : WebViewClient() {

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    super.onPageFinished(view, url)
                    // Quitamos el cargador cuando la página de GeoGebra ya esté lista
                    binding.progressGrafica.visibility =
                        View.GONE
                }
            }

        //generamos un HTML simple que embebe la calculadora clásica de GeoGebra
        val html = """

            <!DOCTYPE html>

            <html>

            <head>

            <meta name="viewport"
            content="width=device-width,
            initial-scale=1.0">

            <style>

            html, body {

                margin:0;
                padding:0;
                width:100%;
                height:100%;
                overflow:hidden;
                background:white;
            }

            iframe {

                width:100%;
                height:100%;
                border:none;
            }

            </style>

            </head>

            <body>

            <iframe

            src="https://www.geogebra.org/classic?embed&toolbar=false&menuBar=false&showAlgebraInput=false&showToolBar=false&showMenuBar=false&showResetIcon=false&enableShiftDragZoom=false&enableLabelDrags=false&enableRightClick=false&showZoomButtons=true&command=y=${funcionLimpia}&command=y=${derivadaLimpia}&t=${System.currentTimeMillis()}"

            allowfullscreen>

            </iframe>

            </body>

            </html>

        """.trimIndent()

        //cargamos el HTML en el WebView
        binding.webViewGrafica.loadDataWithBaseURL(
            null,
            html,
            "text/html",
            "UTF-8",
            null
        )
    }
}
