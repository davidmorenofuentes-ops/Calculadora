package com.example.calculadora
import org.mariuszgromada.math.mxparser.Expression
import org.mariuszgromada.math.mxparser.License
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.calculadora.databinding.ActivityMainBinding
import android.util.Log
import android.content.res.Configuration

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val operaciones = Operaciones()

    private var numConsola = ""
    private var primerNum = 0.0
    private var operacion = ""
    private var resultadoMostrado = false
    private var porcentaje = false
    private var expresionC=""
    private val funciones = ArrayDeque<String>()
    private var potencia=false





    private fun calcular() {
        if (numConsola.isNotEmpty() && operacion.isNotEmpty()) {
            val segundoNum = numConsola.toDouble()
            val resultado = if (porcentaje) {
                segundoNum}
            else { when (operacion) {
                    "/" -> operaciones.dividir(primerNum, segundoNum)
                    "*" -> operaciones.multiplicar(primerNum, segundoNum)
                    "-" -> operaciones.restar(primerNum, segundoNum)
                    "+" -> operaciones.sumar(primerNum, segundoNum)
                    "%" -> operaciones.porcentaje(primerNum, segundoNum, operacion)


                    else -> return
                }
            }
            numConsola = resultado.toString()
            primerNum = resultado
            operacion = ""
            resultadoMostrado=true
            porcentaje=false

        }
    }

    private fun seleccion(selec: String) {
        if (resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
            Vertical(selec)
        } else {
            Horizontal(selec)
        }
    }

    private fun cerrarParenteis() {
        binding.txtConsola.text =
            expresionC + ")".repeat(funciones.size)
    }
        private fun Vertical(selec: String){
                when (selec) {
                    in "0".."9" -> {
                        if (resultadoMostrado) {
                            numConsola = ""
                            resultadoMostrado = false
                        }
                        numConsola += selec
                        binding.txtConsola.text = numConsola
                    }

                    "+", "-", "*", "/" -> {
                        if (numConsola.isNotEmpty()) {

                            if (operacion.isNotEmpty()) {
                                calcular()
                            } else {
                                primerNum = numConsola.toDouble()
                            }
                            operacion = selec
                            numConsola = ""
                            resultadoMostrado = false

                            binding.txtConsola.text = "$primerNum $operacion"
                        }
                }

                    "=" -> {
                        calcular()
                        binding.txtConsola.text = numConsola
                        resultadoMostrado = true

                    }

                    "C" -> {
                        primerNum = 0.0
                        numConsola = ""
                        binding.txtConsola.text = ""
                    }

                    "del" -> {
                        if (numConsola.isNotEmpty()) {
                            numConsola = numConsola.dropLast(1)
                            binding.txtConsola.text = numConsola
                        }
                    }

                    "neg" -> {
                        if (numConsola.isNotEmpty()) {
                            numConsola = (numConsola.toDouble() * -1).toString()
                            binding.txtConsola.text = numConsola
                        }
                    }

                    "," -> {
                        if (!numConsola.contains(".")) {
                            numConsola += "."
                            binding.txtConsola.text = numConsola
                        }
                    }

                    "%" -> {
                        if (numConsola.isNotEmpty()) {
                            val segundoNum = numConsola.toDouble()

                            if (operacion.isEmpty()) {
                                primerNum = segundoNum
                                numConsola = ""
                                operacion = "%"
                            } else {
                                numConsola = operaciones.porcentaje(
                                    primerNum, segundoNum, operacion
                                ).toString()
                                porcentaje = true
                                resultadoMostrado = true
                            }

                            binding.txtConsola.text = numConsola
                        }
                    }
                }
            }

    private fun Horizontal(selec: String) {
        println("Botón recibido: [$selec]")
        println("Texto recibido: ${selec.toCharArray().map { it.code }}")

        when {
            selec.length == 1 && selec[0] in '0'..'9' -> {
                if (resultadoMostrado) {
                    expresionC = ""
                    resultadoMostrado = false
                }
                expresionC += selec
                cerrarParenteis()
            }

            selec in listOf("+", "-", "*", "/") -> {
                if (funciones.isNotEmpty()) {
                    expresionC += ")"
                    funciones.removeLast()
                }

                if (potencia) {
                    potencia = false
                }

                expresionC += selec
                binding.txtConsola.text = expresionC
            }

            selec == "del" -> {
                if (expresionC.isNotEmpty()) {
                    expresionC = expresionC.dropLast(1)
                    binding.txtConsola.text = expresionC
                }
            }

            selec == "C" -> {
                if (funciones.isNotEmpty()) {
                    funciones.clear()
                }
                potencia = false
                expresionC = ""
                binding.txtConsola.text = expresionC
            }

            selec == "neg" -> {
                val operador = expresionC.indexOfLast { it in "+*/-(" }
                val parteAnterior = expresionC.substring(0, operador + 1)
                val numero = expresionC.substring(operador + 1)

                if (numero.isNotEmpty()) {
                    if (numero.startsWith("-")) {
                        expresionC = parteAnterior + numero.drop(1)
                    } else {
                        expresionC = parteAnterior + "-" + numero
                    }
                    binding.txtConsola.text = expresionC
                }
            }

            selec == "," -> {
                val operador = expresionC.indexOfLast { it in "+*/-" }
                val numero = expresionC.substring(operador + 1)

                if (numero.isNotEmpty() && !numero.contains(".")) {
                    expresionC += "."
                    binding.txtConsola.text = expresionC
                }
            }

            selec == "π" -> {
                if (funciones.isNotEmpty()) {
                    expresionC += ")"
                    funciones.removeLast()
                    binding.txtConsola.text = expresionC
                }
                expresionC += "pi"
                binding.txtConsola.text = expresionC
            }

            selec == "ⁿ√x" -> {
                println("Botón raíz pulsado")
                expresionC = "root($expresionC,"
                funciones.addLast("root")
                cerrarParenteis()
            }

            selec == "xⁿ" -> {
                expresionC += "^"
                potencia = true
                binding.txtConsola.text = expresionC
            }

            selec == "log" -> {
                expresionC = "log10($expresionC"
                funciones.addLast("log")
                cerrarParenteis()
            }

            selec == "ln" -> {
                expresionC = "ln($expresionC"
                funciones.addLast("ln")
                cerrarParenteis()
            }

            selec == "sin" -> {
                expresionC = "sin($expresionC"
                funciones.addLast("sin")
                cerrarParenteis()
            }

            selec == "cos" -> {
                expresionC = "cos($expresionC"
                funciones.addLast("cos")
                cerrarParenteis()
            }

            selec == "tan" -> {
                expresionC = "tan($expresionC"
                funciones.addLast("tan")
                cerrarParenteis()
            }

            selec == "x!" -> {
                expresionC += "!"
                binding.txtConsola.text = expresionC
            }

            selec == "10ⁿ" -> {
                println("Texto esperado: ${"10ⁿ".toCharArray().map { it.code }}")
                expresionC += "*10^"
                binding.txtConsola.text = expresionC
            }

            selec == "(" -> {
                expresionC += "("
                binding.txtConsola.text = expresionC
            }

            selec == ")" -> {
                expresionC += ")"
                binding.txtConsola.text = expresionC
            }

            selec == "mod" -> {
                expresionC = "mod($expresionC,"
                funciones.addLast("mod")
                binding.txtConsola.text = expresionC
            }

            selec == "EXP" -> {
                expresionC += "*10^"
                binding.txtConsola.text = expresionC
            }

            selec == "1/x" -> {
                expresionC = "1/($expresionC)"
                binding.txtConsola.text = expresionC
            }

            selec == "=" -> {
                while (funciones.isNotEmpty()) {
                    expresionC += ")"
                    funciones.removeLast()
                }

                val resultado = operaciones.calculoC(expresionC)
                println("Expresión: $expresionC")

                binding.txtConsola.text = resultado.toString()
                expresionC = resultado.toString()
                resultadoMostrado = true
            }

            else -> {
                println("NINGÚN CASO COINCIDE: [$selec]")
            }
        }
    }



    override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            License.iConfirmNonCommercialUse("David")
            binding = ActivityMainBinding.inflate(layoutInflater)
            this.setContentView(binding.root)

        }

        override fun onStart() {
            super.onStart()

            binding.btn0.setOnClickListener {
                seleccion("0")
            }
            binding.btn1.setOnClickListener {
                seleccion("1")
            }
            binding.btn2.setOnClickListener {
                seleccion("2")
            }
            binding.btn3.setOnClickListener {
                seleccion("3")
            }
            binding.btn4.setOnClickListener {
                seleccion("4")
            }
            binding.btn5.setOnClickListener {
                seleccion("5")
            }
            binding.btn6.setOnClickListener {
                seleccion("6")
            }
            binding.btn7.setOnClickListener {
                seleccion("7")
            }
            binding.btn8.setOnClickListener {
                seleccion("8")
            }
            binding.btn9.setOnClickListener {
                seleccion("9")
            }
            binding.btncoma.setOnClickListener {
                seleccion(",")
            }
            binding.btnposneg.setOnClickListener {
                seleccion("neg")
            }
            binding.btndel.setOnClickListener {
                seleccion("del")
            }
            binding.btnc.setOnClickListener {
                seleccion("C")
            }
            binding.btnciento.setOnClickListener {
                seleccion("%")
            }
            binding.btndiv.setOnClickListener {
                seleccion("/")
            }
            binding.btnmult.setOnClickListener {
                seleccion("*")
            }
            binding.btnresta.setOnClickListener {
                seleccion("-")
            }
            binding.btnsuma.setOnClickListener {

                seleccion("+")
            }
            binding.btnresult.setOnClickListener {
                seleccion("=")
            }
            binding.btnpi?.setOnClickListener {
                seleccion("π")
            }
            binding.btnraiz?.setOnClickListener {
                seleccion("ⁿ√x")
            }
            binding.btnpotencia?.setOnClickListener {
                seleccion("xⁿ")
            }
            binding.btnlog?.setOnClickListener {
                seleccion("log")
            }
            binding.btnln?.setOnClickListener {
                seleccion("ln")
            }
            binding.btnsin?.setOnClickListener {
                seleccion("sin")
            }
            binding.btncos?.setOnClickListener {
                seleccion("cos")
            }
            binding.btntan?.setOnClickListener {
                seleccion("tan")
            }
            binding.btnfact?.setOnClickListener {
                seleccion("x!")
            }
            binding.btnpotenciadiez?.setOnClickListener {
                seleccion("10ⁿ")
            }
            binding.btnparabrir?.setOnClickListener {
                seleccion("(")
            }
            binding.btnparcerrar?.setOnClickListener {
                seleccion(")")
            }
            binding.btnmod?.setOnClickListener {
                seleccion("mod")
            }
            binding.btnEXP?.setOnClickListener {
                seleccion("EXP")
            }
            binding.btnreverso?.setOnClickListener {
                seleccion("1/x")
            }


        }

    }
