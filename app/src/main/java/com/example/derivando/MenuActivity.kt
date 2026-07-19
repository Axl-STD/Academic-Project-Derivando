package com.example.derivando

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.derivando.databinding.ActivityMenuBinding

class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding =
            ActivityMenuBinding.inflate(layoutInflater)

        setContentView(binding.root)

        //en esta parte ajustamos la vista para que no se pegue a las barras del sistema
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

        //Aca evitamos que salga el teclado del sistema porque tenemos nuestro propio teclado
        binding.edtFuncion.showSoftInputOnFocus =
            false

        //esta parte se encarga de que la función se vea bien, es decir los exponentes se muestren bien mientras escriben
        binding.edtFuncion.addTextChangedListener(object : TextWatcher {
            private var isFormatting = false
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isFormatting || s == null) return
                isFormatting = true
                
                val selectionStart = binding.edtFuncion.selectionStart
                val selectionEnd = binding.edtFuncion.selectionEnd
                
                // Aplicamos el formato visual (exponentes flotantes)
                val formatted = MathFormatter.format(s.toString())
                binding.edtFuncion.setText(formatted)
                
                // Mantenemos el cursor en su lugar
                binding.edtFuncion.setSelection(
                    selectionStart.coerceAtMost(formatted.length),
                    selectionEnd.coerceAtMost(formatted.length)
                )
                
                isFormatting = false
            }
        })

        //configuración de todos los botones numéricos y de símbolos
        binding.btn0.setOnClickListener { insertarTexto("0") }
        binding.btn1.setOnClickListener { insertarTexto("1") }
        binding.btn2.setOnClickListener { insertarTexto("2") }
        binding.btn3.setOnClickListener { insertarTexto("3") }
        binding.btn4.setOnClickListener { insertarTexto("4") }
        binding.btn5.setOnClickListener { insertarTexto("5") }
        binding.btn6.setOnClickListener { insertarTexto("6") }
        binding.btn7.setOnClickListener { insertarTexto("7") }
        binding.btn8.setOnClickListener { insertarTexto("8") }
        binding.btn9.setOnClickListener { insertarTexto("9") }
        binding.btnSuma.setOnClickListener { insertarTexto("+") }
        binding.btnResta.setOnClickListener { insertarTexto("-") }
        binding.btnMultiplicacion.setOnClickListener { insertarTexto("*") }
        binding.btnDivision.setOnClickListener { insertarTexto("/") }
        binding.btnX.setOnClickListener { insertarTexto("x") }
        binding.btnEuler.setOnClickListener { insertarTexto("e") }
        binding.btnPotencia.setOnClickListener { insertarTexto("^") }

        binding.btnParentesis.setOnClickListener {
            //ponemos los paréntesis y dejamos el cursor en medio
            insertarTexto("()")
            binding.edtFuncion.setSelection(
                binding.edtFuncion.selectionStart - 1
            )
        }

        //botones para las funciones trigonométricas rápidas
        binding.btnSin.setOnClickListener { insertarFuncion("sin()") }
        binding.btnCos.setOnClickListener { insertarFuncion("cos()") }
        binding.btnTan.setOnClickListener { insertarFuncion("tan()") }
        binding.btnSec.setOnClickListener { insertarFuncion("sec()") }
        binding.btnCsc.setOnClickListener { insertarFuncion("csc()") }
        binding.btnCot.setOnClickListener { insertarFuncion("cot()") }

        binding.btnBorrar.setOnClickListener {
            borrarTexto()
        }

        binding.btnLimpiar.setOnClickListener {
            binding.edtFuncion.setText("")
        }

        //aca es la navegación manual del cursor
        binding.btnIzquierda.setOnClickListener {
            val cursor = binding.edtFuncion.selectionStart
            if (cursor > 0) {
                binding.edtFuncion.setSelection(cursor - 1)
            }
        }

        binding.btnDerecha.setOnClickListener {
            val cursor = binding.edtFuncion.selectionStart
            val total = binding.edtFuncion.text?.length ?: 0
            if (cursor < total) {
                binding.edtFuncion.setSelection(cursor + 1)
            } else if (total > 0) {
                //si llegamos al final, ponemos un espacio para salir del exponente visualmente
                insertarTexto(" ")
            }
        }

        //al darle a derivar enviamos la función a la otra pantalla
        binding.btnDerivar.setOnClickListener {
            val funcion = binding.edtFuncion.text.toString()
            if (funcion.isNotEmpty()) {
                val intent = Intent(this, ResultadoActivity::class.java)
                intent.putExtra("funcion", funcion)
                startActivity(intent)
            }
        }
    }

    // Método simple para meter texto donde esté el cursor
    private fun insertarTexto(valor: String) {
        val cursor = binding.edtFuncion.selectionStart
        binding.edtFuncion.text?.insert(cursor, valor)
    }

    //se ingresa el texto y dejamos el cursor adentro de los paréntesis
    private fun insertarFuncion(funcion: String) {
        val cursor = binding.edtFuncion.selectionStart
        binding.edtFuncion.text?.insert(cursor, funcion)
        binding.edtFuncion.setSelection(binding.edtFuncion.selectionStart - 1)
    }

    //se borra el carácter justo antes del cursor
    private fun borrarTexto() {
        val cursor = binding.edtFuncion.selectionStart
        val texto = binding.edtFuncion.text
        if (cursor > 0) {
            texto?.delete(cursor - 1, cursor)
        }
    }
}
