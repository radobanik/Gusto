package gusto.business.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class IdManager {
    private final AtomicInteger idCounter = new AtomicInteger(1);
    private final Map<Object, Integer> idMap = new HashMap<>();

    public int getOrCreateId(Object entity) {
        return idMap.computeIfAbsent(entity, e -> idCounter.getAndIncrement());
    }
}
