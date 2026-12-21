package com.wings.pro

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.*

class MainActivity : Activity() {

    private val gold = Color.rgb(240, 190, 55)
    private val black = Color.rgb(12, 12, 15)
    private val panel = Color.rgb(35, 35, 40)

    private lateinit var content: LinearLayout

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun bg(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(16).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
    }

    private fun animateButton(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    v.animate()
                        .scaleX(0.94f)
                        .scaleY(0.94f)
                        .alpha(0.85f)
                        .setDuration(100)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .start()
                }

                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(1f)
                        .setDuration(160)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .start()
                }
            }
            false
        }
    }

    private fun button(
        value: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = value
            textSize = 14f
            setTextColor(Color.BLACK)
            background = bg(gold)
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            minHeight = dp(48)
            minimumHeight = dp(48)
            stateListAnimator = null
            setPadding(dp(12), dp(6), dp(12), dp(6))
            setOnClickListener { action() }
            animateButton(this)
        }
    }

    private fun addField(hintText: String): EditText {
        val field = EditText(this).apply {
            hint = hintText
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            background = bg(panel)
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }

        content.addView(
            field,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(12)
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
            LinearLayout.LayoutParams(-1, dp(55)).apply {
                bottomMargin = dp(12)
            }
        )

        return spinner
    }

    private fun setup(title: String) {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(8))
            setBackgroundColor(black)
        }

        val heading = text("🦅 WINGS PRO", 27f, gold)
        heading.typeface = Typeface.DEFAULT_BOLD
        root.addView(heading)

        root.addView(text(title, 18f, Color.WHITE))

        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(10), dp(5), dp(15))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        // Bottom navigation buttons

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val navParams = LinearLayout.LayoutParams(
            0,
            dp(42),
            1f
        ).apply {
            marginStart = dp(7)
            marginEnd = dp(7)
        }

        nav.addView(
            button("SENSITIVITY") { showSensitivity() },
            navParams
        )

        nav.addView(
            button("WINGS AI") { showAI() },
            LinearLayout.LayoutParams(
                0,
                dp(42),
                1f
            ).apply {
                marginStart = dp(7)
                marginEnd = dp(7)
            }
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

        content.addView(
            text("SELECT YOUR GAME", 17f, gold)
        )

        val game = addSpinner(
            listOf(
                "Blood Strike",
                "Free Fire",
                "PUBG Mobile",
                "Call of Duty"
            )
        )

        content.addView(
            text("MOBILE MODEL", 17f, gold)
        )

        val model = addField("Enter your phone model")

        content.addView(
            text("MOBILE RAM", 17f, gold)
        )

        val ram = addSpinner(
            listOf(
                "2 GB", "3 GB", "4 GB",
                "6 GB", "8 GB", "12 GB", "16 GB"
            )
        )

        content.addView(
            text(
                "Generate your gaming sensitivity starting values.",
                14f,
                Color.LTGRAY
            )
        )

        content.addView(
            button("GENERATE SENSITIVITY") {

                val phone = model.text.toString().trim()

                if (phone.isEmpty()) {
                    model.error = "Enter your mobile model"
                    return@button
                }

                val selectedGame = game.selectedItem.toString()
                val selectedRam = ram.selectedItem.toString()

                val base = when (selectedGame) {
                    "Blood Strike" -> 90
                    "Free Fire" -> 95
                    "PUBG Mobile" -> 85
                    else -> 88
                }

                val result = """
                    🦅 WINGS PRO RESULTS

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

                    These are suggested starting
                    values, not device-calibrated
                    settings.

                    Adjust according to your
                    gameplay and comfort.
                """.trimIndent()

                val resultView = text(result, 16f, gold).apply {
                    background = bg(panel)
                    gravity = Gravity.CENTER
                    setPadding(dp(16), dp(18), dp(16), dp(18))
                    alpha = 0f
                    translationY = dp(20).toFloat()
                }

                content.addView(
                    resultView,
                    LinearLayout.LayoutParams(-1, -2).apply {
                        topMargin = dp(15)
                    }
                )

                resultView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(350)
                    .start()
            }
        )
    }

    private fun showAI() {

        setup("WINGS AI ASSISTANT")

        content.addView(
            text("🦅 WINGS AI", 26f, gold)
        )

        content.addView(
            text("Your Gaming Assistant", 17f, Color.WHITE)
        )

        content.addView(
            text(
                "Ask questions about Free Fire, PUBG, " +
                "Blood Strike, Call of Duty and other games.",
                15f,
                Color.LTGRAY
            )
        )

        // Move question box lower

        val spacer = View(this)

        content.addView(
            spacer,
            LinearLayout.LayoutParams(1, dp(35))
        )

        val question = EditText(this).apply {
            hint = "Write your gaming question..."
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            background = bg(panel)
            minLines = 3
            gravity = Gravity.TOP
            setPadding(dp(15), dp(15), dp(15), dp(15))
        }

        content.addView(
            question,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(15)
            }
        )

        content.addView(
            button("ASK WINGS AI") {

                val message = question.text.toString().trim()

                if (message.isEmpty()) {
                    question.error = "Write your question"
                    return@button
                }

                val lower = message.lowercase()

                val answer = when {
                    "free fire" in lower &&
                    ("sensitivity" in lower || "settings" in lower) ->
                        "For Free Fire, start with General 95, Red Dot 90, 2X 85 and 4X 75. Adjust these values to your comfort."

                    "pubg" in lower &&
                    ("sensitivity" in lower || "settings" in lower) ->
                        "For PUBG Mobile, try balanced camera and ADS sensitivity settings. Test them in training mode and adjust gradually."

                    "blood strike" in lower ->
                        "For Blood Strike, try balanced sensitivity settings and test your aim in the practice area."

                    "call of duty" in lower || "cod" in lower ->
                        "For Call of Duty Mobile, test your camera and firing sensitivity separately in practice mode."

                    "lag" in lower || "fps" in lower ->
                        "Close unused apps, keep enough storage free, use suitable graphics settings and avoid overheating."

                    "aim" in lower || "headshot" in lower ->
                        "Practice tracking and aim control in training mode. Use comfortable sensitivity settings and make small adjustments."

                    "hello" in lower || "hi" in lower ->
                        "Hello! Welcome to WINGS AI. Ask me a gaming question."

                    else ->
                        "I can provide basic offline gaming help about sensitivity, aim, FPS and gaming settings. For other questions, an online AI connection is required."
                }

                val answerView = text(
                    "🦅 WINGS AI RESPONSE\n\n$answer",
                    16f,
                    gold
                ).apply {
                    background = bg(panel)
                    gravity = Gravity.CENTER
                    alpha = 0f
                    setPadding(dp(16), dp(18), dp(16), dp(18))
                }

                content.addView(
                    answerView,
                    LinearLayout.LayoutParams(-1, -2).apply {
                        topMargin = dp(15)
                    }
                )

                answerView.animate()
                    .alpha(1f)
                    .setDuration(400)
                    .start()
            }
        )

        content.addView(
            text(
                "AI SERVICE: OFFLINE GAMING HELP\n" +
                "Online AI API connection not configured.",
                13f,
                gold
            )
        )
    }
}
