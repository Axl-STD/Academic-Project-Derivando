package com.example.derivando

class Derivador {

    fun derivar(funcion: String): String {
        //primero limpiamos la función y quitamos espacios
        val expresion =
            funcion
                .replace(" ", "")
                .replace("−", "-")

        //luego aca separamos la expresión en sus partes principales (por sumas y restas)
        val terminos =
            separarTerminos(expresion)

        val derivadas =
            mutableListOf<String>()

        for (termino in terminos) {
            //vamos derivando término por término
            val derivada =
                derivarTermino(termino)

            //si la derivada no es cero, la guardamos
            if (
                derivada.isNotEmpty() &&
                derivada != "0"
            ) {
                derivadas.add(derivada)
            }
        }

        //al final juntamos todas las derivadas individuales
        return unirDerivadas(derivadas)
    }

    //esta función intenta detectar si un término es en realidad una multiplicación
    //o división para aplicar las reglas correspondientes.
    private fun splitProduct(termino: String): Pair<String, String>? {
        val triggers = listOf("sin", "cos", "tan", "sec", "csc", "cot", "e^")

        //regla del cociente para divisiones
        if (termino.contains("/") && !termino.startsWith("(")) {
            val parts = termino.split("/", limit = 2)
            if (parts.size == 2) {
                return Pair(parts[0], parts[1])
            }
        }

        //multiplicación explícita con asterisco
        if (termino.contains("*")) {
            val parts = termino.split("*", limit = 2)
            if (parts.size == 2) {
                return Pair(parts[0], parts[1])
            }
        }

        //multiplicación implícita es decir cuano tenemos funcion elevada a 2x por ejemplo
        for (trigger in triggers) {
            if (termino.contains(trigger)) {
                val index = termino.indexOf(trigger)
                if (index > 0) {
                    val u = termino.substring(0, index).removeSuffix("*")
                    val v = termino.substring(index)
                    if (u.contains("x") || u.matches(Regex("^[+-]?\\d+$"))) {
                        return Pair(u, v)
                    }
                }
            }
        }
        return null
    }

    //aca hacemos que los resultados se meustren de forma mas clara
    private fun formatProd(f: String, g: String): String {
        if (f == "0" || g == "0") return "0"
        if (f == "" || f == "1") return g
        if (f == "-1") return if (g.startsWith("-")) g.substring(1) else "-$g"
        if (g == "1") return f

        //si g es negativa ajustamos los signos para que no quede algo como 2*-3
        if (g.startsWith("-")) {
            val fNegative = if (f.startsWith("-")) f.substring(1) else "-$f"
            val gPositive = g.substring(1)
            return formatProd(fNegative, gPositive)
        }

        val gFormatted = g
        //solo ponemos * si ambos son números, para evitar cosas como 23 en vez de 2*3
        //pero para paréntesis o letras, lo dejamos pegado como en la función original
        val separator = if (f.isNotEmpty() && g.isNotEmpty() && f.last().isDigit() && g.first().isDigit()) "*" else ""
        
        return "$f$separator$gFormatted".replace("+-", "-")
    }

    private fun formatSum(a: String, b: String): String {
        if (a == "0") return b
        if (b == "0") return a
        if (b.startsWith("-")) return "$a - ${b.substring(1)}"
        return "$a + $b"
    }

    //aca dividimos la expresión buscando sumas y restas que no estén entre paréntesis
    private fun separarTerminos(
        expresion: String
    ): List<String> {

        val terminos =
            mutableListOf<String>()

        var terminoActual = ""
        var parentesis = 0

        for (i in expresion.indices) {

            val caracter =
                expresion[i]

            if (caracter == '(') parentesis++
            if (caracter == ')') parentesis--

            if (
                (caracter == '+' || caracter == '-') &&
                i != 0 && parentesis == 0
            ) {

                terminos.add(terminoActual)

                terminoActual = caracter.toString()
            }
            else {

                terminoActual += caracter
            }
        }

        if (terminoActual.isNotEmpty()) {

            terminos.add(terminoActual)
        }

        return terminos
    }

