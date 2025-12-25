package org.itmo.dto;

import java.util.Set;

public record ProjectBugsDto(ProjectDto projectDto, Set<BugDto> bugs) {
}
