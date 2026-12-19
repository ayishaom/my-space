package com.orbic.backend.matching;

import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class JobMatchingService {

    private final JobEligibilityService eligibilityService;
    private final JobRepository jobRepository;
    private final MatchingProfile profile =
        MatchingProfile.defaultProfile();

    public JobMatchingService(
        JobRepository jobRepository,
        JobEligibilityService eligibilityService) {
        this.jobRepository = jobRepository;
        this.eligibilityService = eligibilityService;
    }

    public List<JobMatch> getMatches() {
        return jobRepository.findAll()
            .stream()
            .filter(eligibilityService::isEligible)
            .map(this::scoreJob)
            .sorted(
                Comparator.comparingInt(JobMatch::score)
                    .reversed()
            )
            .toList();
    }

    public JobMatch scoreJob(Job job) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        String title = normalize(job.getTitle());
        String description = normalize(job.getDescription());
        String location = normalize(job.getLocation());

        // 1. Job title relevance: max 35
        boolean titleMatches = profile.preferredTitles()
            .stream()
            .anyMatch(keyword -> containsPhrase(title, keyword));

        if (titleMatches) {
            score += 35;
            reasons.add("Relevant job title");
        } else if (
            containsPhrase(title, "developer") ||
            containsPhrase(title, "engineer") ||
            containsPhrase(title, "security") ||
            containsPhrase(title, "network")
        ) {
            score += 15;
            reasons.add("Related technical role");
        }

        // 2. Skills: max 30, 6 points each
        int matchedSkills = 0;

        String searchableText = title + " " + description;

        for (String skill : profile.skills()) {
            if (containsPhrase(searchableText, skill)) {
                matchedSkills++;
            }
        }

        int skillPoints = Math.min(matchedSkills * 6, 30);
        score += skillPoints;

        if (matchedSkills > 0) {
            reasons.add(
                matchedSkills + " matching skill(s)"
            );
        }

        // 3. Experience level: max 25
        boolean seniorRole =
            containsPhrase(title, "senior") ||
            containsPhrase(title, "lead") ||
            containsPhrase(title, "principal") ||
            containsPhrase(title, "staff") ||
            containsPhrase(title, "manager");

        boolean entryLevel =
            containsPhrase(title, "intern") ||
            containsPhrase(title, "internship") ||
            containsPhrase(title, "junior") ||
            containsPhrase(title, "graduate") ||
            containsPhrase(title, "entry level") ||
            containsPhrase(title, "entry-level") ||
            containsPhrase(title, "trainee");

        if (seniorRole) {
            reasons.add("Senior-level role");
        } else if (
            entryLevel ||
            job.getType() == JobType.INTERNSHIP ||
            job.getType() == JobType.GRADUATE
        ) {
            score += 25;
            reasons.add("Suitable experience level");
        } else {
            score += 10;
            reasons.add("Experience level unspecified");
        }

        // 4. Location: max 10
        boolean locationMatches = profile.preferredLocations()
            .stream()
            .anyMatch(keyword -> containsPhrase(location, keyword));

        if (locationMatches) {
            score += 10;
            reasons.add("Preferred location");
        }

        return new JobMatch(
            job,
            Math.min(score, 100),
            reasons
        );
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }

        return value
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^\\p{L}\\p{N}]+", " ")
            .trim()
            .replaceAll(" +", " ");
    }

    private boolean containsPhrase(String text, String phrase) {
        String expression =
            "(?<![\\p{L}\\p{N}])" +
            Pattern.quote(normalize(phrase)) +
            "(?![\\p{L}\\p{N}])";

        return Pattern.compile(expression)
            .matcher(text)
            .find();
    }
}