    //esta es la parte central del sistema donde decidimos qué regla de derivación aplicar
    private fun derivarTermino(
        termino: String
    ): String {
        //si es un número solo, su derivada es cero
        if (
            termino.matches(Regex("^[+-]?\\d+$"))
        ) {

            return "0"
        }

        //si detectamos una división usamos la regla del cociente
        if (termino.contains("/")) {
            val parts = termino.split("/", limit = 2)
            val u = parts[0]
            val v = parts[1]
            val du = derivarTermino(u)
            val dv = derivarTermino(v)

            //utilizamos la formual del cociente
            val term1 = formatProd(du, v)
            val term2 = formatProd(u, dv)
            val numerator = formatSum(term1, if (term2.startsWith("-")) term2.substring(1) else "-$term2")
            return "($numerator)/($v)^2"
        }

        //si vemos que es una multiplicación aplicamos la regla del producto
        val product = splitProduct(termino)
        if (product != null) {
            val (u, v) = product
            val du = derivarTermino(u)
            val dv = derivarTermino(v)

            // Aplicamos la formula
            val term1 = formatProd(du, v)
            val term2 = formatProd(u, dv)

            return formatSum(term1, term2)
        }

        //en esta parte manejamos todas las funciones trigonométricas (considerando el signo o coeficiente inicial)
        if (termino.contains("sin")) {
            val coef = extraerCoeficiente(termino, "sin")
            val deriv = derivarFuncionCompuesta(termino, "sin", "cos")
            return formatProd(coef, deriv)
        }

        if (termino.contains("cos")) {
            val coef = extraerCoeficiente(termino, "cos")
            val deriv = derivarFuncionCompuesta(termino, "cos", "-sin")
            return formatProd(coef, deriv)
        }

        if (termino.contains("tan")) {
            val coef = extraerCoeficiente(termino, "tan")
            val deriv = derivarFuncionCompuesta(termino, "tan", "sec^2")
            return formatProd(coef, deriv)
        }

        if (termino.contains("sec")) {
            val coef = extraerCoeficiente(termino, "sec")
            val deriv = derivarFuncionCompuesta(termino, "sec", "sec(arg)tan")
            return formatProd(coef, deriv)
        }

        if (termino.contains("csc")) {
            val coef = extraerCoeficiente(termino, "csc")
            val deriv = derivarFuncionCompuesta(termino, "csc", "-csc(arg)cot")
            return formatProd(coef, deriv)
        }

        if (termino.contains("cot")) {
            val coef = extraerCoeficiente(termino, "cot")
            val deriv = derivarFuncionCompuesta(termino, "cot", "-csc^2")
            return formatProd(coef, deriv)
        }

        //para las exponenciales con base 'e' usamos esta parte
        if (termino.contains("e^")) {
            val coef = extraerCoeficiente(termino, "e^")
            val arg = termino.substringAfter("e^").removeSurrounding("(", ")")
            val darg = derivarTermino(if (arg.isEmpty()) "x" else arg)
            if (darg == "0" && arg != "x") return "0" //aplciamos condicion para las constantes como e^2, la derivada es 0
            val dPrefix = if (darg == "1") "" else darg
            val derivE = formatProd(dPrefix, "e^($arg)")
            return formatProd(coef, derivE)
        }

        //aplicamos regla de la cadena seniclla para potencias por ejemplo 2x^3
        if (termino.contains("^") && (termino.startsWith("(") || termino.contains("("))) {
            //extraemos base y exponente
            val base = termino.substringBeforeLast("^").removeSurrounding("(", ")").removePrefix("-").removePrefix("+")
            val exponenteStr = termino.substringAfterLast("^")
            if (exponenteStr.all { it.isDigit() }) {
                val n = exponenteStr.toInt()
                val db = derivarTermino(base)
                
                //aplicamos la fórmula correspondiente
                val nuevoExp = n - 1
                val outerDeriv = if (nuevoExp == 1) "$n($base)" else "$n($base)^$nuevoExp"
                
                val resultado = formatProd(outerDeriv, db)
                //si el término original era negativo, lo mantenemos
                return if (termino.startsWith("-")) formatProd("-1", resultado) else resultado
            }
        }

        //Si no es nada de lo anterior, probamos si es un polinomio normal
        return derivarPolinomio(termino)
    }

