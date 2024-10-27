package gusto.DAL.database.factories.interfaces;

public interface DbContextFactory<T> {
    T CreateDbContext();
}
