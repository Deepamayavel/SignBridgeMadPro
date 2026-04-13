package com.signbridge.ui.learning

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.signbridge.databinding.ActivityLessonDetailBinding

class LessonDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonDetailBinding

    companion object {
        const val EXTRA_CATEGORY_ID = "category_id"
        const val EXTRA_CATEGORY_TITLE = "category_title"

        // Signs data per category
        val signsData: Map<String, List<String>> = mapOf(
            "alphabets" to ('A'..'Z').map { it.toString() },
            "greetings" to listOf(
                "HELLO", "GOODBYE", "THANK YOU", "PLEASE",
                "SORRY", "EXCUSE ME", "YES", "NO",
                "GOOD MORNING", "GOOD NIGHT", "HOW ARE YOU", "NICE TO MEET YOU",
                "SEE YOU LATER", "WELCOME"
            ),
            "numbers" to (0..9).map { it.toString() },
            "emergency" to listOf(
                "HELP", "DANGER", "STOP", "CALL",
                "FIRE", "POLICE", "DOCTOR", "EMERGENCY"
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLessonDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val categoryId = intent.getStringExtra(EXTRA_CATEGORY_ID) ?: "alphabets"
        val categoryTitle = intent.getStringExtra(EXTRA_CATEGORY_TITLE) ?: "Lesson"

        binding.tvTitle.text = categoryTitle
        binding.btnBack.setOnClickListener { finish() }

        val signs = signsData[categoryId] ?: emptyList()
        binding.tvSubtitle.text = "${signs.size} signs in this category"
        populateSigns(signs)
    }

    private fun populateSigns(signs: List<String>) {
        val dp = resources.displayMetrics.density
        val columns = 3
        var row: LinearLayout? = null

        signs.forEachIndexed { index, sign ->
            if (index % columns == 0) {
                row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (10 * dp).toInt() }
                }
                binding.signsGrid.addView(row)
            }

            val card = buildSignCard(sign, dp)
            row?.addView(card)

            // Fill empty slots in last row
            if (index == signs.lastIndex) {
                val remaining = columns - (signs.size % columns)
                if (remaining < columns) {
                    repeat(remaining) {
                        val spacer = LinearLayout(this).apply {
                            layoutParams = LinearLayout.LayoutParams(0, 1).apply {
                                weight = 1f
                                marginEnd = (8 * dp).toInt()
                            }
                        }
                        row?.addView(spacer)
                    }
                }
            }
        }
    }

    private fun buildSignCard(sign: String, dp: Float): CardView {
        return CardView(this).apply {
            radius = (12 * dp)
            cardElevation = (2 * dp)
            setCardBackgroundColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, (120 * dp).toInt()).apply {
                weight = 1f
                marginEnd = (8 * dp).toInt()
            }

            val inner = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(
                    (8 * dp).toInt(), (12 * dp).toInt(),
                    (8 * dp).toInt(), (12 * dp).toInt()
                )
            }

            // Sign image
            val img = ImageView(context).apply {
                val size = (64 * dp).toInt()
                layoutParams = LinearLayout.LayoutParams(size, size)
                scaleType = ImageView.ScaleType.FIT_CENTER

                // Try to load drawable for this sign
                val resName = "sign_${sign.lowercase().replace(" ", "_")}"
                val resId = resources.getIdentifier(resName, "drawable", packageName)
                if (resId != 0) {
                    setImageResource(resId)
                } else {
                    // Placeholder with first letter
                    setBackgroundColor(0xFFEEF3FF.toInt())
                }
            }

            // Label below image
            val label = TextView(context).apply {
                text = sign
                textSize = 11f
                setTextColor(0xFF1A1A2E.toInt())
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (6 * dp).toInt() }
            }

            inner.addView(img)
            inner.addView(label)
            addView(inner)

            setOnClickListener {
                // TODO: Show sign detail/GIF popup
                android.widget.Toast.makeText(
                    context, "Sign: $sign", android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}