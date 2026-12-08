package sample;

import java.util.Map;
import java.util.NoSuchElementException;

public class MapVectorProvider implements VectorProvider {
    private final Map<String, int[]> vectors;

    public MapVectorProvider(Map<String, int[]> vectors) {
        this.vectors = Map.copyOf(vectors);
    }

    @Override
    public int[] load(String id) {
        int[] vector = vectors.get(id);
        if (vector == null) {
            throw new NoSuchElementException("Vector not found: " + id);
        }
        return vector.clone();
    }
}
