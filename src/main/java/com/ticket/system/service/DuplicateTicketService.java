package com.ticket.system.service;

import com.ticket.system.entity.Ticket;
import com.ticket.system.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class DuplicateTicketService {

    private final TicketRepository ticketRepository;

    // Similarity threshold
    private static final double DUPLICATE_THRESHOLD = 0.85;

    public DuplicateTicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    /**
     * Find tickets that are very similar to the given title and description.
     */
    public List<DuplicateMatch> findDuplicates(
            String title,
            String description) {

        String newText = normalize(
                (title == null ? "" : title)
                        + " "
                        + (description == null ? "" : description)
        );

        List<DuplicateMatch> matches = new ArrayList<>();

        List<Ticket> existingTickets =
                ticketRepository.findAll();

        for (Ticket ticket : existingTickets) {

            String existingText = normalize(
                    (ticket.getTitle() == null ? "" : ticket.getTitle())
                            + " "
                            + (ticket.getDescription() == null
                            ? ""
                            : ticket.getDescription())
            );

            double similarity =
                    calculateSimilarity(newText, existingText);

            if (similarity >= DUPLICATE_THRESHOLD) {

                matches.add(
                        new DuplicateMatch(
                                ticket.getId(),
                                ticket.getTitle(),
                                similarity
                        )
                );
            }
        }

        // Highest similarity first
        matches.sort(
                (a, b) ->
                        Double.compare(
                                b.getSimilarity(),
                                a.getSimilarity()
                        )
        );

        return matches;
    }


    /**
     * Normalize text before comparison.
     */
    private String normalize(String text) {

        return text
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }


    /**
     * Calculate Jaccard similarity using words.
     *
     * This is intentionally simple for Stage 1.
     */
    private double calculateSimilarity(
            String text1,
            String text2) {

        if (text1.isEmpty() || text2.isEmpty()) {
            return 0.0;
        }

        String[] words1 =
                text1.split("\\s+");

        String[] words2 =
                text2.split("\\s+");

        java.util.Set<String> set1 =
                new java.util.HashSet<>(
                        List.of(words1)
                );

        java.util.Set<String> set2 =
                new java.util.HashSet<>(
                        List.of(words2)
                );

        java.util.Set<String> intersection =
                new java.util.HashSet<>(set1);

        intersection.retainAll(set2);

        java.util.Set<String> union =
                new java.util.HashSet<>(set1);

        union.addAll(set2);

        if (union.isEmpty()) {
            return 0.0;
        }

        return (double) intersection.size()
                / union.size();
    }


    /**
     * Response object for a duplicate match.
     */
    public static class DuplicateMatch {

        private Long ticketId;
        private String title;
        private double similarity;

        public DuplicateMatch() {
        }

        public DuplicateMatch(
                Long ticketId,
                String title,
                double similarity) {

            this.ticketId = ticketId;
            this.title = title;
            this.similarity = similarity;
        }

        public Long getTicketId() {
            return ticketId;
        }

        public void setTicketId(Long ticketId) {
            this.ticketId = ticketId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public double getSimilarity() {
            return similarity;
        }

        public void setSimilarity(double similarity) {
            this.similarity = similarity;
        }
    }
}