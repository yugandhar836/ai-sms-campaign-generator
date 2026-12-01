package com.aisms.campaign.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.aisms.campaign.dto.GenerateCampaignRequest;
import com.aisms.campaign.dto.GenerateCampaignResponse;
import com.aisms.campaign.exception.ApiException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CampaignServiceTest {
    @Mock
    private GeminiService geminiService;

    @InjectMocks
    private CampaignService campaignService;

    @Test
    void acceptsValidGeneration() {
        GenerateCampaignRequest request = new GenerateCampaignRequest(
                "Promote a furniture sale", "Promotional", "Friendly", true, false);
        when(geminiService.generate(request)).thenReturn(List.of("One", "Two", "Three"));

        GenerateCampaignResponse response = campaignService.generate(request);

        assertEquals(3, response.variants().size());
        assertEquals(1, response.variants().get(0).id());
    }

    @Test
    void rejectsVariantOverStrictLimit() {
        GenerateCampaignRequest request = new GenerateCampaignRequest(
                "Promote a sale", "Promotional", "Persuasive", true, true);
        String tooLong = "x".repeat(1601);
        when(geminiService.generate(request)).thenReturn(List.of("One", tooLong, "Three"));

        assertThrows(ApiException.class, () -> campaignService.generate(request));
    }

    @Test
    void rejectsVariantWithEmojiWhenDisabled() {
        GenerateCampaignRequest request = new GenerateCampaignRequest(
                "Promote a sale", "Promotional", "Friendly", true, false);
        when(geminiService.generate(request)).thenReturn(List.of("One", "Two \uD83D\uDE80", "Three"));

        assertThrows(ApiException.class, () -> campaignService.generate(request));
    }
}
