package org.itmo;

import java.time.LocalDate;

import org.itmo.entity.UserEntity;
import org.itmo.service.ProjectService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseTest {

    @Test
    void baseTest() {
        var projectService = new ProjectService();

        var manager = new UserEntity("manager");
        var teamLead = new UserEntity("teamLead");
        var developer = new UserEntity("developer");
        var tester = new UserEntity("tester");

        assertThrows(IllegalStateException.class, () -> projectService.createProject("project"));

        CurrentUserHolder.setUser(manager);
        var project = projectService.createProject("project");
        project.assignTeamLead(teamLead);
        project.addDeveloper(developer);
        project.addTester(tester);

        assertThrows(IllegalStateException.class, () -> project.createTicket("ticket 1"));
        project.createMilestone("milestone", LocalDate.now(), LocalDate.now().plusDays(14));

        assertThrows(IllegalStateException.class, () -> project.createTicket("ticket 1"));
        project.activateNextMilestone();

        CurrentUserHolder.setUser(teamLead);
        var ticket = project.createTicket("ticket 1");
        project.assignTicket(developer, ticket);

        CurrentUserHolder.setUser(developer);
        var tickets = project.getAssignedTickets();
        assertTrue(tickets.size() == 1 && tickets.stream().findFirst().get().equals(ticket));

        ticket.accept();
        ticket.startProgress();
        project.createBug("bug");

        var bugs = project.getBugsToFix();
        assertEquals(1, bugs.size());
        var bug = bugs.stream().findFirst().get();

        CurrentUserHolder.setUser(tester);
        assertThrows(SecurityException.class, () -> project.fixBug(bug.id()));
        CurrentUserHolder.setUser(developer);
        project.fixBug(bug.id());

        CurrentUserHolder.setUser(tester);
        var bugsToTest = project.getBugsToTest();
        assertEquals(1, bugsToTest.size());
        var bugToTest = bugsToTest.stream().findFirst().get();

        CurrentUserHolder.setUser(developer);
        assertThrows(SecurityException.class, () -> project.testBug(bugToTest.id()));
        CurrentUserHolder.setUser(tester);
        project.testBug(bugToTest.id());

        CurrentUserHolder.setUser(manager);
        assertThrows(IllegalStateException.class, project::closeCurrentMilestone);

        CurrentUserHolder.setUser(developer);
        ticket.complete();

        CurrentUserHolder.setUser(manager);
        project.closeCurrentMilestone();
    }
}
