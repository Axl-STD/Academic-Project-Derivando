package com.example.derivando

import org.junit.Test
import org.junit.Assert.*

class DerivadorTest {
    private val derivador = Derivador()

    @Test
    fun testDerivadaPolinomioCompleto() {
        val funcion = "5x^3-2x^2+7x-4"
        val resultado = derivador.derivar(funcion)
        println("Resultado completo: $resultado")
        assertEquals("15x^2 -4x + 7", resultado)
    }

    @Test
    fun testDerivadaPolinomioSimple() {
        val funcion = "x^2+x"
        val resultado = derivador.derivar(funcion)
        println("Resultado simple: $resultado")
        assertEquals("2x + 1", resultado)
    }

    @Test
    fun testDerivadaProducto() {
        val funcion = "x^2*cos(x)"
        val resultado = derivador.derivar(funcion)
        println("Resultado producto: $resultado")
        assertEquals("2xcos(x) - x^2sin(x)", resultado)
    }

    @Test
    fun testDerivadaProductoImplicito() {
        val funcion = "x^3sin(x)"
        val resultado = derivador.derivar(funcion)
        println("Resultado producto implícito: $resultado")
        assertEquals("3x^2sin(x) + x^3cos(x)", resultado)
    }

    @Test
    fun testDerivadaExponencialProducto() {
        val funcion = "x*e^x"
        val resultado = derivador.derivar(funcion)
        println("Resultado exponencial producto: $resultado")
        assertEquals("e^x + xe^(x)", resultado)
    }

    @Test
    fun testDerivadaCociente() {
        val funcion = "x/cos(x)"
        val resultado = derivador.derivar(funcion)
        println("Resultado cociente: $resultado")
        assertEquals("(cos(x) + xsin(x))/(cos(x))^2", resultado)
    }

    @Test
    fun testDerivadaCadenaTrig() {
        val funcion = "sin(x^2)"
        val resultado = derivador.derivar(funcion)
        println("Resultado cadena trig: $resultado")
        assertEquals("2xcos(x^2)", resultado)
    }

    @Test
    fun testDerivadaCadenaExp() {
        val funcion = "e^(x^2)"
        val resultado = derivador.derivar(funcion)
        println("Resultado cadena exp: $resultado")
        assertEquals("2xe^(x^2)", resultado)
    }

    @Test
    fun testDerivadaCadenaPolinomio() {
        val funcion = "(2x)^2"
        val resultado = derivador.derivar(funcion)
        println("Resultado cadena polinomio: $resultado")
        // ((2x)^2)' = 2(2x)^1 * (2) = 4(2x) or 8x or 2(2x)*2
        assertTrue("Resultado actual: $resultado", resultado.contains("4(2x)") || resultado.contains("8x") || resultado.contains("2(2x)*2"))
    }

    @Test
    fun testCasosImagenes() {
        // 1. 3sin(x) + 4x^2 -> 3cos(x) + 8x
        val f1 = "3sin(x)+4x^2"
        val r1 = derivador.derivar(f1)
        println("r1: $r1")
        assertTrue(r1.contains("3cos(x)") && r1.contains("8x"))

        // 2. e^(2x) + 5 -> 2e^(2x)
        val f2 = "e^(2x)+5"
        val r2 = derivador.derivar(f2)
        println("r2: $r2")
        assertEquals("2e^(2x)", r2)

        // 3. -4x^2 - cos(x) -> -8x + sin(x)
        val f3 = "-4x^2-cos(x)"
        val r3 = derivador.derivar(f3)
        println("r3: $r3")
        assertTrue(r3.contains("-8x") && r3.contains("sin(x)"))

        // 4. x^3 + 7x - sec(x) -> 3x^2 + 7 - sec(x)tan(x)
        val f4 = "x^3+7x-sec(x)"
        val r4 = derivador.derivar(f4)
        println("r4: $r4")
        assertTrue(r4.contains("3x^2") && r4.contains("7") && r4.contains("sec(x)tan(x)"))
        
        // 5. x^(2) support
        val f5 = "x^(2)"
        val r5 = derivador.derivar(f5)
        println("r5: $r5")
        assertEquals("2x", r5)
    }
}
