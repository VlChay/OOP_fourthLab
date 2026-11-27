package com.oop_fourthlab.exception;

public class GroupNotFoundException extends RuntimeException {

    public GroupNotFoundException(String groupNumber) {
        super(groupNumber);
    }
}
