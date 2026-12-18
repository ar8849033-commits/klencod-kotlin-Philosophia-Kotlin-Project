package com.philosophia.academy

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {

    private val ivory = Color.rgb(248, 246, 240)
    private val ink = Color.rgb(40, 40, 32)
    private val muted = Color.rgb(119, 116, 105)
    private val gold = Color.rgb(168, 137, 80)
    private val line = Color.rgb(233, 227, 215)

    private lateinit var content: LinearLayout
    private lateinit var search: EditText
    private var category = "all"
    private var favoritesOnly = false
    private var english = false
    private val favorites = mutableSetOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ivory
        window.navigationBarColor = ivory
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        buildHome()
    }

    private fun buildHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ivory)
        }

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(24))
            layoutDirection = if (english) View.LAYOUT_DIRECTION_LTR else View.LAYOUT_DIRECTION_RTL
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setBackgroundColor(Color.WHITE)
        }

        nav.addView(navButton(if (english) "Home" else "الرئيسية") {
            category = "all"; favoritesOnly = false; buildHome()
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        nav.addView(navButton(if (english) "Favorites" else "المفضلة") {
            favoritesOnly = true; buildHome()
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        nav.addView(navButton(if (english) "Language" else "اللغة") {
            english = !english
            buildHome()
        }, LinearLayout.LayoutParams(0, dp(48), 1f))

        root.addView(nav)
        setContentView(root)

        addText("PHILOSOPHIA", 13, gold, true, 0, 4)
        addText(if (english) "Welcome to philosophy" else "أهلاً بك في عالم الفلسفة", 27, ink, true, 12, 4)
        addText(
            if (english) "Explore the ideas of great thinkers throughout history."
            else "اكتشف أفكار أعظم العقول عبر التاريخ.",
            14, muted, false, 4, 18
        )

        search = EditText(this).apply {
            hint = if (english) "Search philosophers..." else "ابحث عن فيلسوف..."
            textSize = 14f
            singleLine = true
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(Color.WHITE, 14, line)
        }
        content.addView(search, LinearLayout.LayoutParams(-1, dp(52)).apply {
            bottomMargin = dp(24)
        })

        addText(if (english) "Explore categories" else "استكشف الأقسام", 20, ink, true, 4, 12)

        val categories = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        categories.addView(categoryButton(if (english) "Islamic philosophy" else "الفلسفة الإسلامية") {
            category = "islamic"; favoritesOnly = false; refreshList()
        }, LinearLayout.LayoutParams(0, dp(76), 1f))
        categories.addView(Space(this), LinearLayout.LayoutParams(dp(10), 1))
        categories.addView(categoryButton(if (english) "Western philosophy" else "الفلسفة الغربية") {
            category = "western"; favoritesOnly = false; refreshList()
        }, LinearLayout.LayoutParams(0, dp(76), 1f))
        content.addView(categories)

        addText(
            if (english) "Featured philosophers" else "فلاسفة يستحقون الاكتشاف",
            20, ink, true, 26, 12
        )

        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(list)

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                populate(list, s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        populate(list, "")
        addText("PHILOSOPHIA © 2026", 11, muted, false, 26, 0).gravity = Gravity.CENTER
    }

    private fun refreshList() {
        buildHome()
    }

    private fun populate(target: LinearLayout, query: String) {
        target.removeAllViews()
        val results = PhilosopherRepository.all.filter { p ->
            val matchesCategory = category == "all" || p.category == category
            val matchesFavorite = !favoritesOnly || favorites.contains(p.id)
            val searchable = listOf(p.nameAr, p.nameEn, p.summaryAr, p.summaryEn)
                .any { it.contains(query.trim(), ignoreCase = true) }
            matchesCategory && matchesFavorite && searchable
        }

        if (results.isEmpty()) {
            val empty = TextView(this).apply {
                text = if (english) "No results found." else "لا توجد نتائج."
                textSize = 15f
                setTextColor(muted)
                gravity = Gravity.CENTER
                setPadding(0, dp(28), 0, dp(28))
            }
            target.addView(empty)
        }

        results.forEach { philosopher ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(17), dp(15), dp(17), dp(15))
                background = rounded(Color.WHITE, 16, line)
                isClickable = true
                isFocusable = true
                setOnClickListener { showDetails(philosopher) }
            }

            val titleRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val name = TextView(this).apply {
                text = if (english) philosopher.nameEn else philosopher.nameAr
                textSize = 19f
                setTextColor(ink)
                typeface = Typeface.DEFAULT_BOLD
            }
            titleRow.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
            val star = TextView(this).apply {
                text = if (favorites.contains(philosopher.id)) "★" else "☆"
                textSize = 23f
                setTextColor(gold)
                setOnClickListener {
                    if (!favorites.add(philosopher.id)) favorites.remove(philosopher.id)
                    text = if (favorites.contains(philosopher.id)) "★" else "☆"
                    if (favoritesOnly) buildHome()
                }
            }
            titleRow.addView(star)
            card.addView(titleRow)

            val dates = TextView(this).apply {
                text = philosopher.dates
                textSize = 12f
                setTextColor(gold)
                setPadding(0, dp(6), 0, dp(6))
            }
            card.addView(dates)

            val summary = TextView(this).apply {
                text = if (english) philosopher.summaryEn else philosopher.summaryAr
                textSize = 14f
                setTextColor(muted)
            }
            card.addView(summary)

            target.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(11)
            })
        }
    }

    private fun showDetails(p: Philosopher) {
        val dialogContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(12), dp(22), dp(12))
            layoutDirection = if (english) View.LAYOUT_DIRECTION_LTR else View.LAYOUT_DIRECTION_RTL
        }

        fun section(title: String, body: String) {
            val heading = TextView(this).apply {
                text = title
                textSize = 17f
                setTextColor(gold)
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, dp(13), 0, dp(5))
            }
            val text = TextView(this).apply {
                this.text = body
                textSize = 14f
                setTextColor(ink)
            }
            dialogContent.addView(heading)
            dialogContent.addView(text)
        }

        section(if (english) p.nameEn else p.nameAr, p.dates)
        section(if (english) "Biography" else "نبذة", if (english) p.summaryEn else p.summaryAr)
        section(if (english) "Main ideas" else "أهم الأفكار", if (english) p.ideasEn else p.ideasAr)
        section(if (english) "Selected works" else "أبرز المؤلفات", if (english) p.worksEn else p.worksAr)

        val scroll = ScrollView(this)
        scroll.addView(dialogContent)

        android.app.AlertDialog.Builder(this)
            .setView(scroll)
            .setPositiveButton(if (english) "Close" else "إغلاق", null)
            .show()
    }

    private fun addText(
        value: String, size: Int, color: Int, bold: Boolean,
        top: Int, bottom: Int
    ): TextView {
        val view = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(top), 0, dp(bottom))
        }
        content.addView(view)
        return view
    }

    private fun categoryButton(label: String, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(ink)
            background = rounded(Color.WHITE, 14, line)
            setOnClickListener { action() }
        }
    }

    private fun navButton(label: String, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(gold)
            setOnClickListener { action() }
        }
    }

    private fun rounded(color: Int, radius: Int, stroke: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

data class Philosopher(
    val id: Int,
    val category: String,
    val nameAr: String,
    val nameEn: String,
    val dates: String,
    val summaryAr: String,
    val summaryEn: String,
    val ideasAr: String,
    val ideasEn: String,
    val worksAr: String,
    val worksEn: String
)

object PhilosopherRepository {

    val all = listOf(
        Philosopher(
            1, "islamic",
            "الفارابي", "Al-Farabi", "872–950",
            "فيلسوف مسلم اهتم بالمنطق والسياسة والأخلاق.",
            "Muslim philosopher interested in logic, politics and ethics.",
            "المدينة الفاضلة والعقل والسعادة.",
            "Virtuous city, intellect and happiness.",
            "آراء أهل المدينة الفاضلة.",
            "The Virtuous City."
        ),
        Philosopher(
            2, "islamic",
            "ابن سينا", "Avicenna", "980–1037",
            "فيلسوف وطبيب مسلم ومن أبرز أعلام الفلسفة.",
            "Muslim philosopher and physician.",
            "الوجود والماهية والنفس والعقل.",
            "Existence, essence, soul and intellect.",
            "كتاب الشفاء والقانون في الطب.",
            "The Book of Healing and The Canon of Medicine."
        ),
        Philosopher(
            3, "islamic",
            "الغزالي", "Al-Ghazali", "1058–1111",
            "عالم ومفكر مسلم ناقش العقل والإيمان.",
            "Muslim scholar who explored reason and faith.",
            "المعرفة والشك والأخلاق والتصوف.",
            "Knowledge, doubt, ethics and mysticism.",
            "إحياء علوم الدين وتهافت الفلاسفة.",
            "Revival of Religious Sciences."
        ),
        Philosopher(
            4, "islamic",
            "ابن رشد", "Averroes", "1126–1198",
            "فيلسوف أندلسي دافع عن التفكير العقلي.",
            "Andalusian philosopher who defended rational inquiry.",
            "العقل والتأويل والفلسفة والدين.",
            "Reason, interpretation, philosophy and religion.",
            "تهافت التهافت وفصل المقال.",
            "The Incoherence of the Incoherence."
        ),
        Philosopher(
            5, "islamic",
            "ابن خلدون", "Ibn Khaldun", "1332–1406",
            "مؤرخ ومفكر ومؤسس علم الاجتماع.",
            "Historian and thinker, pioneer of sociology.",
            "العمران والعصبية والدولة.",
            "Civilization, social cohesion and state.",
            "المقدمة.",
            "The Muqaddimah."
        ),
        Philosopher(
            6, "western",
            "سقراط", "Socrates", "470–399 BCE",
            "فيلسوف يوناني اشتهر بالحوار وطرح الأسئلة.",
            "Greek philosopher known for dialogue and questioning.",
            "الأخلاق والمعرفة والحقيقة.",
            "Ethics, knowledge and truth.",
            "لم يترك مؤلفات مكتوبة.",
            "No surviving written works."
        ),
        Philosopher(
            7, "western",
            "أفلاطون", "Plato", "427–347 BCE",
            "فيلسوف يوناني وتلميذ سقراط.",
            "Greek philosopher and student of Socrates.",
            "المثل والعدالة والنفس.",
            "Forms, justice and soul.",
            "الجمهورية والمأدبة.",
            "The Republic and Symposium."
        ),
        Philosopher(
            8, "western",
            "أرسطو", "Aristotle", "384–322 BCE",
            "فيلسوف يوناني أسهم في المنطق والأخلاق.",
            "Greek philosopher who shaped logic and ethics.",
            "المنطق والسببية والفضيلة.",
            "Logic, causality and virtue.",
            "الأخلاق النيقوماخية والسياسة.",
            "Nicomachean Ethics and Politics."
        ),
        Philosopher(
            9, "western",
            "ديكارت", "René Descartes", "1596–1650",
            "فيلسوف فرنسي من رواد الفلسفة الحديثة.",
            "French pioneer of modern philosophy.",
            "الشك المنهجي والعقل واليقين.",
            "Methodical doubt, reason and certainty.",
            "تأملات في الفلسفة الأولى.",
            "Meditations on First Philosophy."
        ),
        Philosopher(
            10, "western",
            "نيتشه", "Friedrich Nietzsche", "1844–1900",
            "فيلسوف ألماني اشتهر بنقد الأخلاق التقليدية.",
            "German philosopher known for criticizing traditional morality.",
            "إرادة القوة وإعادة تقييم القيم.",
            "Will to power and revaluation of values.",
            "هكذا تكلم زرادشت وما وراء الخير والشر.",
            "Thus Spoke Zarathustra."
        ),
        Philosopher(
            11, "western",
            "إيمانويل كانط", "Immanuel Kant", "1724–1804",
            "فيلسوف ألماني من أهم فلاسفة عصر التنوير.",
            "German philosopher of the Enlightenment.",
            "العقل والأخلاق والمعرفة.",
            "Reason, morality and knowledge.",
            "نقد العقل المحض.",
            "Critique of Pure Reason."
        ),
        Philosopher(
            12, "western",
            "جان جاك روسو", "Jean-Jacques Rousseau", "1712–1778",
            "فيلسوف ومفكر سياسي فرنسي.",
            "French philosopher and political thinker.",
            "العقد الاجتماعي والحرية والإرادة العامة.",
            "Social contract, freedom and general will.",
            "العقد الاجتماعي.",
            "The Social Contract."
        )
    )
}
