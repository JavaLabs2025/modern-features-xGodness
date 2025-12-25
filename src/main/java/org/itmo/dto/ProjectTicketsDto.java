package org.itmo.dto;

import java.util.Set;

import org.itmo.entity.TicketEntity;

public record ProjectTicketsDto(ProjectDto projectDto, Set<TicketEntity> tickets) {
}
