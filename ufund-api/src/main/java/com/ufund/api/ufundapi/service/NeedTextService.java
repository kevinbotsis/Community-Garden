package com.ufund.api.ufundapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Allows AI to generate a cost or description when prompted
 * 
 * @author Kevin B, Levi Haley
 */
@Service
public class NeedTextService {

    // API key for application.properties
    private String apiKey = "sk_LfBhgG3xe7q1ICIvE7EFj2AyMclslAIJ";

    private final RestTemplate restTemplate;

    public NeedTextService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Second constructor to help with testing
     * @param restTemplate mock rest
     */
    public NeedTextService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Gets a description created by AI
     * @param name name of the need
     * @param category category the need is in
     * @return description of the need
     */
    public String generateDescription(String name, String category) {
        String prompt = buildPromptDescription(name, category);
        String response = callPollinations(prompt);
        if(response.replaceAll("[^0-9-]", "").contains("-1")) {
            response = "This need does not appear appropriate for a community garden. If it is needed, create an appropriate description and cost.";
        }
        return response;
    }

    /**
     * Gets a cost created by AI
     * @param name name of the need
     * @return cost of the need
     */
    public int generateCost(String name) {
        String prompt = buildPromptCost(name);
        String response = callPollinations(prompt);

        try {
            // Remove anything that is not a digit
            response = response.replaceAll("[^0-9-]", "");
            if(response.equals("-1")) {
            return 0;
            }
            return Integer.parseInt(response);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Calls Pollinations API using simple GET endpoint
     * @param prompt prompt to send
     * @return AI generated text
     */
    private String callPollinations(String prompt) {
        try {
            String encodedPrompt = URLEncoder.encode(prompt, StandardCharsets.UTF_8);
            String url = "https://gen.pollinations.ai/text/" + encodedPrompt + "?model=nova-fast&key=" + apiKey;

            String response = restTemplate.getForObject(url, String.class);
            return response;
        } catch (Exception e) {
            return "Error generating response";
        }
    }

    /**
     * Gets a a prompt for description
     * @param name name of the need
     * @param category category the need is in
     * @return a prompt to send to the AI
     */
    private String buildPromptDescription(String name, String category) {
        return "You are a catalog validator. Rule: If the item is physically used in a garden (e.g., Shovel, Daisy, Soil), write a 1-sentence description. " +
            "Rule: If the item is abstract, violent, financial, or unrelated (e.g., War, Bitcoin, Slot Machine), return ONLY -1. " +
            "Task: Provide the description for Name: " + name + ", Category: " + category + ". Output ONLY the result.";
    }

    /**
     * Gets a a prompt for cost
     * @param name name of the need
     * @return a prompt to send to the AI
     */
    private String buildPromptCost(String name) {
        return "You are a price estimator. Rule: Return ONLY a positive integer for real garden items (e.g., Seeds, Tools). " +
           "Rule: Return ONLY -1 for inappropriate, violent, or non-garden items (e.g., War, Crypto, Weapons). " +
           "Task: Provide the USD cost for: " + name + ". Output ONLY the number.";
    }
}