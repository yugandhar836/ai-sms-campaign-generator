package com.aisms.campaign.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GenerateCampaignRequest(
        @NotBlank(message = "Prompt is required")
        @Size(max = 2000, message = "Prompt must not exceed 2000 characters")
        String prompt,
        @NotBlank(message = "Campaign type is required")
        String campaignType,
        @NotBlank(message = "Tone is required")
        String tone,
        @NotNull(message = "Strict length preference is required")
        Boolean strictLength,
        @NotNull(message = "Emoji preference is required")
        Boolean includeEmojis
) {}
