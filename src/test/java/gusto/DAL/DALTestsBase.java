package gusto.DAL;

import gusto.AppContext;
import gusto.DAL.database.interfaces.DbContext;

public abstract class DALTestsBase {

    protected final DbContext dbContext;

    DALTestsBase() {
        dbContext = AppContext.getContext().getBean(DbContext.class);
    }
}
