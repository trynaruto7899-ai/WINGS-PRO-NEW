
package com.wings.pro

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val gold = Color.rgb(240, 190, 55)
    private val black = Color.rgb(12, 12, 15)
    private val panel = Color.rgb(35, 35, 40)
    private lateinit var content: LinearLayout

    private fun bg(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = 20f
        }
    }

    private fun text(value: String, size: Float, color: Int): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(12, 14, 12, 14)
        }
    }

    private fun button(value: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = value
            textSize = 14f
            setTextColor(Color.BLACK)
            background = bg(gold)
            isAllCaps = false
            setOnClickListener { action() }
        }
    }

    private fun addField(hintText: String): EditText {
        val field = EditText(this).apply {
            hint = hintText
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            background = bg(panel)
            setPadding(16, 10, 16, 10)
        }
        content.addView(
            field,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = 12
            }
        )
        return field
    }

    private fun addSpinner(items: List<String>): Spinner {
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            items
        )
        content.addView(
            spinner,
            LinearLayout.LayoutParams(-1, 55).apply {
                bottomMargin = 12
            }
        )
        return spinner
    }

    private fun setup(title: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 12)
            setBackgroundColor(black)
        }

        val heading = text("🦅 WINGS PRO", 27f, gold)
        heading.typeface = Typeface.DEFAULT_BOLD
        root.addView(heading)
        root.addView(text(title, 18f, Color.WHITE))

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 10, 5, 15)
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        nav.addView(
            button("SENSITIVITY") { showSensitivity() },
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        nav.addView(
            button("WINGS AI") { showAI() },
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        root.addView(nav)
        setContentView(root)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = black
        window.navigationBarColor = black
        showSensitivity()
    }

    private fun showSensitivity() {
        setup("SENSITIVITY GENERATOR")

        content.addView(text("SELECT YOUR GAME", 17f, gold))

        val game = addSpinner(
            listOf(
                "Blood Strike",
                "Free Fire",
                "PUBG Mobile",
                "Call of Duty"
            )
        )

        content.addView(text("MOBILE MODEL", 17f, gold))
        val model = addField("Enter your phone model")

        content.addView(text("MOBILE RAM", 17f, gold))
        val ram = addSpinner(
            listOf("2 GB", "3 GB", "4 GB", "6 GB",
                "8 GB", "12 GB", "16 GB")
        )

        content.addView(text(
            "Generate your gaming sensitivity starting values.",
            14f, Color.LTGRAY
        ))

        content.addView(button("GENERATE SENSITIVITY") {
            if (model.text.toString().trim().isEmpty()) {
                model.error = "Enter your mobile model"
                return@button
            }

            val selectedGame = game.selectedItem.toString()
            val phone = model.text.toString().trim()
            val selectedRam = ram.selectedItem.toString()

            val base = when (selectedGame) {
                "Blood Strike" -> 90
                "Free Fire" -> 95
                "PUBG Mobile" -> 85
                else -> 88
            }

            val result = """
                GAME: $selectedGame

                PHONE: $phone
                RAM: $selectedRam

                RECOMMENDED STARTING VALUES

                General: $base
                Red Dot: ${base - 5}
                2X Scope: ${base - 10}
                4X Scope: ${base - 20}
                Sniper: 50
                Free Look: 75

                These are starting suggestions,
                not device-calibrated values.
                Adjust them according to your
                gameplay and comfort.
            """.trimIndent()

            content.addView(text(result, 16f, gold))
        })
    }

    private fun showAI() {
        setup("WINGS AI ASSISTANT")

        content.addView(text("🦅 WINGS AI", 26f, gold))
        content.addView(text(
            "Your Gaming Assistant",
            17f, Color.WHITE
        ))

        content.addView(text(
            "Ask questions about Free Fire, PUBG, " +
            "Blood Strike, Call of Duty and other games.",
            15f, Color.LTGRAY
        ))

        val question = EditText(this).apply {
            hint = "Write your gaming question..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            background = bg(panel)
            minLines = 3
            gravity = Gravity.TOP
            setPadding(15, 15, 15, 15)
        }

        content.addView(
            question,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = 15
            }
        )

        content.addView(button("ASK WINGS AI") {
            val message = question.text.toString().trim()

            if (message.isEmpty()) {
                question.error = "Write your question"
            } else {
                Toast.makeText(
                    this,
                    "AI connection will be added in the next step.",
                    Toast.LENGTH_LONG
                ).show()
            }
        })

        content.addView(text(
            "AI SERVICE: SETUP PENDING",
            14f, gold
        ))
    }
}
