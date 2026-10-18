
package com.orbic.backend.application;

import com.orbic.backend.auth.User;
import com.orbic.backend.auth.UserRepository;
import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ApplicationOwnershipIntegrationTest {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Test
    void usersCannotAccessEachOthersApplications() {
        User userA = userRepository.save(
                new User("ownership-a@orbic.test", "test-hash-a")
        );

        User userB = userRepository.save(
                new User("ownership-b@orbic.test", "test-hash-b")
        );

        Job job = createTestJob("ownership-access");

        Application applicationA = new Application(
                job,
                ApplicationStatus.SAVED,
                null,
                "User A's application"
        );
        applicationA.setUser(userA);

        Application applicationB = new Application(
                job,
                ApplicationStatus.SAVED,
                null,
                "User B's application"
        );
        applicationB.setUser(userB);

        applicationRepository.saveAndFlush(applicationA);
        applicationRepository.saveAndFlush(applicationB);

        try {
            authenticateAs(userA);

            List<Application> userAApplications =
                    applicationService.getAllApplications();

            assertTrue(
                    userAApplications.stream()
                            .anyMatch(a -> a.getId().equals(applicationA.getId()))
            );

            assertFalse(
                    userAApplications.stream()
                            .anyMatch(a -> a.getId().equals(applicationB.getId()))
            );

            assertTrue(
                    applicationService.getApplicationById(
                            applicationA.getId()
                    ).isPresent()
            );

            assertTrue(
                    applicationService.getApplicationById(
                            applicationB.getId()
                    ).isEmpty()
            );

            authenticateAs(userB);

            List<Application> userBApplications =
                    applicationService.getAllApplications();

            assertTrue(
                    userBApplications.stream()
                            .anyMatch(a -> a.getId().equals(applicationB.getId()))
            );

            assertFalse(
                    userBApplications.stream()
                            .anyMatch(a -> a.getId().equals(applicationA.getId()))
            );

            assertTrue(
                    applicationService.getApplicationById(
                            applicationB.getId()
                    ).isPresent()
            );

            assertTrue(
                    applicationService.getApplicationById(
                            applicationA.getId()
                    ).isEmpty()
            );

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void userCannotUpdateAnotherUsersApplication() {
        User userA = userRepository.save(
                new User("update-a@orbic.test", "test-hash-a")
        );

        User userB = userRepository.save(
                new User("update-b@orbic.test", "test-hash-b")
        );

        Job job = createTestJob("ownership-update");

        Application applicationB = new Application(
                job,
                ApplicationStatus.SAVED,
                null,
                "Original notes"
        );
        applicationB.setUser(userB);

        applicationRepository.saveAndFlush(applicationB);

        try {
            authenticateAs(userA);

            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class,
                    () -> applicationService.updateApplication(
                            applicationB.getId(),
                            new UpdateApplicationRequest(
                                    ApplicationStatus.INTERVIEW,
                                    "Unauthorized update"
                            )
                    )
            );

            assertEquals(404, exception.getStatusCode().value());

            // Verify the original record was not modified.
            applicationRepository.flush();

            Application unchanged = applicationRepository
                    .findById(applicationB.getId())
                    .orElseThrow();

            assertEquals(
                    ApplicationStatus.SAVED,
                    unchanged.getStatus()
            );

            assertEquals(
                    "Original notes",
                    unchanged.getNotes()
            );

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private Job createTestJob(String suffix) {
        Job job = new Job(
                "Ownership Test Job",
                "Orbic Test Company",
                "Remote",
                JobType.FULL_TIME,
                "https://example.com/orbic/test/" + suffix,
                "Job created for application ownership testing",
                "TEST"
        );

        return jobRepository.saveAndFlush(job);
    }

    private void authenticateAs(User user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        List.of()
                )
        );
    }
}
