package gusto.APP.model;

import java.util.Objects;
import java.util.function.Function;

public class Column<E, T> {

    private final String name;
    private final Function<E, T> valueGetter;
    private final Class<T> columnType;

    public Column(String name, Class<T> columnClass, Function<E, T> valueGetter) {
        // see Item 49: Check parameters for validity
        this.name = Objects.requireNonNull(name, "name cannot be null");
        this.columnType = Objects.requireNonNull(columnClass, "column class cannot be null");
        this.valueGetter = Objects.requireNonNull(valueGetter, "value getter cannot be null");
    }

    public T getValue(E entity) {
        return valueGetter.apply(entity);
    }

    public String getName() {
        return name;
    }

    public Class<T> getColumnType() {
        return columnType;
    }
}


