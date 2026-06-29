package com.mapit.sup.srlmOnWheels.constants;

import java.util.Set;

public interface AssignmentStatus {

    String PENDING = "PENDING";
    String ACCEPTED = "ACCEPTED";
    String REJECTED = "REJECTED";// if sp reject the request 
    String IN_PROGRESS = "IN_PROGRESS";
    String COMPLETED = "COMPLETED";
    
    String EXPIRED = "EXPIRED"; //if time slot duration expired
    String CANCELLED = "CANCELLED"; // if customer cancel the request

    Set<String> VALID_STATUSES = Set.of(
            PENDING,
            ACCEPTED,
            REJECTED,
            IN_PROGRESS,
            COMPLETED,
            
            EXPIRED,
            CANCELLED
    );

    static boolean isValid(String status) {
        return status != null && VALID_STATUSES.contains(status.toUpperCase());
    }

}
