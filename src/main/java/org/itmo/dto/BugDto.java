package org.itmo.dto;

import org.itmo.type.BugStatusEnum;

public record BugDto(long id, String title, BugStatusEnum status) {
}
