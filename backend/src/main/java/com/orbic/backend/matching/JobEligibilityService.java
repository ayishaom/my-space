
package com.orbic.backend.matching;

import com.orbic.backend.job.Job;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class JobEligibilityService {

    private static final List<String> RELEVANT_TITLES = List.of(
        "developer", "utvecklare", "utvikler",
        "systemutvecklare", "mjukvaruutvecklare",
        "javautvecklare", "frontendutvecklare",
        "backendutvecklare", "fullstackutvecklare",
        "webbutvecklare", "apputvecklare",
        "systemutvikler", "programvareutvikler",
        "javautvikler", "frontendutvikler",
        "backendutvikler", "fullstackutvikler",
        "software engineer", "software engineering",
        "programmer", "programmerare", "programmerer",
        "cybersecurity", "cyber security",
        "it security", "it-säkerhet", "it-sikkerhet",
        "security analyst", "security engineer",
        "network engineer", "network technician",
        "network administrator", "nätverkstekniker",
        "nettverkstekniker", "systemutveckling",
        "systemutvikling", "devops", "it support",
        "system administrator", "systemadministratör",
        "systemadministrator", "penetration tester",
        "soc analyst"
    );

    private static final List<String> SENIOR_TITLES = List.of(
        "senior", "sr.", "sr" ,"lead", "principal",
        "staff engineer", "director", "head of",
        "chief", "manager", "architect",
        "tech lead", "team lead", "expert",
        "seniorutvecklare", "seniorutvikler"
    );

    private static final List<String> ENTRY_LEVEL_TITLES = List.of(
        "intern", "internship", "junior",
        "graduate", "trainee", "entry level",
        "entry-level", "praktik", "praktikant",
        "nyexaminerad", "nyutexaminerad",
        "nyutdannet", "lärling"
    );

    private static final Pattern HIGH_EXPERIENCE =
        Pattern.compile(
            "\\b(?:[5-9]|[1-9][0-9]+)\\s*\\+?\\s*" +
            "(?:(?:years?|yrs?)\\s+" +
            "(?:of\\s+)?(?:(?:professional|relevant|" +
            "commercial|work|working|practical)\\s+)*" +
            "experience|(?:\u00e5rs?)\\s+" +
            "(?:(?:relevant|professionell|praktisk)\\s+)*" +
            "erfarenhet|(?:\u00e5rs?)\\s+erfaring)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
        );

    private static final Pattern SENIOR_ROLE_DESCRIPTION =
        Pattern.compile(
            "\\b(?:looking\\s+for|hiring|seeking|" +
            "recruiting|searching\\s+for)\\s+" +
            "(?:(?:a|an|our|next|experienced)\\s+){0,4}" +
            "(?:senior|sr\\.?|lead|principal|staff)\\s+" +
            "(?:(?:mobile|frontend|front-end|backend|back-end|" +
            "fullstack|full-stack|software|web|app|application|" +
            "java|python|embedded)\\s+){0,3}" +
            "(?:developer|engineer|architect)s?\\b",
            Pattern.CASE_INSENSITIVE
        );

    public boolean isEligible(Job job) {
        if (job == null || !job.isActive()) {
            return false;
        }

        // Reject expired vacancies using Sweden's calendar date.
        java.time.LocalDate today = java.time.LocalDate.now(
            java.time.ZoneId.of("Europe/Stockholm")
        );

        if (job.getApplicationDeadline() != null
            && job.getApplicationDeadline().isBefore(today)) {
            return false;
        }

        String title = normalize(job.getTitle());
        String description = normalize(job.getDescription());
        String location = normalize(job.getLocation());

        if (title.isBlank()) {
            return false;
        }

        // Reject senior-level titles.
        if (containsAny(title, SENIOR_TITLES)) {
            return false;
        }
        
        // Reject descriptions explicitly advertising senior roles.
        if (SENIOR_ROLE_DESCRIPTION.matcher(description).find()){
            return false;
        }

        // Accept only relevant technical career fields.
        if (!containsAny(title, RELEVANT_TITLES)) {
            return false;
        }

        // Reject roles explicitly requiring substantial experience.
        if (HIGH_EXPERIENCE.matcher(description).find()) {
            return false;
        }

        // Reject known incompatible locations.
        // A plain "Remote" label is not sufficient evidence
        // that the job accepts applicants in Sweden or Norway.
        boolean swedenOrNorway = containsAny(
            location,
            List.of(
                "sweden", "sverige", "stockholm",
                "gothenburg", "göteborg", "malmö",
                "uppsala", "lund", "linköping",
                "norway", "norge", "oslo",
                "bergen", "trondheim", "stavanger"
            )
        );

        boolean europeWide = containsAny(
            location,
            List.of(
                "europe", "eu", "eea", "emea",
                "european union"
            )
        );

        if (!swedenOrNorway && !europeWide) {
            return false;
        }

        // Entry-level titles are strongly preferred, but
        // unspecified-level roles can also qualify.
        // The matching engine will rank them accordingly.
        return true;
    }

    private String normalize(String value) {
        return value == null
            ? ""
            : value.toLowerCase(Locale.ROOT).trim();
    }

    private boolean containsAny(
        String text,
        List<String> phrases
    ) {
        return phrases.stream()
            .anyMatch(phrase -> containsPhrase(text, phrase));
    }

    private boolean containsPhrase(
        String text,
        String phrase
    ) {
        String regex =
            "(?<![\\p{L}\\p{N}])" +
            Pattern.quote(phrase) +
            "(?![\\p{L}\\p{N}])";

        return Pattern.compile(regex)
            .matcher(text)
            .find();
    }
}
