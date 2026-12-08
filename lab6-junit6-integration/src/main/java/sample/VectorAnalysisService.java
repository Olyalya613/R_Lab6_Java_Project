package sample;

import java.util.Objects;

public class VectorAnalysisService {
    private final VectorProvider provider;
    private final ReportWriter writer;

    public VectorAnalysisService(VectorProvider provider, ReportWriter writer) {
        this.provider = Objects.requireNonNull(provider);
        this.writer = Objects.requireNonNull(writer);
    }

    public String analyzeAndSave(String leftId, String rightId) {
        requireId(leftId, "leftId");
        requireId(rightId, "rightId");
        int[] left = provider.load(leftId);
        int[] right = provider.load(rightId);
        int product = Vectors.scalarMultiplication(left, right);
        String report = Utils.concatWords(leftId, " · ", rightId, " = ",
                String.valueOf(product));
        writer.save(leftId + ":" + rightId, report);
        return report;
    }

    private static void requireId(String id, String parameter) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(parameter + " must not be blank");
        }
    }
}
