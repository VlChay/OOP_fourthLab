package com.oop_fourthlab.schedule;

public class GroupNotFoundException extends RuntimeException {

    public GroupNotFoundException(String groupNumber) {
        super(groupNumber);
    }
}
