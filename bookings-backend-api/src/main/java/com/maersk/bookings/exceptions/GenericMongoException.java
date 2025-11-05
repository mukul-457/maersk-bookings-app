package com.maersk.bookings.exceptions;

public class GenericMongoException extends RuntimeException{

    public GenericMongoException(){
        super();
    }

    public GenericMongoException(String message){
        super(message);
    }

    public GenericMongoException(String message, Throwable cause){
        super(message, cause);
    }
}
