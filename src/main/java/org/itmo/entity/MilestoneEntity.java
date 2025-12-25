package org.itmo.entity;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.itmo.type.MilestoneStatusEnum;
import org.itmo.type.TicketStatusEnum;

import lombok.Getter;
import lombok.Setter;

public final class MilestoneEntity extends AbstractEntity {
    @Getter
    private final String name;
    @Getter
    private final LocalDate startDate;
    @Getter
    private final LocalDate endDate;

    @Getter
    @Setter
    private MilestoneStatusEnum status;

    private final Map<Long, TicketEntity> tickets = new HashMap<>();
    private final Map<UserEntity, Set<TicketEntity>> assigneesTickets = new HashMap<>();

    public MilestoneEntity(String name, LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Start date must not be after end date");
        }
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = MilestoneStatusEnum.OPEN;
    }

    public boolean hasActiveTickets() {
        return tickets.values().stream().anyMatch(t -> t.getStatus() != TicketStatusEnum.COMPLETED);
    }

    public Set<TicketEntity> getAssignedTickets(UserEntity user) {
        var tickets = assigneesTickets.get(user);
        if (tickets == null) {
            return new HashSet<>();
        }
        return tickets;
    }

    public TicketEntity createTicket(String title) {
        TicketEntity ticket = new TicketEntity(title);
        tickets.put(ticket.getId(), ticket);
        return ticket;
    }

    public void assignTicket(UserEntity assignee, TicketEntity ticket) {
        if (tickets.get(ticket.getId()) == null) {
            throw new IllegalArgumentException("Unknown ticket");
        }
        assigneesTickets.compute(assignee, (_, v) -> {
            //                              ^^^ feature!
            if (v == null) {
                Set<TicketEntity> set = new HashSet<>();
                set.add(ticket);
                return set;
            }
            v.add(ticket);
            return v;
        });
    }
}
