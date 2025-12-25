package org.itmo.entity;

import org.itmo.type.TicketStatusEnum;

import lombok.Getter;

@Getter
public final class TicketEntity extends AbstractEntity {
    private final String title;
    private TicketStatusEnum status;

    public TicketEntity(String title) {
        super();
        this.title = title;
        this.status = TicketStatusEnum.NEW;
    }

    public void accept() {
        this.status = TicketStatusEnum.ACCEPTED;
    }

    public void startProgress() {
        this.status = TicketStatusEnum.IN_PROGRESS;
    }

    public void complete() {
        this.status = TicketStatusEnum.COMPLETED;
    }
}
