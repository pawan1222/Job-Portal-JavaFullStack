package com.capg.authservice.exception;

/**
 * Thrown when a user attempts an action restricted to higher privileges (e.g., trying to self-assign an ADMIN role).
 */
public class RestrictedUser extends RuntimeException{
    public RestrictedUser(String msg){
        super(msg);
    }
}
