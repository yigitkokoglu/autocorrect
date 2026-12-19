public class Candidate {
    String word;
    int distance;
    int frequency;

    Candidate(String word, int distance, int frequency) {
        this.word = word;
        this.distance = distance;
        this.frequency = frequency;
    }

    // Smaller distance first, then higher frequency, then alphabetical order.
    boolean isBetterThan(Candidate other) {
        if (distance != other.distance) return distance < other.distance;
        if (frequency != other.frequency) return frequency > other.frequency;
        return word.compareTo(other.word) < 0;
    }
}
