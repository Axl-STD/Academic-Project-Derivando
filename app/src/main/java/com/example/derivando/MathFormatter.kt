package com.example.derivando

import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.SuperscriptSpan

object MathFormatter {
    fun format(text: String): CharSequence {
        //usamos un builder para aplicar estilos sin cambiar el texto original
        val builder = SpannableStringBuilder(text)
        var i = 0
        while (i < builder.length) {
            //buscamos el símbolo de potencia para aplicar el formato de superíndice
            if (builder[i] == '^') {
                val start = i
                var end = i + 1
                
                if (end < builder.length && builder[end] == '(') {
                    // Si hay paréntesis, todo lo de adentro va como exponente
                    var balance = 1
                    var j = end + 1
                    while (j < builder.length && balance > 0) {
                        if (builder[j] == '(') balance++
                        else if (builder[j] == ')') balance--
                        j++
                    }
                    val closingParenthesis = j
                    
                    //ocultamos el ^ y los paréntesis para que se vea más limpio (sin el signo)
                    builder.setSpan(RelativeSizeSpan(0f), start, start + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    builder.setSpan(RelativeSizeSpan(0f), start + 1, start + 2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    builder.setSpan(RelativeSizeSpan(0f), closingParenthesis - 1, closingParenthesis, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    
                    //reducimos el tamaño y lo subimos
                    builder.setSpan(SuperscriptSpan(), start + 2, closingParenthesis - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    builder.setSpan(RelativeSizeSpan(0.7f), start + 2, closingParenthesis - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    
                    i = j - 1
                } else {
                    //si no hay paréntesis solo tomamos números, letras o un menos inicial
                    //solo permitimos el menos si es lo primero tras el ^
                    if (end < builder.length && builder[end] == '-') {
                        end++
                    }
                    while (end < builder.length && (builder[end].isLetterOrDigit() || builder[end] == '.')) {
                        end++
                    }
                    
                    if (end > start + 1) {
                        //ocultamos el ^ para que el exponente flote sinD el signo
                        builder.setSpan(RelativeSizeSpan(0f), start, start + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        builder.setSpan(SuperscriptSpan(), start + 1, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        builder.setSpan(RelativeSizeSpan(0.7f), start + 1, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    i = end - 1
                }
            }
            i++
        }
        return builder
    }
}
