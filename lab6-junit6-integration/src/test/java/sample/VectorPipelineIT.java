package sample;

import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class VectorPipelineIT {
    @Test
    void fullPipelineStoresActualCalculationResult() {
        MapVectorProvider provider = new MapVectorProvider(Map.of("A", new int[]{3, 4}, "B", new int[]{5, 6}));
        InMemoryReportWriter writer = new InMemoryReportWriter();
        VectorAnalysisService sut = new VectorAnalysisService(provider, writer);
        assertThat(sut.analyzeAndSave("A", "B")).isEqualTo("A · B = 39");
        assertThat(writer.find("A:B")).contains("A · B = 39");
        assertThat(writer.size()).isEqualTo(1);
    }

    @Test
    void differentLengthsLeaveStorageEmpty() {
        InMemoryReportWriter writer = new InMemoryReportWriter();
        VectorAnalysisService sut = new VectorAnalysisService(
                new MapVectorProvider(Map.of("A", new int[]{1}, "B", new int[]{2, 3})), writer);
        assertThatThrownBy(() -> sut.analyzeAndSave("A", "B"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("different tuple of the vectors (1, 2)");
        assertThat(writer.size()).isZero();
        assertThat(writer.find("A:B")).isEmpty();
    }

    @Test
    void missingIdLeavesStorageEmpty() {
        InMemoryReportWriter writer = new InMemoryReportWriter();
        VectorAnalysisService sut = new VectorAnalysisService(
                new MapVectorProvider(Map.of("A", new int[]{3, 4})), writer);
        assertThatThrownBy(() -> sut.analyzeAndSave("A", "missing"))
                .isInstanceOf(NoSuchElementException.class).hasMessage("Vector not found: missing");
        assertThat(writer.size()).isZero();
        assertThat(writer.find("A:missing")).isEmpty();
    }

    @Test
    void twoSuccessfulPairsKeepBothRecords() {
        InMemoryReportWriter writer = new InMemoryReportWriter();
        MapVectorProvider provider = new MapVectorProvider(Map.of(
                "A", new int[]{3, 4}, "B", new int[]{5, 6},
                "C", new int[]{-2, 3}, "D", new int[]{4, -5}));
        VectorAnalysisService sut = new VectorAnalysisService(provider, writer);
        assertThat(sut.analyzeAndSave("A", "B")).isEqualTo("A · B = 39");
        assertThat(sut.analyzeAndSave("C", "D")).isEqualTo("C · D = -23");
        assertThat(writer.find("A:B")).contains("A · B = 39");
        assertThat(writer.find("C:D")).contains("C · D = -23");
        assertThat(writer.size()).isEqualTo(2);
    }
}
