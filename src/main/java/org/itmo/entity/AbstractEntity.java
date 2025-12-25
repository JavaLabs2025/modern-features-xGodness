package org.itmo.entity;

import java.util.concurrent.atomic.AtomicLong;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@EqualsAndHashCode
public sealed abstract class AbstractEntity permits BugEntity, MilestoneEntity, ProjectEntity, TicketEntity, UserEntity {
    private static final AtomicLong idSequence = new AtomicLong(0);

    @Getter
    private final Long id;

    public AbstractEntity() {
        this.id = idSequence.incrementAndGet();
    }
}
