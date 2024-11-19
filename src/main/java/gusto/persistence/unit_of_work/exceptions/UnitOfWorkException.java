package gusto.persistence.unit_of_work.exceptions;

public class UnitOfWorkException extends Exception {
    public UnitOfWorkException(String s, Exception e) {
        super(s, e);
    }

    public UnitOfWorkException(String s) {
        super(s);
    }
}


