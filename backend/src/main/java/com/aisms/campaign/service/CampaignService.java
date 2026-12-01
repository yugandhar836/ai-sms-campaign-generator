package com.aisms.campaign.service;

import com.aisms.campaign.dto.CampaignVariant;
import com.aisms.campaign.dto.GenerateCampaignRequest;
import com.aisms.campaign.dto.GenerateCampaignResponse;
import com.aisms.campaign.exception.ApiException;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CampaignService {
    private static final int MAX_LENGTH = 1600;
    private static final Set<String> CAMPAIGN_TYPES = Set.of(
            "Promotional", "Special Offer / Discount", "Reminder", "Appointment Reminder",
            "Follow-up", "Announcement", "Event Invitation", "Thank You");
    private static final Set<String> TONES = Set.of(
            "Professional", "Friendly", "Persuasive", "Casual", "Urgent", "Exciting");

    private final GeminiService geminiService;

    public CampaignService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public GenerateCampaignResponse generate(GenerateCampaignRequest request) {
        if (!CAMPAIGN_TYPES.contains(request.campaignType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid campaign type.");
        }
        if (!TONES.contains(request.tone())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid tone.");
        }

        List<String> messages = geminiService.generate(request);
        if (messages == null || messages.size() != 3) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "AI generation did not return exactly 3 messages.");
        }

        java.util.ArrayList<CampaignVariant> variants = new java.util.ArrayList<>();
        for (int i = 0; i < messages.size(); i++) {
            String content = messages.get(i);
            if (content == null || content.isBlank()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "AI generation returned an empty variant.");
            }
            if (Boolean.TRUE.equals(request.strictLength()) && content.length() > MAX_LENGTH) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "A generated message exceeded the 1600-character limit.");
            }
            if (Boolean.FALSE.equals(request.includeEmojis()) && containsEmoji(content)) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "A generated message contained emojis when they were disabled.");
            }
            variants.add(new CampaignVariant(i + 1, content, content.length()));
        }
        return new GenerateCampaignResponse(List.copyOf(variants));
    }

    private boolean containsEmoji(String text) {
        return text.codePoints().anyMatch(this::isEmojiCodePoint);
    }

    private boolean isEmojiCodePoint(int codePoint) {
        return codePoint >= 0x1F000 && codePoint <= 0x1FAFF
                || codePoint >= 0x2600 && codePoint <= 0x27BF;
    }
}
