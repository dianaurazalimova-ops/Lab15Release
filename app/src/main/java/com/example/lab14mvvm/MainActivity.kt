package com.example.lab14mvvm

import android.content.Intent
import android.os.Bundle
import android.widget.*
import android.security.NetworkSecurityPolicy
import android.util.Log
import android.app.AlertDialog
import androidx.fragment.app.FragmentActivity
import com.example.lab14mvvm.todo.TodoMvcActivity
import com.example.lab14mvvm.todo.TodoMvvmActivity
import com.example.lab14mvvm.ui.MeasurementFragment
import java.net.URL
import java.net.HttpURLConnection

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 10)
        }

        layout.addView(TextView(this).apply {
            text = "ЛР15 — Сборка релиза и безопасность"
            textSize = 23f
        })

        layout.addView(Button(this).apply {
            text = "Журнал измерений (MVVM)"
            setOnClickListener {
                openMeasurements()
            }
        })

        layout.addView(Button(this).apply {
            text = "Список задач — MVC"
            setOnClickListener {
                startActivity(
                    Intent(
                        this@MainActivity,
                        TodoMvcActivity::class.java
                    )
                )
            }
        })

        layout.addView(Button(this).apply {
            text = "Список задач — MVVM"
            setOnClickListener {
                startActivity(
                    Intent(
                        this@MainActivity,
                        TodoMvvmActivity::class.java
                    )
                )
            }
        })

        layout.addView(Button(this).apply {
            text = "Проверка безопасности HTTP"
            setOnClickListener {
                testHttpSecurity()
            }
        })

        layout.addView(TextView(this).apply {
            text = "ЛР15. Вариант №5 — безопасность"
            textSize = 14f
        })

        val frame = FrameLayout(this).apply {
            id = 0x0F140001
        }

        layout.addView(
            frame,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(layout)

        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(frame.id, MeasurementFragment())
                .commit()
        }
    }

    private fun openMeasurements() {
        Toast.makeText(
            this,
            "Журнал измерений открыт ниже",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun testHttpSecurity() {

        val host = "example.com"

        val permitted = NetworkSecurityPolicy
            .getInstance()
            .isCleartextTrafficPermitted(host)

        Thread {

            var connection: HttpURLConnection? = null

            val result = try {

                connection = URL("http://example.com")
                    .openConnection() as HttpURLConnection

                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.instanceFollowRedirects = false

                val response = connection.responseCode

                "HTTP-запрос выполнен.\n" +
                        "Код ответа: $response"

            } catch (e: Exception) {

                "HTTP-запрос завершился ошибкой:\n" +
                        "${e.javaClass.simpleName}\n" +
                        "${e.message}"

            } finally {
                connection?.disconnect()
            }

            val report =
                "ЛР15 — Вариант №5\n\n" +
                        "Адрес: http://example.com\n" +
                        "Cleartext permitted: $permitted\n\n" +
                        result

            Log.i("Lab15Security", report)

            runOnUiThread {
                AlertDialog.Builder(this)
                    .setTitle("Проверка сетевой безопасности")
                    .setMessage(report)
                    .setPositiveButton("OK", null)
                    .show()
            }

        }.start()
    }
}
