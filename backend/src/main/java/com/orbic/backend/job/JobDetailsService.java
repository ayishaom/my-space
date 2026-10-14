
package com.orbic.backend.job;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class JobDetailsService {

    private static final List<String> SKILLS = List.of(
        "Java",
        "Python",
        "JavaScript",
        "TypeScript",
        "React",
        "Angular",
        "Vue",
        "Spring Boot",
        "SQL",
        "PostgreSQL",
        "Docker",
        "Kubernetes",
        "Git",
        "Linux",
        "HTML",
        "CSS",
        "C++",
        "C#",
        "AWS",
        "Azure",
        "Networking",
        "Cybersecurity"
    );

    public List<String> extractSkills(String description) {
        List<String> found = new ArrayList<>();

        if (description == null || description.isBlank()) {
            return found;
        }

        String text = description.toLowerCase(Locale.ROOT);

        for (String skill : SKILLS) {
            if (containsPhrase(text, skill.toLowerCase(Locale.ROOT))) {
                found.add(skill);
            }
        }

        return found;
    }

    public ExperienceLevel determineExperienceLevel(
        String title,
        JobType type
    ) {
        String value = title == null
            ? ""
            : title.toLowerCase(Locale.ROOT);

        if (type == JobType.INTERNSHIP
            || value.contains("internship")
            || value.contains("praktik")) {
            return ExperienceLevel.INTERNSHIP;
        }

        if (type == JobType.GRADUATE
            || value.contains("graduate")
            || value.contains("trainee")
            || value.contains("nyexaminerad")) {
            return ExperienceLevel.GRADUATE;
        }

        if (value.contains("junior")
            || value.contains("entry-level")
            || value.contains("entry level")) {
            return ExperienceLevel.JUNIOR;
        }

        return ExperienceLevel.UNSPECIFIED;
    }

    public WorkArrangement determineWorkArrangement(
        String title,
        String location,
        String description,
        String source
    ) {
        String combined = (
            safe(title) + " " +
            safe(location) + " " +
            safe(description)
        ).toLowerCase(Locale.ROOT);

        if (combined.contains("hybrid")
            || combined.contains("hybridarbete")
            || combined.contains("hybrid work")) {
            return WorkArrangement.HYBRID;
        }

        if (combined.contains("remote")
            || combined.contains("distansarbete")
            || combined.contains("work from home")) {
            return WorkArrangement.REMOTE;
        }

        if ("Remotive".equalsIgnoreCase(source)) {
            return WorkArrangement.REMOTE;
        }

        // An office location does not necessarily prove
        // the role is on-site.
        return WorkArrangement.UNKNOWN;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private boolean containsPhrase(String text, String phrase) {
        String regex =
            "(?<![\\p{L}\\p{N}])" +
            Pattern.quote(phrase) +
            "(?![\\p{L}\\p{N}])";

        return Pattern.compile(regex).matcher(text).find();
    }
}
