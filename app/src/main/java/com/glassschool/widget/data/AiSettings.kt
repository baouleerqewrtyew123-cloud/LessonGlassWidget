package com.glassschool.widget.data

enum class AiProvider(
    val id: String,
    val title: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val keyHint: String,
    val modelHint: String,
    val keyRequired: Boolean,
    val editableBaseUrl: Boolean,
) {
    GEMINI(
        id = "gemini",
        title = "Gemini",
        defaultBaseUrl = "https://generativelanguage.googleapis.com",
        defaultModel = "gemini-2.5-flash",
        keyHint = "AIza…",
        modelHint = "gemini-2.5-flash",
        keyRequired = true,
        editableBaseUrl = false,
    ),
    OPENAI(
        id = "openai",
        title = "OpenAI",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4.1-mini",
        keyHint = "sk-…",
        modelHint = "gpt-4.1-mini",
        keyRequired = true,
        editableBaseUrl = true,
    ),
    OPENROUTER(
        id = "openrouter",
        title = "OpenRouter",
        defaultBaseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "google/gemini-2.5-flash",
        keyHint = "sk-or-v1-…",
        modelHint = "google/gemini-2.5-flash",
        keyRequired = true,
        editableBaseUrl = true,
    ),
    CUSTOM(
        id = "custom",
        title = "Свой API",
        defaultBaseUrl = "http://10.0.2.2:11434/v1",
        defaultModel = "qwen2.5vl:7b",
        keyHint = "необязательно",
        modelHint = "qwen2.5vl:7b",
        keyRequired = false,
        editableBaseUrl = true,
    );

    companion object {
        fun fromId(id: String?): AiProvider = entries.firstOrNull { it.id == id } ?: GEMINI
    }
}

data class AiProfile(
    val baseUrl: String,
    val model: String,
    val apiKey: String = "",
)

data class AiSettings(
    val activeProvider: AiProvider = AiProvider.GEMINI,
    val profiles: Map<AiProvider, AiProfile> = defaultProfiles(),
) {
    val activeProfile: AiProfile
        get() = profiles[activeProvider] ?: AiProfile(
            baseUrl = activeProvider.defaultBaseUrl,
            model = activeProvider.defaultModel,
        )

    fun withProfile(provider: AiProvider, profile: AiProfile): AiSettings =
        copy(profiles = profiles + (provider to profile))

    companion object {
        fun defaultProfiles(): Map<AiProvider, AiProfile> =
            AiProvider.entries.associateWith { provider ->
                AiProfile(provider.defaultBaseUrl, provider.defaultModel)
            }
    }
}
