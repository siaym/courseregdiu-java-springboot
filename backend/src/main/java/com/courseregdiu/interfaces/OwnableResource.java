package com.courseregdiu.interfaces;

import java.util.UUID;

/**
 * Contract for domain resources that enforce student ownership and advisor assignment isolation.
 */
public interface OwnableResource {
    boolean isOwnedByStudent(UUID studentId);
    boolean isAccessibleByAdvisor(UUID advisorId);
}
