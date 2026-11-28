package com.example.calculadora
import org.mariuszgromada.math.mxparser.Expression

class Operaciones {

    /*Las operaciones de la calculadora científica usan la libreria MXparser para permitir
    expresiones complejas. La lógica de la calculadora básica es secuencial (5+5*2=20)
    mientras en la científica se respeta la prioridad de las operaciones (5+5*2=15) y permite
    usar encademaniemto y anidaciones como parentesis ((5+5)*2=20)
    La calculadora básica emplea métodos para cada operación y la científica
    emplea uno solo para todas las operaciones que llama a la biblioteca específica.
     */
    fun sumar(num1: Double, num2: Double): Double {
        return num1 + num2
    }

    fun restar(num1: Double, num2: Double): Double {
        return num1 - num2
    }

    fun multiplicar(num1: Double, num2: Double): Double {
        return num1 * num2
    }

    fun dividir(num1: Double, num2: Double): Double {
        require(num2 != 0.0)
        return num1 / num2
    }

    fun porcentaje(num1: Double, num2: Double, operacion: String): Double{
        require(num2 !=0.0)
        when(operacion){
            "%"->return num1*(num2/100)
            "/"->return num1/(num2/100)
            "*"->return num1*(num2/100)
            "-"->return num1-(num1*(num2/100))
            "+"->return num1+(num1*(num2/100))
            else->return 0.0
        }
    }

    fun calculoC(expresion: String): Double{
        return Expression(expresion).calculate()

    }



}