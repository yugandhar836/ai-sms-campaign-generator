package com.aisms.campaign.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aisms.campaign.dto.CampaignVariant;
import com.aisms.campaign.dto.GenerateCampaignResponse;
import com.aisms.campaign.service.CampaignService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CampaignController.class)
class CampaignControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CampaignService campaignService;

    @Test
    void rejectsEmptyPrompt() throws Exception {
        mockMvc.perform(post("/api/campaigns/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"prompt":"","campaignType":"Promotional","tone":"Friendly","strictLength":true,"includeEmojis":true}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Prompt is required"));
    }

    @Test
    void returnsThreeVariants() throws Exception {
        when(campaignService.generate(any())).thenReturn(new GenerateCampaignResponse(List.of(
                new CampaignVariant(1, "One", 3),
                new CampaignVariant(2, "Two", 3),
                new CampaignVariant(3, "Three", 5))));

        mockMvc.perform(post("/api/campaigns/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"prompt":"Promote a sale","campaignType":"Promotional","tone":"Friendly","strictLength":true,"includeEmojis":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.variants.length()").value(3));
    }
}
