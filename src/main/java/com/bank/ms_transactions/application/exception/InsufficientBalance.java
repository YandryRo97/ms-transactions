package com.bank.ms_transactions.application.exception;

public class InsufficientBalance extends RuntimeException{

    public InsufficientBalance(String message){
        super(message);
    }

}