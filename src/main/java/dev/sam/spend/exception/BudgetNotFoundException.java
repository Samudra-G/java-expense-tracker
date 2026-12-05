package dev.sam.spend.exception;

/**
 * BudgetNotFoundException
 */
public class BudgetNotFoundException extends RuntimeException{

    public BudgetNotFoundException(String msg) {
        super(msg);
    }
}
