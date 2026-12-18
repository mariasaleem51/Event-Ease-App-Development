package com.example.eventease;

import android.content.Context;

import java.util.List;

/**
 * Legacy compatibility wrapper forwarding to EventEaseAiRepository.
 */
public class EventEaseAiModelHelper {

    private final EventEaseAiRepository repository;

    public EventEaseAiModelHelper(Context context) {
        this.repository = EventEaseAiRepository.getInstance(context);
    }

    public List<EventEaseAiRepository.RecommendationResult> predictRecommendedPlans(
            String eventType,
            String theme,
            String venueType
    ) {
        return repository.getRecommendations(eventType, theme, venueType);
    }
}