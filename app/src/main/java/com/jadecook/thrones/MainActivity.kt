package com.jadecook.thrones

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import okhttp3.Headers
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var imageCharacter: ImageView
    private lateinit var textName: TextView
    private lateinit var textHouse: TextView
    private lateinit var buttonNext: Button

    private val client = AsyncHttpClient()
    private val maxId = 60  // ThronesAPI has ~50 chars; small buffer is fine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imageCharacter = findViewById(R.id.imageCharacter)
        textName = findViewById(R.id.textName)
        textHouse = findViewById(R.id.textHouse)
        buttonNext = findViewById(R.id.buttonNext)

        buttonNext.setOnClickListener { loadRandomCharacter() }


        loadRandomCharacter()
    }

    private fun loadRandomCharacter(retryCount: Int = 0) {
        val id = Random.nextInt(1, maxId)
        val url = "https://thronesapi.com/api/v2/Characters/$id"

        setLoading(true)

        client.get(url, object : JsonHttpResponseHandler() {
            override fun onSuccess(statusCode: Int, headers: Headers, json: JSON) {
                try {
                    val obj = json.jsonObject
                    val name = obj.optString("fullName", obj.optString("firstName"))
                    val house = obj.optString("family", "Unknown")
                    val img = obj.optString("imageUrl", "")

                    textName.text = name.ifBlank { "Unknown" }
                    textHouse.text = house.ifBlank { "Unknown" }

                    if (img.isNotBlank()) {
                        Glide.with(this@MainActivity).load(img).into(imageCharacter)
                    } else {
                        imageCharacter.setImageDrawable(null)
                    }
                } catch (e: Exception) {
                    showError("Parse error")
                } finally {
                    setLoading(false)
                }
            }

            override fun onFailure(
                statusCode: Int,
                headers: Headers?,
                response: String?,
                throwable: Throwable?
            ) {
                // Some IDs 404 → auto-retry a couple times
                if (statusCode == 404 && retryCount < 3) {
                    loadRandomCharacter(retryCount + 1)
                    return
                }
                showError("Network error: $statusCode")
                setLoading(false)
            }
        })
    }

    private fun setLoading(loading: Boolean) {
        buttonNext.isEnabled = !loading
        if (loading) {
            textName.text = "Loading..."
            textHouse.text = ""
            imageCharacter.setImageDrawable(null)
        }
    }

    private fun showError(msg: String) {
        textName.text = "Oops!"
        textHouse.text = msg
        imageCharacter.setImageDrawable(null)
    }
}