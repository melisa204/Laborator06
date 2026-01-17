package ro.pub.cs.systems.eim.myapplicationlab06

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetSocketAddress
import java.net.Socket

class MainActivity : AppCompatActivity() {
    private lateinit var buton : Button
    private lateinit var text : TextView

    // pentru server, declar portul pe care asculta
    // si adresa serverului, care pentru emulator mereu este 10.0.2.2
    private val serverHost = "10.0.2.2"
    private val serverPort = 5002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        buton = findViewById<Button>(R.id.button)
        text = findViewById<TextView>(R.id.textView)

        buton.setOnClickListener {
            text.text = "Conectare..."

            Thread { // thread nou, separat de UIThread
                val result = fetchFromServer(serverHost, serverPort) // functia care se ocupa de networking; result = ce se primeste de la server

                runOnUiThread { // revenim pe threadul principal ca sa afisam rezultatul
                    text.text = result
                }
            }.start() // aici porneste efectiv trheadul, fara start e creat, dar nu ruleaza
        }
    }

    private fun fetchFromServer(host: String, port: Int): String {
        var socket: Socket? = null // o declaram de aici ca sa putem sa o inchidem in finally indiferent daca a fost eroare sau nu
        return try {
            socket = Socket() // creare socket tcp gol, nu e conectat inca
            socket.connect(InetSocketAddress(host, port), 3000) // timeout 3s -> conectare efectiva

            val reader = BufferedReader(InputStreamReader(socket.getInputStream())) // preia fluxul de caractere si il transforma in caractere
            // Serverul nostru trimite o linie cu \n
            reader.readLine() ?: "Server a trimis gol" // citeste o linie pana la \n
        } catch (e: Exception) {
            "Eroare: ${e.message}"
        } finally {
            try { socket?.close() } catch (_: Exception) {}
        }
    }
}