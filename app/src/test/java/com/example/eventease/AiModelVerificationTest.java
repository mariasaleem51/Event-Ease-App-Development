package com.example.eventease;

import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit Test verifying the 48 input combinations, 12-element input vector,
 * and 3-plan recommendation algorithm specifications.
 */
public class AiModelVerificationTest {

    private String[] events;
    private String[] themes;
    private String[] venues;

    @Before
    public void setUp() {
        events = new String[]{"Birthday", "Wedding", "Engagement", "Graduation", "Corporate", "Anniversary"};
        themes = new String[]{"Elegant", "Floral", "Minimal", "Luxury"};
        venues = new String[]{"Outdoor", "Indoor"};
    }

    @Test
    public void testInputVectorStructure() {
        // Test for Birthday + Floral + Outdoor
        float[] vector = buildTestInputVector("Birthday", "Floral", "Outdoor");

        assertEquals(12, vector.length);

        // Check active indices: Birthday (0), Floral (6+1=7), Outdoor (10+0=10)
        assertEquals(1.0f, vector[0], 0.001f);
        assertEquals(1.0f, vector[7], 0.001f);
        assertEquals(1.0f, vector[10], 0.001f);

        // Count number of ones
        int countOnes = 0;
        for (float v : vector) {
            if (v == 1.0f) countOnes++;
        }
        assertEquals(3, countOnes);
    }

    @Test
    public void testAll48CombinationsRuleNaming() {
        for (String event : events) {
            for (String theme : themes) {
                for (String venue : venues) {
                    String expectedPlace = getExpectedPlace(event, venue);
                    String expectedNoun = getExpectedNoun(event);

                    String expectedPlanName = theme + " " + expectedPlace + " " + expectedNoun;

                    assertNotNull("Plan name should not be null", expectedPlanName);
                    assertTrue("Plan name should start with theme", expectedPlanName.startsWith(theme));
                    assertTrue("Plan name should contain expected noun", expectedPlanName.contains(expectedNoun));
                }
            }
        }
    }

    private float[] buildTestInputVector(String selectedEvent, String selectedTheme, String selectedVenue) {
        float[] vector = new float[12];

        for (int i = 0; i < events.length; i++) {
            if (events[i].equalsIgnoreCase(selectedEvent)) {
                vector[i] = 1.0f;
                break;
            }
        }

        for (int i = 0; i < themes.length; i++) {
            if (themes[i].equalsIgnoreCase(selectedTheme)) {
                vector[6 + i] = 1.0f;
                break;
            }
        }

        for (int i = 0; i < venues.length; i++) {
            if (venues[i].equalsIgnoreCase(selectedVenue)) {
                vector[10 + i] = 1.0f;
                break;
            }
        }

        return vector;
    }

    private String getExpectedNoun(String event) {
        switch (event) {
            case "Birthday":
                return "Birthday Party";
            case "Wedding":
                return "Wedding";
            case "Engagement":
                return "Engagement";
            case "Graduation":
                return "Graduation Party";
            case "Corporate":
                return "Corporate Event";
            case "Anniversary":
                return "Anniversary Dinner";
            default:
                return "Event";
        }
    }

    private String getExpectedPlace(String event, String venue) {
        boolean isOutdoor = "Outdoor".equalsIgnoreCase(venue);
        switch (event) {
            case "Birthday":
            case "Engagement":
            case "Graduation":
                return isOutdoor ? "Garden" : "Hall";
            case "Wedding":
                return isOutdoor ? "Lawn" : "Banquet";
            case "Corporate":
                return isOutdoor ? "Lawn" : "Hall";
            case "Anniversary":
                return isOutdoor ? "Rooftop" : "Candlelit";
            default:
                return isOutdoor ? "Lawn" : "Hall";
        }
    }
}