package org.itmo.entity;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

import org.itmo.CurrentUserHolder;
import org.itmo.dto.BugDto;
import org.itmo.dto.ProjectDto;
import org.itmo.type.BugStatusEnum;
import org.itmo.type.MilestoneStatusEnum;
import org.itmo.type.RoleEnum;

import lombok.Getter;

public final class ProjectEntity extends AbstractEntity {
    @Getter
    private final String name;
    @Getter
    private final UserEntity manager;

    @Getter
    private UserEntity teamLead;

    private final Set<UserEntity> developers = new HashSet<>();
    private final Set<UserEntity> testers = new HashSet<>();

    private final Queue<MilestoneEntity> milestones = new LinkedList<>();
    private final List<MilestoneEntity> closedMilestones = new LinkedList<>();

    private final Map<Long, BugEntity> bugs = new HashMap<>();

    public ProjectEntity(String name, UserEntity manager) {
        super();
        this.name = name;
        this.manager = manager;
    }

    public ProjectEntity(String name, UserEntity manager, UserEntity teamLead) {
        super();
        this.name = name;
        this.manager = manager;
        this.teamLead = teamLead;
    }

    public void addDeveloper(UserEntity user) {
        checkAnyAccess(RoleEnum.MANAGER);
        if (developers.contains(user)) {
            throw new IllegalStateException("User %s is already a developer in project %s".formatted(user.getUsername(), this.name));
        }
        developers.add(user);
    }

    public void addTester(UserEntity user) {
        checkAnyAccess(RoleEnum.MANAGER);
        if (testers.contains(user)) {
            throw new IllegalStateException("User %s is already a tester in project %s".formatted(user.getUsername(), this.name));
        }
        testers.add(user);
    }

    public void assignTeamLead(UserEntity user) {
        checkAnyAccess(RoleEnum.MANAGER);
        this.teamLead = user;
    }

    public void createMilestone(String name, LocalDate startDate, LocalDate endDate) {
        checkAnyAccess(RoleEnum.MANAGER);
        var milestone = new MilestoneEntity(name,startDate, endDate);
        milestones.add(milestone);
    }

    public void closeCurrentMilestone() {
        checkAnyAccess(RoleEnum.MANAGER);
        var milestone = getCurrentMilestone();
        if (milestone.hasActiveTickets()) {
            throw new IllegalStateException("All tickets must be completed before milestone can be closed");
        }
        milestone.setStatus(MilestoneStatusEnum.CLOSED);
        milestones.poll();
        closedMilestones.add(milestone);
    }

    public void activateNextMilestone() {
        checkAnyAccess(RoleEnum.MANAGER);
        if (milestones.isEmpty()) {
            throw new IllegalStateException("There is no milestone to activate");
        }
        var milestone = milestones.peek();
        milestone.setStatus(MilestoneStatusEnum.ACTIVE);
    }

    public Set<TicketEntity> getAssignedTickets() {
        UserEntity user = CurrentUserHolder.getUser();
        return getCurrentMilestone().getAssignedTickets(user);
    }

    public TicketEntity createTicket(String title) {
        checkAnyAccess(RoleEnum.MANAGER, RoleEnum.TEAM_LEAD);
        return getCurrentMilestone().createTicket(title);
    }

    public void assignTicket(UserEntity assignee, TicketEntity ticket) {
        checkAnyAccess(RoleEnum.MANAGER, RoleEnum.TEAM_LEAD);
        if (!developers.contains(assignee)) {
            throw new IllegalStateException("Assignee is not developer");
        }
        getCurrentMilestone().assignTicket(assignee, ticket);
    }

    public BugDto createBug(String title) {
        checkAnyAccess(RoleEnum.DEVELOPER, RoleEnum.TESTER);
        var bug = new BugEntity(title);
        bugs.put(bug.getId(), bug);
        return bug.toDto();
    }

    public Set<BugDto> getBugsToFix() {
        if (!getUserRoles(CurrentUserHolder.getUser()).contains(RoleEnum.DEVELOPER)) {
            return Set.of();
        }
        return bugs.values().stream()
                .filter(b -> b.getStatus() == BugStatusEnum.NEW)
                .map(BugEntity::toDto)
                .collect(Collectors.toSet());
    }

    public void fixBug(long id) {
        checkAnyAccess(RoleEnum.DEVELOPER);
        var bug = bugs.get(id);
        if (bug == null) {
            throw new IllegalArgumentException("Unknown bug");
        }
        bug.setStatus(BugStatusEnum.FIXED);
    }

    public Set<BugDto> getBugsToTest() {
        if (!getUserRoles(CurrentUserHolder.getUser()).contains(RoleEnum.TESTER)) {
            return Set.of();
        }
        return bugs.values().stream()
                .filter(b -> b.getStatus() == BugStatusEnum.FIXED)
                .map(BugEntity::toDto)
                .collect(Collectors.toSet());
    }

    public void testBug(long id) {
        checkAnyAccess(RoleEnum.TESTER);
        var bug = bugs.get(id);
        if (bug == null) {
            throw new IllegalArgumentException("Unknown bug");
        }
        bug.setStatus(BugStatusEnum.TESTED);
    }

    public Set<RoleEnum> getUserRoles(UserEntity user) {
        Set<RoleEnum> userRoles = new HashSet<>();
        if (manager.equals(user)) {
            userRoles.add(RoleEnum.MANAGER);
        }
        if (teamLead != null && teamLead.equals(user)) {
            userRoles.add(RoleEnum.TEAM_LEAD);
        }
        if (developers.contains(user)) {
            userRoles.add(RoleEnum.DEVELOPER);
        }
        if (testers.contains(user)) {
            userRoles.add(RoleEnum.TESTER);
        }
        return userRoles;
    }

    public ProjectDto toDto() {
        return new ProjectDto(getId(), name);
    }

    private MilestoneEntity getCurrentMilestone() {
        checkActiveMilestone();
        return milestones.peek();
    }

    private void checkActiveMilestone() {
        if (milestones.isEmpty() || milestones.peek().getStatus() != MilestoneStatusEnum.ACTIVE) {
            throw new IllegalStateException("There is no active milestone");
        }
    }

    private void checkAnyAccess(RoleEnum... roles) {
        var userRoles = getUserRoles(CurrentUserHolder.getUser());
        for (var role : roles) {
            if (userRoles.contains(role)) {
                return;
            }
        }
        throw new SecurityException("Operation not allowed");
    }
}
