package com.adrien.api_project

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.MediaController
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.ComponentActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)

        configurarVideo()
        configurarApiLivro()
        configurarViaCep()
    }

    private fun configurarVideo() {
        val videoView = findViewById<VideoView>(R.id.videoView)

        val videoUrl = "https://www.w3schools.com/html/mov_bbb.mp4"

        val uri = Uri.parse(videoUrl)
        videoView.setVideoURI(uri)

        val mediaController = MediaController(this)
        mediaController.setAnchorView(videoView)
        videoView.setMediaController(mediaController)
    }


    private fun configurarApiLivro() {
        val edtLivro = findViewById<EditText>(R.id.edtNomeLivro)
        val btnPesquisar = findViewById<Button>(R.id.btnPesquisarLivro)
        val txtResultado = findViewById<TextView>(R.id.txtResultadoLivro)

        btnPesquisar.setOnClickListener {
            val nomeLivro = edtLivro.text.toString().trim()

            if (nomeLivro.isEmpty()) {
                Toast.makeText(this, "Digite o nome de um livro", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            txtResultado.text = "Buscando livro..."

            Thread {
                try {
                    val query = java.net.URLEncoder.encode(nomeLivro, "UTF-8")

                    val url = URL("https://openlibrary.org/search.json?q=$query")

                    val conexao = url.openConnection() as HttpURLConnection
                    conexao.requestMethod = "GET"
                    conexao.setRequestProperty("User-Agent", "Mozilla/5.0")

                    if (conexao.responseCode == 200) {
                        val respostaJson = conexao.inputStream.bufferedReader().readText()
                        val jsonObjeto = JSONObject(respostaJson)

                        runOnUiThread {
                            if (jsonObjeto.getInt("numFound") > 0) {
                                val docs = jsonObjeto.getJSONArray("docs")
                                val livro = docs.getJSONObject(0)
                                val titulo = livro.optString("title", "Título desconhecido")
                                val anoPublicacao = livro.optInt("first_publish_year", 0)
                                var autor = "Autor desconhecido"


                                if (livro.has("author_name")) {
                                    autor = livro.getJSONArray("author_name").getString(0)
                                }

                                txtResultado.text = """
                                    Título: $titulo
                                    Autor: $autor
                                    Primeira publicação: ${if (anoPublicacao > 0) anoPublicacao else "N/A"}
                                """.trimIndent()

                            } else {

                                txtResultado.text = "Nenhum livro encontrado com esse nome."

                            }
                        }

                    } else {
                        runOnUiThread {

                            txtResultado.text = "Erro do servidor. Código HTTP: ${conexao.responseCode}"
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        txtResultado.text = "Erro fatal: ${e.message}"

                    }
                }
            }.start()
        }
    }

    private fun configurarViaCep() {
        val edtCep = findViewById<EditText>(R.id.edtCep)
        val btnPesquisar = findViewById<Button>(R.id.btnPesquisarCep)
        val txtResultado = findViewById<TextView>(R.id.txtResultadoCep)

        btnPesquisar.setOnClickListener {
            val cepDigitado = edtCep.text.toString()


            if (cepDigitado.isEmpty()) {
                Toast.makeText(this, "Por favor, digite um CEP.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (cepDigitado.length != 8) {
                Toast.makeText(this, "O CEP deve ter 8 dígitos.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            txtResultado.text = "Buscando endereço..."

            Thread {
                try {
                    val urlCep = "https://viacep.com.br/ws/$cepDigitado/json/"
                    val respostaJson = URL(urlCep).readText()
                    val jsonObjeto = JSONObject(respostaJson)

                    runOnUiThread {


                        if (jsonObjeto.has("erro")) {
                            txtResultado.text = "CEP inexistente. Verifique o número digitado."
                        } else {


                            val cep = jsonObjeto.getString("cep")
                            val logradouro = jsonObjeto.getString("logradouro")
                            val bairro = jsonObjeto.getString("bairro")
                            val localidade = jsonObjeto.getString("localidade") // Cidade
                            val uf = jsonObjeto.getString("uf") // Estado

                            txtResultado.text = """
                                CEP: $cep
                                Logradouro: $logradouro
                                Bairro: $bairro
                                Cidade: $localidade
                                Estado: $uf
                            """.trimIndent()

                        }
                    }
                } catch (e: Exception) {

                    runOnUiThread {
                        txtResultado.text = "Erro: Falha na conexão ou serviço indisponível."
                    }
                }

            }.start()

        }
    }
}