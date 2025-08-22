package rocks.balls.quotes.Quote

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import rocks.balls.quotes.QuotesPlugin
import kotlin.collections.get

class Quote(
    val raw: String,
    val author: String?,
) {
    private val config
        get() = QuotesPlugin.instance.config

    private fun wrapText(
        text: String,
        maxLength: Int,
    ): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in words) {
            if (currentLine.length + word.length + 1 > maxLength) {
                lines.add(currentLine.toString())
                currentLine = StringBuilder()
            }
            if (currentLine.isNotEmpty()) {
                currentLine.append(" ")
            }
            currentLine.append(word)
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }
        return lines
    }

    private val formatted: String

    init {
        val formattedQuote =
            config
                .getString("quote-format")!!
                .replace("%quote%", raw)

        formatted = wrapText(formattedQuote, config.getInt("wrap-length")).joinToString("<newline>")
    }

    /**
     * The component representation of the quote.
     * Contains author if available.
     */
    val component: Component =
        formatted
            .replace(
                "%author%",
                if (author != null) {
                    (
                        QuotesPlugin.instance.config
                            .getString("author-format")!!
                            .replace("%author%", author)
                    )
                } else {
                    ""
                },
            ).let { MiniMessage.miniMessage().deserialize(it) }

    val plainText: String by lazy { PlainTextComponentSerializer.plainText().serialize(component) }

    companion object Quotes {
        private val quotes = mutableListOf<Quote>()

        var currentQuote: Quote

        init {
            refreshQuotes()
            currentQuote = getRandomQuote()
        }

        fun addQuote(quote: Quote) {
            quotes.add(quote)
        }

        fun getRandomQuote(): Quote = quotes.random()

        fun getAllQuotes(): List<Quote> = quotes.toList()

        fun refreshQuotes() {
            quotes.clear()
            val quotesMap =
                QuotesPlugin.Companion.instance.config
                    .getMapList("quotes")
            for (quote in quotesMap) {
                if (quote !is Map<*, *>) continue
                addQuote(
                    Quote(
                        quote["text"] as String,
                        quote["author"].let { if (it is String && it.isNotBlank()) it else null },
                    ),
                )
            }
            currentQuote = getRandomQuote()
        }
    }
}
