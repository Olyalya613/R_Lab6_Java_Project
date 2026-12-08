package sample;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VectorAnalysisServiceTest {
    @Mock VectorProvider provider;
    @Mock ReportWriter writer;
    VectorAnalysisService sut;

    @BeforeEach
    void setUp() { sut = new VectorAnalysisService(provider, writer); }

    @Test
    void resultIsComputedAndSavedInRequiredOrder() {
        when(provider.load("A")).thenReturn(new int[]{3, 4});
        when(provider.load("B")).thenReturn(new int[]{5, 6});
        assertThat(sut.analyzeAndSave("A", "B")).isEqualTo("A · B = 39");
        InOrder order = inOrder(provider, writer);
        order.verify(provider).load("A");
        order.verify(provider).load("B");
        order.verify(writer).save("A:B", "A · B = 39");
        order.verifyNoMoreInteractions();
    }

    @Test
    void differentLengthsNeverWrite() {
        when(provider.load("A")).thenReturn(new int[]{1});
        when(provider.load("B")).thenReturn(new int[]{2, 3});
        assertThatThrownBy(() -> sut.analyzeAndSave("A", "B"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("different tuple of the vectors (1, 2)");
        verifyNoInteractions(writer);
    }

    @Test
    void rightNullRejectsBeforeAnyInteraction() {
        assertThatThrownBy(() -> sut.analyzeAndSave("A", null))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("rightId must not be blank");
        verifyNoInteractions(provider, writer);
    }

    @Test
    void leftBlankRejectsBeforeAnyInteraction() {
        assertThatThrownBy(() -> sut.analyzeAndSave(" ", "B"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("leftId must not be blank");
        verifyNoInteractions(provider, writer);
    }

    @Test
    void captorConfirmsKeyAndReport() {
        when(provider.load("A")).thenReturn(new int[]{3, 4});
        when(provider.load("B")).thenReturn(new int[]{5, 6});
        sut.analyzeAndSave("A", "B");
        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> report = ArgumentCaptor.forClass(String.class);
        verify(writer).save(key.capture(), report.capture());
        assertThat(key.getValue()).isEqualTo("A:B");
        assertThat(report.getValue()).isEqualTo("A · B = 39");
    }

    @Test
    void missingFirstVectorPropagatesAndDoesNotLoadSecond() {
        when(provider.load("A")).thenThrow(new NoSuchElementException("Vector not found: A"));
        assertThatThrownBy(() -> sut.analyzeAndSave("A", "B"))
                .isInstanceOf(NoSuchElementException.class).hasMessage("Vector not found: A");
        verify(provider).load("A");
        verifyNoMoreInteractions(provider);
        verifyNoInteractions(writer);
    }

    @Test
    void secondLoadFailureNeverWrites() {
        when(provider.load("A")).thenReturn(new int[]{3, 4});
        when(provider.load("B")).thenThrow(new NoSuchElementException("Vector not found: B"));
        assertThatThrownBy(() -> sut.analyzeAndSave("A", "B"))
                .isInstanceOf(NoSuchElementException.class).hasMessage("Vector not found: B");
        verifyNoInteractions(writer);
    }

    @Test
    void negativeProductIsSaved() {
        when(provider.load("A")).thenReturn(new int[]{-2, 3});
        when(provider.load("B")).thenReturn(new int[]{4, -5});
        assertThat(sut.analyzeAndSave("A", "B")).isEqualTo("A · B = -23");
        verify(writer).save("A:B", "A · B = -23");
    }

    @Test
    void rightBlankRejectsBeforeAnyInteraction() {
        assertThatThrownBy(() -> sut.analyzeAndSave("A", " "))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("rightId must not be blank");
        verifyNoInteractions(provider, writer);
    }

    @Test
    void leftNullRejectsBeforeAnyInteraction() {
        assertThatThrownBy(() -> sut.analyzeAndSave(null, "B"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("leftId must not be blank");
        verifyNoInteractions(provider, writer);
    }

    @Test
    void writerFailurePropagatesWithoutRetry() {
        when(provider.load("A")).thenReturn(new int[]{3, 4});
        when(provider.load("B")).thenReturn(new int[]{5, 6});
        IllegalStateException failure = new IllegalStateException("storage unavailable");
        doThrow(failure).when(writer).save("A:B", "A · B = 39");
        assertThatThrownBy(() -> sut.analyzeAndSave("A", "B")).isSameAs(failure);
        verify(writer).save("A:B", "A · B = 39");
        verifyNoMoreInteractions(writer);
    }
}
