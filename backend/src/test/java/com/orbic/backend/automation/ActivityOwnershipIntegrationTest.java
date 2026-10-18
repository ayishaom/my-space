
package com.orbic.backend.automation;

import com.orbic.backend.application.Application;
import com.orbic.backend.application.ApplicationRepository;
import com.orbic.backend.application.ApplicationStatus;
import com.orbic.backend.auth.User;
import com.orbic.backend.auth.UserRepository;
import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ActivityOwnershipIntegrationTest {

    @Autowired
    private ActivityController activityController;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void usersOnlySeeTheirOwnActivityHistory() {
        User userA = createUser("activity-a@orbic.test");
        User userB = createUser("activity-b@orbic.test");

        Job job = createTestJob();

        Application applicationA = createApplication(userA, job);
        Application applicationB = createApplication(userB, job);

        Long executionA = createExecution(
                applicationA.getId(),
                "ACTIVITY_TEST_A"
        );

        Long executionB = createExecution(
                applicationB.getId(),
                "ACTIVITY_TEST_B"
        );

        try {
            authenticateAs(userA);

            var activityA = activityController.getActivity();

            assertTrue(
                    activityA.stream()
                            .anyMatch(a -> a.id().equals(executionA))
            );

            assertFalse(
                    activityA.stream()
                            .anyMatch(a -> a.id().equals(executionB))
            );

            authenticateAs(userB);

            var activityB = activityController.getActivity();

            assertTrue(
                    activityB.stream()
                            .anyMatch(a -> a.id().equals(executionB))
            );

            assertFalse(
                    activityB.stream()
                            .anyMatch(a -> a.id().equals(executionA))
            );

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private Job createTestJob() {
        Job job = new Job(
                "Activity Ownership Test Job",
                "Orbic Test Company",
                "Remote",
                JobType.FULL_TIME,
                "https://example.com/orbic/test/activity-ownership",
                "Job created for activity ownership testing",
                "TEST"
        );

        return jobRepository.saveAndFlush(job);
    }

    private User createUser(String email) {
        return userRepository.save(
                new User(email, "test-hash")
        );
    }

    private Application createApplication(
            User user,
            Job job
    ) {
        Application application = new Application(
                job,
                ApplicationStatus.SAVED,
                null,
                "Activity ownership test"
        );

        application.setUser(user);

        return applicationRepository.saveAndFlush(application);
    }

    private Long createExecution(
            Long applicationId,
            String ruleKey
    ) {
        return jdbcTemplate.queryForObject(
                """
                INSERT INTO automation_executions
                    (application_id, rule_key, task_id, task_title)
                VALUES (?, ?, NULL, 'Ownership test task')
                RETURNING id
                """,
                Long.class,
                applicationId,
                ruleKey
        );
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
