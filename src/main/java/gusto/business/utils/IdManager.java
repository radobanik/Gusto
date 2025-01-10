package gusto.business.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class IdManager {
    private final AtomicInteger idCounter = new AtomicInteger(1);
    private final Map<Integer, Integer> idMap = new HashMap<>();

    public int getOrCreateId(int entityId) {
        return idMap.computeIfAbsent(entityId, e -> idCounter.getAndIncrement());
    }
}
