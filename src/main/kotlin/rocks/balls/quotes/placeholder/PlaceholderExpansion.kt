package rocks.balls.quotes.placeholder

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.OfflinePlayer
import org.jetbrains.annotations.NotNull
import rocks.balls.quotes.Quote.Quote
import rocks.balls.quotes.QuotesPlugin

class PlaceholderExpansion(plugin: QuotesPlugin) : PlaceholderExpansion() {

    override fun getAuthor(): String = QuotesPlugin.Companion.instance.pluginMeta.authors.joinToString(", ")

    override fun getIdentifier(): String = "quotes"

    override fun getVersion(): String = QuotesPlugin.Companion.instance.pluginMeta.version

    override fun persist(): Boolean = true

    override fun onRequest(player: OfflinePlayer, @NotNull params: String): String? {
        val paramList = params.split("_")
        when (paramList[0]) {
            "component" ->{
                return LegacyComponentSerializer.legacySection().serialize(
                    Quote.Quotes.currentQuote.component
                )
            }
            "plaintext" ->{
                return Quote.Quotes.currentQuote.plainText
            }
            "raw" ->{
                return Quote.Quotes.currentQuote.raw
            }
            "author" ->{
                return Quote.Quotes.currentQuote.author
            }
        }
        return null
    }
}