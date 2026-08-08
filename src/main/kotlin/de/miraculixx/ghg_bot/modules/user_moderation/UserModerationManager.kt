package de.miraculixx.ghg_bot.modules.user_moderation

import club.minnced.discord.webhook.WebhookClientBuilder
import de.miraculixx.ghg_bot.JDA
import de.miraculixx.ghg_bot.config.ConfigManager
import dev.minn.jda.ktx.generics.getChannel
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel
import java.util.*

object UserModerationManager {
    val reportChannel = JDA.getChannel<MessageChannel>(ConfigManager.specialChannels.reportChannel)!!

    val cases = mutableMapOf<UUID, MessageReport>()

    val contextWebhook by lazy {
        WebhookClientBuilder(ConfigManager.moderation.messageWebhook).build()
    }

    private const val sapphirePrefix = "!"

    /** Build a ready-to-use Sapphire ban command for the given user. */
    fun sapphireBanCommand(userId: String, reason: String) =
        "${sapphirePrefix}ban $userId ${reason.replace("\n", " ").ifBlank { "Regelverstoß" }}"
}
