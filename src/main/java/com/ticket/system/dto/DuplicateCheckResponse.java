package com.ticket.system.dto;

public class DuplicateCheckResponse {

    private boolean duplicate;
    private double similarity;
    private Long similarTicketId;
    private String similarTicketTitle;
    private double threshold;

    public DuplicateCheckResponse() {
    }

    public DuplicateCheckResponse(
            boolean duplicate,
            double similarity,
            Long similarTicketId,
            String similarTicketTitle,
            double threshold) {

        this.duplicate = duplicate;
        this.similarity = similarity;
        this.similarTicketId = similarTicketId;
        this.similarTicketTitle = similarTicketTitle;
        this.threshold = threshold;
    }

    public boolean isDuplicate() {
        return duplicate;
    }

    public void setDuplicate(boolean duplicate) {
        this.duplicate = duplicate;
    }

    public double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(double similarity) {
        this.similarity = similarity;
    }

    public Long getSimilarTicketId() {
        return similarTicketId;
    }

    public void setSimilarTicketId(Long similarTicketId) {
        this.similarTicketId = similarTicketId;
    }

    public String getSimilarTicketTitle() {
        return similarTicketTitle;
    }

    public void setSimilarTicketTitle(String similarTicketTitle) {
        this.similarTicketTitle = similarTicketTitle;
    }

    public double getThreshold() {
        return threshold;
    }

    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }
}