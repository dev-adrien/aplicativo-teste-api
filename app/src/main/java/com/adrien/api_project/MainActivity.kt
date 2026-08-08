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
}