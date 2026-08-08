package de.miraculixx.ghg_bot.modules.voice

import de.miraculixx.ghg_bot.JDA
import de.miraculixx.ghg_bot.config.ConfigManager
import de.miraculixx.ghg_bot.utils.entities.EventListener
import de.miraculixx.ghg_bot.utils.log.LOGGER
import dev.minn.jda.ktx.events.CoroutineEventListener
import dev.minn.jda.ktx.events.listener
import dev.minn.jda.ktx.interactions.components.danger
import dev.minn.jda.ktx.messages.Embed
import net.dv8tion.jda.api.components.actionrow.ActionRow
import net.dv8tion.jda.api.components.buttons.Button
import net.dv8tion.jda.api.entities.Message
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel
import net.dv8tion.jda.api.events.channel.ChannelCreateEvent

object VoiceReportPanel : EventListener {
    private const val BUTTON_PREFIX = "TICKET-REPORT-VOICE:"
    private const val EXCLUDED_CHANNEL_ID = 1343899345094840330L
    private val category = JDA.getCategoryById(ConfigManager.specialChannels.voiceCategory)!!

    override val listener: CoroutineEventListener = JDA.listener<ChannelCreateEvent> {
        val channel = it.channel as? VoiceChannel ?: return@listener
        if (channel.parentCategoryIdLong != category.idLong || channel.isAfkChannel()) return@listener
        channel.sendPanel()
    }

    private fun VoiceChannel.isAfkChannel() =
        idLong == EXCLUDED_CHANNEL_ID || guild.afkChannel?.idLong == idLong

    private fun VoiceChannel.sendPanel() {
        sendMessageEmbeds(Embed {
            title = "Nutzer im Voice-Chat melden"
            description = "Du kannst hier einen Nutzer aus diesem Voice-Channel melden. " +
                    "Wähle den Nutzer aus und beschreibe den Regelverstoß so genau wie möglich.\n\n" +
                    "Bitte halte anschließend einen Nachweis für das Moderationsteam bereit."
            color = 0xa31c1c
        }).setComponents(ActionRow.of(danger(BUTTON_PREFIX + id, "Nutzer melden"))).queue(
            { LOGGER.info("Voice report panel created in #$name ($id)") },
            { error -> LOGGER.warn("Could not create voice report panel in #$name ($id)", error) }
        )
    }

    private fun Message.isReportPanel(channel: VoiceChannel): Boolean {
        if (author.idLong != JDA.selfUser.idLong) return false
        return components.filterIsInstance<ActionRow>().flatMap { it.components }.filterIsInstance<Button>()
            .any { it.customId == BUTTON_PREFIX + channel.id }
    }

    init {
        category.voiceChannels
            .filterNot { it.isAfkChannel() }
            .forEach { channel ->
                channel.getHistoryFromBeginning(100).queue(
                    { history ->
                        if (history.retrievedHistory.none { it.isReportPanel(channel) }) {
                            channel.sendPanel()
                        }
                    },
                    { error -> LOGGER.warn("Could not check voice report panel in #${channel.name} (${channel.id})", error) }
                )
            }
    }
}
