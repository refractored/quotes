package rocks.balls.quotes

import com.github.shynixn.mccoroutine.bukkit.SuspendingJavaPlugin
import com.github.shynixn.mccoroutine.bukkit.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import revxrsal.commands.Lamp
import revxrsal.commands.bukkit.BukkitLamp
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import rocks.balls.quotes.Quote.Quote
import rocks.balls.quotes.commands.QuoteAdminCommands
import rocks.balls.quotes.placeholder.PlaceholderExpansion

class QuotesPlugin : SuspendingJavaPlugin() {
    private lateinit var lamp: Lamp<BukkitCommandActor>

    private lateinit var updateQuotesTimer: Job

    override suspend fun onEnableAsync() {
        instance = this

        saveDefaultConfig()
        // Init quotes
        Quote.Quotes

        lamp = BukkitLamp.builder(this).build()

        lamp.register(QuoteAdminCommands())

        PlaceholderExpansion(this).register()

        updateQuotesTimer = launch { refresh() }

        logger.info("Quotes has been enabled!")
    }

    override suspend fun onDisableAsync() {
        if (this::lamp.isInitialized) {
            lamp.unregisterAllCommands()
        }
        logger.info("Quotes has been disabled!")
    }

    fun reload() {
        reloadConfig()
        updateQuotesTimer.cancel()
        Quote.Quotes.refreshQuotes()
        updateQuotesTimer = launch { refresh() }
    }

    companion object {
        lateinit var instance: QuotesPlugin
    }

    suspend fun refresh() {
        withContext(Dispatchers.IO) {
            while (coroutineContext.isActive) {
                delay(1000L * config.getInt("refresh-interval"))
                Quote.Quotes.currentQuote = Quote.Quotes.getRandomQuote()
            }
        }
    }
}
