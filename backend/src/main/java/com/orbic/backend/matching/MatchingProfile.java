
package com.orbic.backend.matching;

import java.util.List;

public record MatchingProfile(
    List<String> preferredTitles,
    List<String> skills,
    List<String> preferredLocations
) {
    public static MatchingProfile defaultProfile() {
        return new MatchingProfile(
            List.of(
                "software developer",
                "software engineer",
                "backend developer",
                "frontend developer",
                "full stack developer",
                "full-stack developer",
                "web developer",
                "cybersecurity",
                "cyber security",
                "security analyst",
                "security engineer",
                "network engineer",
                "network technician",
                "network administrator",
                "it support"
            ),
            List.of(
                "java",
                "python",
                "javascript",
                "typescript",
                "react",
                "postgresql",
                "sql",
                "spring boot",
                "html",
                "css",
                "networking",
                "cybersecurity",
                "linux"
            ),
            List.of(
                "sweden",
                "stockholm",
                "gothenburg",
                "göteborg",
                "malmö",
                "norway",
                "oslo",
                "bergen",
                "trondheim",
                "remote",
                "worldwide",
                "europe"
            )
        );
    }
}
