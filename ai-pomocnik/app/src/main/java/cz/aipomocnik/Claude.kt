package cz.aipomocnik

import android.util.Base64
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.errors.AnthropicIoException
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.errors.BadRequestException
import com.anthropic.errors.OverloadedException
import com.anthropic.errors.PermissionDeniedException
import com.anthropic.errors.RateLimitException
import com.anthropic.errors.UnauthorizedException
import com.anthropic.models.beta.AnthropicBeta
import com.anthropic.models.beta.messages.BetaBase64ImageSource
import com.anthropic.models.beta.messages.BetaContentBlockParam
import com.anthropic.models.beta.messages.BetaImageBlockParam
import com.anthropic.models.beta.messages.BetaOutputConfig
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.BetaThinkingConfigAdaptive
import com.anthropic.models.beta.messages.MessageCreateParams

/** Výsledek jednoho dotazu: text pro oznámení, zda jde o chybu, a spotřeba (pokud API odpovědělo). */
data class Reply(val text: String, val isError: Boolean, val usage: UsageEntry?)

object Claude {
    const val MODEL = "claude-sonnet-5-5"

    /**
     * Pošle snímek (JPEG) + prompt Claudovi.
     * Když jpeg == null, pošle jen text (používá tlačítko "Vyzkoušet").
     * Chyby nevyhazuje – vrátí je jako Reply s isError = true.
     */
    fun ask(apiKey: String, prompt: String, jpeg: ByteArray?): Reply {
        if (apiKey.isBlank()) return error("Chybí API klíč – otevři aplikaci AI Pomocník a vlož ho.")

        val client = AnthropicOkHttpClient.builder().apiKey(apiKey).build()
        val started = System.currentTimeMillis()
        try {
            val content = buildList {
                if (jpeg != null) {
                    add(
                        BetaContentBlockParam.ofImage(
                            BetaImageBlockParam.builder()
                                .source(
                                    BetaBase64ImageSource.builder()
                                        .mediaType(BetaBase64ImageSource.MediaType.IMAGE_JPEG)
                                        .data(Base64.encodeToString(jpeg, Base64.NO_WRAP))
                                        .build()
                                )
                                .build()
                        )
                    )
                }
                add(BetaContentBlockParam.ofText(prompt))
            }

            val params = MessageCreateParams.builder()
                .model(MODEL)
                .maxTokens(16000L)
                .thinking(BetaThinkingConfigAdaptive.builder().build())
                .outputConfig(BetaOutputConfig.builder().effort(BetaOutputConfig.Effort.HIGH).build())
                // Když by Sonnet požadavek odmítl, API ho samo zkusí na záložním modelu.
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .fallbacksDefault()
                .addUserMessageOfContentBlockParams(content)
                .build()

            val response = client.beta().messages().create(params)

            val u = response.usage()
            val usage = UsageEntry(
                time = System.currentTimeMillis(),
                model = response.model().asString(),
                withImage = jpeg != null,
                inputTokens = u.inputTokens(),
                cacheReadTokens = u.cacheReadInputTokens().orElse(0L),
                cacheWriteTokens = u.cacheCreationInputTokens().orElse(0L),
                outputTokens = u.outputTokens(),
                durationMs = System.currentTimeMillis() - started,
            )

            if (response.stopReason().orElse(null) == BetaStopReason.REFUSAL) {
                return Reply("Claude odmítl odpovědět.", true, usage)
            }
            val text = response.content()
                .mapNotNull { it.text().orElse(null)?.text() }
                .joinToString("\n")
                .trim()
            return if (text.isEmpty()) Reply("Prázdná odpověď.", true, usage) else Reply(text, false, usage)
        } catch (e: UnauthorizedException) {
            return error("Neplatný API klíč.")
        } catch (e: PermissionDeniedException) {
            return error("API klíč nemá oprávnění: ${e.message}")
        } catch (e: RateLimitException) {
            return error("Moc požadavků najednou, zkus to za chvíli.")
        } catch (e: OverloadedException) {
            return error("Claude je teď přetížený, zkus to za chvíli.")
        } catch (e: BadRequestException) {
            // Sem spadá i "credit balance is too low" (došel kredit).
            return error("Chyba požadavku: ${e.message}")
        } catch (e: AnthropicServiceException) {
            return error("Chyba API (${e.statusCode()}): ${e.message}")
        } catch (e: AnthropicIoException) {
            return error("Nejde se připojit k internetu / k API.")
        } finally {
            client.close()
        }
    }

    private fun error(text: String) = Reply(text, true, null)
}
