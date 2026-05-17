package com.leadallocation.service;

import com.leadallocation.model.Lead;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LeadScoringService {

    @Value("${lead.scoring.source-weight:30}")
    private int sourceWeight;

    @Value("${lead.scoring.region-weight:20}")
    private int regionWeight;

    @Value("${lead.scoring.industry-weight:20}")
    private int industryWeight;

    @Value("${lead.scoring.amount-weight:30}")
    private int amountWeight;

    public int calculateScore(Lead lead) {
        int totalWeight = sourceWeight + regionWeight + industryWeight + amountWeight;

        double sourceScore = (lead.getSource() != null) ? lead.getSource().getScore() : 50;
        double regionScore = (lead.getRegion() != null) ? lead.getRegion().getScore() : 60;
        double industryScore = (lead.getIndustry() != null) ? lead.getIndustry().getScore() : 60;
        double amountScore = calculateAmountScore(lead.getEstimatedAmount());

        double weightedScore = (sourceScore * sourceWeight +
                regionScore * regionWeight +
                industryScore * industryWeight +
                amountScore * amountWeight) / totalWeight;

        return (int) Math.round(weightedScore);
    }

    private double calculateAmountScore(Double amount) {
        if (amount == null) return 50;
        if (amount >= 1000000) return 100;
        if (amount >= 500000) return 90;
        if (amount >= 200000) return 80;
        if (amount >= 100000) return 70;
        if (amount >= 50000) return 60;
        return 50;
    }
}