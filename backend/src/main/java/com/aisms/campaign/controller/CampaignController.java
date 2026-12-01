package com.aisms.campaign.controller;

import com.aisms.campaign.dto.GenerateCampaignRequest;
import com.aisms.campaign.dto.GenerateCampaignResponse;
import com.aisms.campaign.service.CampaignService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {
    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping("/generate")
    public GenerateCampaignResponse generate(@Valid @RequestBody GenerateCampaignRequest request) {
        return campaignService.generate(request);
    }
}
