package gusto.persistence.database.factories.interfaces;

public interface DbContextFactory<T> {
    T createDbContext();
}