    //extraemos el número o signo que acompaña a una función por ejemplo -2 en -2sin(x)
    private fun extraerCoeficiente(termino: String, funcion: String): String {
        val antes = termino.substringBefore(funcion)
        return when {
            antes.isEmpty() || antes == "+" -> "1"
            antes == "-" -> "-1"
            else -> antes.removeSuffix("*")
        }
    }

    //función para derivar polinomios
    private fun derivarPolinomio(
        termino: String
    ): String {

        val limpio = termino.replace("(", "").replace(")", "")

        if (limpio == "x") {

            return "1"
        }

        if (
            Regex("^[+-]?\\d*x$")
                .matches(limpio)
        ) {

            val coeficiente =
                limpio
                    .replace("x", "")
                    .replace("+", "")

            return when (coeficiente) {

                "", "+" -> "1"

                "-" -> "-1"

                else -> coeficiente
            }
        }

        if (
            Regex("^[+-]?\\d*x\\^\\d+$")
                .matches(limpio)
        ) {

            val partes =
                limpio.split("x^")

            var coeficienteTexto =
                partes[0]
                    .replace("+", "")

            val exponente =
                partes[1].toInt()

            if (
                coeficienteTexto == "" ||
                coeficienteTexto == "+"
            ) {

                coeficienteTexto = "1"
            }

            if (coeficienteTexto == "-") {

                coeficienteTexto = "-1"
            }

            val coeficiente =
                coeficienteTexto.toInt()

            val nuevoCoeficiente =
                coeficiente * exponente

            val nuevoExponente =
                exponente - 1

            return when (nuevoExponente) {

                1 -> {

                    if (nuevoCoeficiente == 1) {

                        "x"
                    }
                    else if (nuevoCoeficiente == -1) {

                        "-x"
                    }
                    else {

                        "${nuevoCoeficiente}x"
                    }
                }

                0 -> {

                    "$nuevoCoeficiente"
                }

                else -> {

                    if (nuevoCoeficiente == 1) {

                        "x^${nuevoExponente}"
                    }
                    else if (nuevoCoeficiente == -1) {

                        "-x^${nuevoExponente}"
                    }
                    else {

                        "${nuevoCoeficiente}x^${nuevoExponente}"
                    }
                }
            }
        }

        return "0"
    }

    //Función para derivar las funciones exponenciales

    //Aca derivamos funciones como sinx, cos2x
    private fun derivarFuncionCompuesta(termino: String, funcName: String, derivName: String): String {
        val arg = termino.substringAfter("$funcName(").substringBeforeLast(")")
        val darg = derivarTermino(if (arg.isEmpty()) "x" else arg)

        val finalDeriv = when {
            derivName == "sec(arg)tan" -> "sec($arg)tan($arg)"
            derivName == "-csc(arg)cot" -> "-csc($arg)cot($arg)"
            derivName.startsWith("-") -> "-${derivName.substring(1)}($arg)"
            else -> "$derivName($arg)"
        }

        return formatProd(darg, finalDeriv)
    }

    private fun derivarExponencial(
        termino: String
    ): String {

        if (termino == "e^x") {

            return "e^x"
        }

        if (
            Regex("^e\\^\\d+x$")
                .matches(termino)
        ) {

            val numero =
                termino
                    .replace("e^", "")
                    .replace("x", "")
                    .toInt()

            return "${numero}e^${numero}x"
        }

        return "e^x"
    }

    //función para obtener coeficiente trigonométrico
    private fun obtenerCoeficienteTrigonometrico(
        termino: String,
        funcion: String
    ): String {

        val coeficiente =
            termino
                .replace(funcion, "")
                .replace("(x)", "")
                .replace("x", "")

        return when (coeficiente) {

            "", "+" -> "1"

            "-" -> "-1"

            else -> coeficiente
        }
    }

    //función para unir las derivadas individuales en una sola cadena
    private fun unirDerivadas(
        derivadas: List<String>
    ): String {

        if (derivadas.isEmpty()) {

            return "0"
        }

        var resultado = ""

        for ((index, derivada) in derivadas.withIndex()) {

            if (index == 0) {

                resultado += derivada
            }
            else {

                if (derivada.startsWith("-")) {

                    resultado += " ${derivada}"
                }
                else {

                    resultado += " + ${derivada}"
                }
            }
        }

        return resultado
            .replace("+ -", "- ")
            .replace("--", "+")
    }
}