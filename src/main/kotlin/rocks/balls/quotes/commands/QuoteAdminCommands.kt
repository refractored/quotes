package rocks.balls.quotes.commands

import revxrsal.commands.annotation.Command
import revxrsal.commands.bukkit.actor.BukkitCommandActor
import revxrsal.commands.bukkit.annotation.CommandPermission
import rocks.balls.quotes.Quote.Quote
import rocks.balls.quotes.QuotesPlugin

class QuoteAdminCommands {
    @Command("quotes reload")
    @CommandPermission("quotes.admin.reload")
    fun reloadCommand(actor: BukkitCommandActor) {
        QuotesPlugin.instance.reload()
        actor.reply(
            "Quotes plugin has been reloaded successfully!"
        )
    }

    @Command("quotes random")
    @CommandPermission("quotes.admin.reload")
    fun RandomCommand(actor: BukkitCommandActor) {
        Quote.Quotes.currentQuote = Quote.Quotes.getRandomQuote()
        actor.reply(
            "Quote is now set to:"
        )
        actor.reply(Quote.Quotes.currentQuote.component)
    }
}