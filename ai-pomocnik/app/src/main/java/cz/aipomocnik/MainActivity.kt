package cz.aipomocnik

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Jediná obrazovka: API klíč, prompt, test a odkaz do nastavení asistenta. */
class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (16 * resources.displayMetrics.density).toInt()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }

        fun label(text: String) = TextView(this).apply {
            this.text = text
            textSize = 15f
            setPadding(0, pad, 0, pad / 4)
        }

        status = TextView(this).apply { textSize = 15f }
        col.addView(status)

        col.addView(Button(this).apply {
            text = "Otevřít nastavení asistenta"
            setOnClickListener { openAssistantSettings() }
        })

        col.addView(label("API klíč (z console.anthropic.com)"))
        val keyField = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(Settings.apiKey(this@MainActivity))
            hint = "sk-ant-…"
        }
        col.addView(keyField)

        col.addView(label("Prompt, který se pošle se snímkem"))
        val promptField = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 4
            gravity = Gravity.TOP
            setText(Settings.prompt(this@MainActivity))
        }
        col.addView(promptField)

        col.addView(Button(this).apply {
            text = "Uložit"
            setOnClickListener {
                Settings.save(this@MainActivity, keyField.text.toString(), promptField.text.toString())
                Toast.makeText(this@MainActivity, "Uloženo", Toast.LENGTH_SHORT).show()
            }
        })

        col.addView(Button(this).apply {
            text = "Vyzkoušet (bez snímku)"
            setOnClickListener {
                Settings.save(this@MainActivity, keyField.text.toString(), promptField.text.toString())
                Solver.solveText(this@MainActivity, "Odpověz jednou krátkou větou česky: funguje spojení?")
            }
        })

        col.addView(Button(this).apply {
            text = "Obnovit výchozí prompt"
            setOnClickListener { promptField.setText(Settings.DEFAULT_PROMPT) }
        })

        setContentView(ScrollView(this).apply { addView(col) })

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        val isAssistant = Build.VERSION.SDK_INT >= 29 &&
            getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_ASSISTANT)
        status.text = if (isAssistant) {
            "✓ AI Pomocník je nastavený jako digitální asistent."
        } else {
            "✗ AI Pomocník ještě není digitální asistent. Klepni na tlačítko níže, " +
                "vyber „Digitální asistent“ → AI Pomocník a zapni „Použít snímek obrazovky“."
        }
    }

    private fun openAssistantSettings() {
        val intents = listOf(
            Intent(android.provider.Settings.ACTION_VOICE_INPUT_SETTINGS),
            Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(android.provider.Settings.ACTION_SETTINGS),
        )
        for (i in intents) {
            try {
                startActivity(i)
                return
            } catch (_: Exception) {
            }
        }
    }
}
