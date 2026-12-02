package dev.sam.spend.exception;

/**
 * ExpenseNotFoundException
 */
public class ExpenseNotFoundException extends RuntimeException{

    public ExpenseNotFoundException(String msg) {
        super(msg);
    }
}
