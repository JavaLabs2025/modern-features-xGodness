package org.itmo.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.itmo.CurrentUserHolder;
import org.itmo.dto.ProjectBugsDto;
import org.itmo.dto.ProjectTicketsDto;
import org.itmo.entity.ProjectEntity;

public class ProjectService {
    private final Map<Long, ProjectEntity> projects = new HashMap<>();

    public ProjectEntity createProject(String name) {
        return new ProjectEntity(name, CurrentUserHolder.getUser());
    }

    public Set<ProjectEntity> getUserProjects() {
        var user = CurrentUserHolder.getUser();
        return projects.values().stream()
                .filter(p -> !p.getUserRoles(user).isEmpty())
                .collect(Collectors.toSet());
    }

    public Set<ProjectTicketsDto> getTickets() {
        return projects.values().stream()
                .map(p -> {
                    var tickets = p.getAssignedTickets();
                    return new ProjectTicketsDto(p.toDto(), tickets);
                })
                .collect(Collectors.toSet());
    }

    public Set<ProjectBugsDto> getBugs() {
        return projects.values().stream()
                .map(p -> {
                    var bugs = p.getBugsToFix();
                    return new ProjectBugsDto(p.toDto(), bugs);
                })
                .filter(dto -> !dto.bugs().isEmpty())
                .collect(Collectors.toSet());
    }
}
