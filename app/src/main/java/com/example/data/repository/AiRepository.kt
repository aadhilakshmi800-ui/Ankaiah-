package com.example.data.repository

import com.example.model.AiToolType
import com.example.model.AppLanguage
import kotlinx.coroutines.delay

sealed interface AiResponse {
    data class Success(
        val content: String,
        val isSamplePreview: Boolean
    ) : AiResponse

    data class Error(val message: String) : AiResponse
}

interface AiRepository {
    val isLiveFirebaseConnected: Boolean
    suspend fun sendChatMessage(prompt: String, language: AppLanguage): AiResponse
    suspend fun runTool(tool: AiToolType, prompt: String, language: AppLanguage): AiResponse
}

/**
 * Placeholder implementation used when Firebase setup is declined.
 * Clearly labels every response as a sample preview and never calls external REST APIs or embeds keys.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveFirebaseConnected: Boolean = false

    override suspend fun sendChatMessage(prompt: String, language: AppLanguage): AiResponse {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty()) {
            return AiResponse.Error(
                if (language == AppLanguage.TE) "దయచేసి ఒక ప్రశ్నను నమోదు చేయండి."
                else "Please enter a question or prompt."
            )
        }
        delay(420L)
        val lower = cleaned.lowercase()
        val body = when (language) {
            AppLanguage.TE -> when {
                "neural" in lower || "న్యూరల్" in lower || "deep" in lower ->
                    "న్యూరల్ నెట్‌వర్క్ అనేది మానవ మెదడులోని న్యూరాన్ల ఆధారంగా పనిచేసే గణిత నమూనా. ఇన్‌పుట్ లేయర్ డేటాను తీసుకుంటుంది, హిడెన్ లేయర్లు ముఖ్యమైన లక్షణాలను నేర్చుకుంటాయి, మరియు అవుట్‌పుట్ లేయర్ తుది అంచనాను ఇస్తుంది."
                "python" in lower || "పైథాన్" in lower || "code" in lower ->
                    "పైథాన్ AI అభివృద్ధిలో అత్యంత ప్రజాదరణ పొందిన భాష. ప్రారంభించడానికి NumPy తో వెక్టర్ గణితం, Pandas తో డేటా శుభ్రత మరియు PyTorch తో మోడల్ శిక్షణ నేర్చుకోండి."
                "machine" in lower || "మెషిన్" in lower || "ml" in lower ->
                    "మెషిన్ లెర్నింగ్ అంటే కంప్యూటర్లకు స్పష్టమైన నియమాలు రాయకుండానే డేటా నుండి నేర్చుకునే సామర్థ్యం. ఉదాహరణకు: ఇమెయిల్ స్పామ్ గుర్తింపు, వాతావరణ అంచనా మరియు తెలుగు అనువాదం."
                else ->
                    "మీరు అడిగిన \"${cleaned}\" పై సరళమైన వివరణ:\n1. ప్రధాన భావన: ఆధునిక AI నమూనాలు డేటాలోని నమూనాలను గుర్తించి సందర్భోచిత ఫలితాలను అందిస్తాయి.\n2. తదుపరి అడుగు: Academy విభాగంలో సంబంధిత పాఠాన్ని చదివి క్విజ్ ప్రయత్నించండి."
            }

            AppLanguage.EN -> when {
                "neural" in lower || "deep" in lower ->
                    "A Neural Network learns by passing numbers through connected layers of weights and activations:\n• Input Layer receives features (pixels, tokens, numbers).\n• Hidden Layers extract patterns using non-linear activations like ReLU.\n• Output Layer produces predictions, refined over time via Backpropagation."
                "python" in lower || "code" in lower ->
                    "To start building AI in Python:\n1. Use NumPy for fast tensor math.\n2. Clean datasets with Pandas.\n3. Train models with PyTorch or Scikit-Learn.\nCheck the Academy tab for interactive Python snippets!"
                "transformer" in lower || "llm" in lower || "attention" in lower ->
                    "Transformers use Self-Attention so every word in a prompt can weigh its relationship to every other word simultaneously—making long-context reasoning fast and parallelizable."
                else ->
                    "Simple breakdown for \"${cleaned}\":\n• Core Idea: Modern AI systems convert inputs into numerical embeddings, match patterns across learned weights, and generate structured outputs.\n• Next Step: Explore related courses in the Academy tab or prototype an idea in Innovation Lab."
            }
        }

        val prefix = if (language == AppLanguage.TE) {
            "[నమూనా ప్రివ్యూ — లైవ్ Gemini AI కోసం Firebase AI Logic అవసరం]\n\n"
        } else {
            "[Sample Preview — Firebase AI Logic Required for Live Gemini]\n\n"
        }
        return AiResponse.Success(content = prefix + body, isSamplePreview = true)
    }

    override suspend fun runTool(
        tool: AiToolType,
        prompt: String,
        language: AppLanguage
    ): AiResponse {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty()) {
            return AiResponse.Error(
                if (language == AppLanguage.TE) "టూల్ ప్రాంప్ట్ ఖాళీగా ఉండకూడదు."
                else "Please enter an input prompt first."
            )
        }
        delay(450L)

        val prefix = if (language == AppLanguage.TE) {
            "[నమూనా ప్రివ్యూ · Firebase AI Logic అవసరం]\n\n"
        } else {
            "[Sample Preview · Firebase AI Logic Required]\n\n"
        }

        val body = when (tool) {
            AiToolType.TEXT_GENERATOR -> if (language == AppLanguage.TE) {
                "శీర్షిక: $cleaned\n\nసారాంశం:\nభవిష్యత్తు సాంకేతికతలో కృత్రిమ మేధస్సు కొత్త ఆవిష్కరణలకు బాటలు వేస్తోంది. విద్యార్థులు మరియు డెవలపర్లు నైతిక, వేగవంతమైన AI పరిష్కారాలను నిర్మించడం ద్వారా సమాజానికి ఎంతో మేలు చేయవచ్చు."
            } else {
                "Draft Output for \"$cleaned\":\n\nArtificial intelligence is shifting from static automation to collaborative intelligence. By pairing clean architecture with transparent human oversight, builders can ship resilient products faster than ever."
            }

            AiToolType.CODE_ASSISTANT -> if (language == AppLanguage.TE) {
                """
                # "$cleaned" కోసం నమూనా పైథాన్ టెంప్లేట్
                import torch
                import torch.nn as nn

                class NextGenBlock(nn.Module):
                    def __init__(self, dim: int = 128):
                        super().__init__()
                        self.net = nn.Sequential(
                            nn.Linear(dim, dim * 2),
                            nn.GELU(),
                            nn.Linear(dim * 2, dim)
                        )
                    def forward(self, x):
                        return x + self.net(x)
                """.trimIndent()
            } else {
                """
                # Sample Starter Code for: $cleaned
                import torch
                import torch.nn as nn

                class NextGenResidualBlock(nn.Module):
                    def __init__(self, hidden_dim: int = 128):
                        super().__init__()
                        self.layers = nn.Sequential(
                            nn.Linear(hidden_dim, hidden_dim * 2),
                            nn.GELU(),
                            nn.Linear(hidden_dim * 2, hidden_dim)
                        )

                    def forward(self, x: torch.Tensor) -> torch.Tensor:
                        return x + self.layers(x)
                """.trimIndent()
            }

            AiToolType.IMAGE_GENERATOR -> if (language == AppLanguage.TE) {
                "దృశ్య రూపకల్పన బ్లూప్రింట్:\n• ప్రాంప్ట్: $cleaned\n• సూచించిన మోడల్: gemini-nano-banana-2.1 (Firebase AI Logic అవసరం)\n• స్టైల్ స్పెసిఫికేషన్: 3D హాలీగ్రాఫిక్ నియాన్ బ్లూ & పర్పుల్ లైటింగ్, డార్క్ గ్లాస్ టెక్స్చర్, 16:9.\n\nగమనిక: ప్రత్యక్ష AI చిత్రాలను రూపొందించడానికి Firebase AI Logic ను ఎనేబుల్ చేయండి."
            } else {
                "Image Concept Blueprint:\n• Prompt: $cleaned\n• Target Model: gemini-nano-banana-2.1 (Requires Firebase AI Logic)\n• Visual Spec: Volumetric neon cyan & electric purple rim lighting, obsidian glass depth, 1K crisp output.\n\nNote: Live image synthesis is disabled until Firebase AI Logic is enabled."
            }

            AiToolType.STUDY_ASSISTANT -> if (language == AppLanguage.TE) {
                "స్టడీ గైడ్ — $cleaned:\n1. సులభ నిర్వచనం: చిన్న భాగాలుగా విడగొట్టి అర్థం చేసుకోండి.\n2. ముఖ్య సూత్రం: ఇన్‌పుట్ -> ప్రాసెసింగ్ -> ఫీడ్‌బ్యాక్ లూప్.\n3. ప్రాక్టీస్ ప్రశ్న: ఈ భావనను మీ స్వంత ప్రాజెక్టులో ఎక్కడ ఉపయోగిస్తారు?"
            } else {
                "Study Revision Card — $cleaned:\n• 1-Line Definition: Break complex behavior into measurable inputs, learned weights, and validation checks.\n• Key Formula: Prediction Error -> Gradient Update -> Better Generalization.\n• Self-Test: Try explaining this concept in 2 sentences without jargon."
            }

            AiToolType.CONTENT_CREATOR -> if (language == AppLanguage.TE) {
                "క్రియేటర్ స్క్రిప్ట్ ($cleaned):\n[హుక్] భవిష్యత్తు AI యుగంలో మీరు ముందుండాలా?\n[ముఖ్య అంశం] NextGen AI తో తెలుగు & ఇంగ్లీష్‌లో ఆధునిక AI నైపుణ్యాలను నేర్చుకోండి.\n[కాల్-టు-యాక్షన్] ఈరోజే మీ మొదటి AI ప్రయోగాన్ని ప్రారంభించండి!"
            } else {
                "Creator Post Draft ($cleaned):\nHook: Building tomorrow's AI starts with mastering fundamentals today.\nBody: Whether you're training your first Python model or shipping a bilingual assistant, clear architecture beats hype every time.\nCTA: Start learning & prototyping in NextGen AI!"
            }
        }
        return AiResponse.Success(content = prefix + body, isSamplePreview = true)
    }
}
