package com.placementiq.service;

import com.placementiq.exception.InvalidInputException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rule-based skill analysis engine.
 *
 * Readiness score (0-100) = 70% weighted skill match
 *                         + 20% resume evidence
 *                         + 10% resume structure
 *
 * - Weighted skill match: each skill required by the job has a weight of 1.0, plus 0.5 for each
 *   extra time the job description mentions it (max +1.0). Score = weight of matched skills / total weight.
 * - Resume evidence: share of matched skills that are backed up in the resume, meaning the skill appears
 *   on 2+ lines or on a line that describes real work (built, developed, project, internship...).
 * - Resume structure: share of 4 expected sections found (education, projects, experience, skills).
 */
@Service
public class SkillAnalysisService implements ResumeEvaluator {

    static final double MATCH_WEIGHT = 0.70;
    static final double EVIDENCE_WEIGHT = 0.20;
    static final double STRUCTURE_WEIGHT = 0.10;

    /** Skill name -> regex that detects it (case-insensitive). Order is the display order. */
    private static final Map<String, Pattern> SKILLS = new LinkedHashMap<>();
    /** Skill name -> learning recommendation shown when the skill is missing. */
    private static final Map<String, String> LEARNING = new LinkedHashMap<>();

    private static void skill(String name, String regex, String advice) {
        SKILLS.put(name, Pattern.compile(regex, Pattern.CASE_INSENSITIVE));
        LEARNING.put(name, advice);
    }

    static {
        skill("Java", "\\bjava\\b",
                "Java: build a small console project with collections, OOP and exceptions, then move it to a Spring Boot API.");
        skill("Python", "\\bpython\\b",
                "Python: practise with pandas and a small automation or data-cleaning script, and put it on GitHub.");
        skill("SQL", "\\bsql\\b",
                "SQL: practise joins, GROUP BY and window functions on a sample database, and add queries to a project.");
        skill("React", "\\breact(?:\\.?js)?\\b",
                "React: build a small app with components, hooks and API calls, such as a task tracker.");
        skill("JavaScript", "(?<![\\w.])(?:javascript|js|es6)(?!\\w)",
                "JavaScript: learn ES6 features, async/await and DOM basics by building a small interactive page.");
        skill("TypeScript", "\\btypescript\\b",
                "TypeScript: convert one of your JavaScript projects to TypeScript to learn types and interfaces.");
        skill("Node.js", "\\bnode(?:\\.?js)?\\b",
                "Node.js: build a simple REST server with Express and connect it to a database.");
        skill("Spring Boot", "\\bspring[\\s-]*boot\\b",
                "Spring Boot: build a CRUD REST API with Spring Data JPA and MySQL, and document the endpoints.");
        skill("MySQL", "\\bmysql\\b",
                "MySQL: design a normalised schema for one of your projects and connect it from your backend.");
        skill("MongoDB", "\\bmongo(?:\\s*db)?\\b",
                "MongoDB: build a small app that stores documents and practise basic queries and indexes.");
        skill("HTML", "\\bhtml5?\\b",
                "HTML: practise semantic markup (header, main, section) by building a responsive page.");
        skill("CSS", "\\bcss3?\\b",
                "CSS: practise Flexbox, Grid and media queries by recreating a real website layout.");
        skill("Git", "\\bgit(?:hub|lab)?\\b",
                "Git: use branches and pull requests on a personal project and keep a clean commit history on GitHub.");
        skill("Docker", "\\bdocker\\b",
                "Docker: write a Dockerfile for one of your apps and run it with docker compose alongside a database.");
        skill("Kubernetes", "\\b(?:kubernetes|k8s)\\b",
                "Kubernetes: deploy a containerised app to a local cluster (minikube or kind) to learn pods and services.");
        skill("Machine Learning", "\\bmachine[\\s-]*learning\\b|\\bml\\b|\\bscikit-learn\\b|\\btensorflow\\b|\\bdeep[\\s-]*learning\\b",
                "Machine Learning: complete an end-to-end project (clean data, train, evaluate) with scikit-learn.");
        skill("Data Structures", "\\bdata[\\s-]*structures?\\b|\\bdsa\\b|\\balgorithms?\\b",
                "Data Structures: solve 2-3 problems a week on arrays, hashing, trees and graphs, and explain your approach out loud.");
        skill("REST APIs", "\\brest(?:ful)?[\\s-]*(?:apis?|services?|endpoints?)\\b|\\brestful\\b",
                "REST APIs: design endpoints with proper status codes and validation, and test them with Postman.");
        skill("AWS", "\\baws\\b|\\bamazon web services\\b",
                "AWS: deploy a small app using EC2 or Elastic Beanstalk and store files in S3 (free tier).");
    }

    /** Known role names, used when the job description has no explicit title line. */
    private static final List<String> KNOWN_ROLES = List.of(
            "machine learning engineer", "data scientist", "data analyst", "full stack developer",
            "full-stack developer", "backend developer", "frontend developer", "java developer",
            "python developer", "software engineer", "devops engineer", "web developer", "software developer");

    private static final Pattern TITLE_LINE = Pattern.compile(
            "(?im)^\\s*(?:job\\s*title|role|position)\\s*[:\\-]\\s*(.{3,60})$");
    private static final Pattern WORK_WORDS = Pattern.compile(
            "\\b(built|developed|implemented|designed|created|deployed|project|intern|internship|worked|used|using|led|optimi[sz]ed)\\b",
            Pattern.CASE_INSENSITIVE);

    private static final Map<String, Pattern> SECTIONS = new LinkedHashMap<>();

    static {
        SECTIONS.put("education", Pattern.compile("\\b(education|university|college|b\\.?tech|b\\.?e\\b|bachelor|degree)\\b", Pattern.CASE_INSENSITIVE));
        SECTIONS.put("projects", Pattern.compile("\\bprojects?\\b", Pattern.CASE_INSENSITIVE));
        SECTIONS.put("experience", Pattern.compile("\\b(experience|internship|intern|work history)\\b", Pattern.CASE_INSENSITIVE));
        SECTIONS.put("skills", Pattern.compile("\\b(skills|technologies|tech stack)\\b", Pattern.CASE_INSENSITIVE));
    }

    @Override
    public EvaluationResult evaluate(String resumeText, String jobDescription) {
        // 1 and 2: extract skills from both texts
        Map<String, Integer> required = countSkills(jobDescription);
        if (required.isEmpty()) {
            throw new InvalidInputException(
                    "No supported technical skills were found in the job description. "
                            + "Add skills such as Java, Python, SQL, React or Docker.");
        }
        Map<String, Integer> offered = countSkills(resumeText);

        // 3, 4 and 5: compare lists
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        double totalWeight = 0;
        double matchedWeight = 0;
        for (Map.Entry<String, Integer> entry : required.entrySet()) {
            double weight = 1.0 + 0.5 * Math.min(entry.getValue() - 1, 2);
            totalWeight += weight;
            if (offered.containsKey(entry.getKey())) {
                matched.add(entry.getKey());
                matchedWeight += weight;
            } else {
                missing.add(entry.getKey());
            }
        }

        double weightedMatch = matchedWeight / totalWeight * 100;
        double matchPercentage = round1((double) matched.size() / required.size() * 100);

        // 6: readiness score
        List<String> evidenced = new ArrayList<>();
        for (String skill : matched) {
            if (hasEvidence(skill, resumeText)) {
                evidenced.add(skill);
            }
        }
        double evidenceScore = matched.isEmpty() ? 0 : (double) evidenced.size() / matched.size() * 100;
        List<String> missingSections = findMissingSections(resumeText);
        double structureScore = (double) (SECTIONS.size() - missingSections.size()) / SECTIONS.size() * 100;

        double raw = MATCH_WEIGHT * weightedMatch + EVIDENCE_WEIGHT * evidenceScore + STRUCTURE_WEIGHT * structureScore;
        int score = (int) Math.max(0, Math.min(100, Math.round(raw)));

        return new EvaluationResult(
                detectRole(jobDescription),
                score,
                levelFor(score),
                matchPercentage,
                matched,
                missing,
                buildStrengths(matched, evidenced, offered, required),
                buildImprovements(missing, matched, evidenced, missingSections),
                buildRecommendations(missing, evidenced, matched));
    }

    public static String levelFor(int score) {
        if (score >= 80) return "Interview ready";
        if (score >= 60) return "Almost there";
        if (score >= 40) return "Building momentum";
        return "Early stage";
    }

    /** Returns each detected skill with the number of times it is mentioned. */
    private Map<String, Integer> countSkills(String text) {
        Map<String, Integer> found = new LinkedHashMap<>();
        for (Map.Entry<String, Pattern> entry : SKILLS.entrySet()) {
            Matcher m = entry.getValue().matcher(text);
            int count = 0;
            while (m.find()) {
                count++;
            }
            if (count > 0) {
                found.put(entry.getKey(), count);
            }
        }
        return found;
    }

    /** A skill has evidence if it appears on 2+ resume lines or on a line describing real work. */
    private boolean hasEvidence(String skill, String resumeText) {
        Pattern pattern = SKILLS.get(skill);
        int lines = 0;
        for (String line : resumeText.split("\\R")) {
            if (pattern.matcher(line).find()) {
                lines++;
                if (WORK_WORDS.matcher(line).find()) {
                    return true;
                }
            }
        }
        return lines >= 2;
    }

    private List<String> findMissingSections(String resumeText) {
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, Pattern> entry : SECTIONS.entrySet()) {
            if (!entry.getValue().matcher(resumeText).find()) {
                missing.add(entry.getKey());
            }
        }
        return missing;
    }

    private String detectRole(String jobDescription) {
        Matcher title = TITLE_LINE.matcher(jobDescription);
        if (title.find()) {
            return title.group(1).trim();
        }
        String lower = jobDescription.toLowerCase();
        for (String role : KNOWN_ROLES) {
            if (lower.contains(role)) {
                return toTitleCase(role);
            }
        }
        String firstLine = jobDescription.strip().split("\\R", 2)[0].trim();
        if (!firstLine.isEmpty() && firstLine.length() <= 60 && firstLine.split("\\s+").length <= 8) {
            return firstLine;
        }
        return "General Role";
    }

    private List<String> buildStrengths(List<String> matched, List<String> evidenced,
                                        Map<String, Integer> offered, Map<String, Integer> required) {
        List<String> strengths = new ArrayList<>();
        if (!evidenced.isEmpty()) {
            strengths.add("Your resume backs up " + String.join(", ", evidenced) + " with real work or repeated use.");
        }
        if (!matched.isEmpty()) {
            strengths.add("You already cover " + matched.size() + " of the " + required.size()
                    + " skills this role asks for.");
        }
        long extra = offered.keySet().stream().filter(s -> !required.containsKey(s)).count();
        if (extra > 0) {
            strengths.add("You list " + extra + " additional skill" + (extra == 1 ? "" : "s")
                    + " beyond this job description, which shows range.");
        }
        if (strengths.isEmpty()) {
            strengths.add("The job description is clear, so you now know exactly which skills to build first.");
        }
        return strengths;
    }

    private List<String> buildImprovements(List<String> missing, List<String> matched, List<String> evidenced,
                                           List<String> missingSections) {
        List<String> improvements = new ArrayList<>();
        if (!missing.isEmpty()) {
            improvements.add("Add or learn the missing skills: " + String.join(", ", missing) + ".");
        }
        List<String> unproven = new ArrayList<>(matched);
        unproven.removeAll(evidenced);
        if (!unproven.isEmpty()) {
            improvements.add("Show how you used " + String.join(", ", unproven)
                    + " in a project or internship. A skills list alone is weak evidence.");
        }
        if (!missingSections.isEmpty()) {
            improvements.add("Add a clear section for: " + String.join(", ", missingSections) + ".");
        }
        if (improvements.isEmpty()) {
            improvements.add("Your resume covers every required skill. Add measurable results (numbers, users, speed-ups) to stand out.");
        }
        return improvements;
    }

    /** Missing skills come first (job description order), then general advice. */
    private List<String> buildRecommendations(List<String> missing, List<String> evidenced, List<String> matched) {
        List<String> recs = new ArrayList<>();
        for (String skill : missing) {
            if (recs.size() == 5) break;
            recs.add(LEARNING.get(skill));
        }
        if (matched.size() > evidenced.size()) {
            recs.add("Build one project that uses " + String.join(", ", matched)
                    + " together and describe it with action verbs on your resume.");
        }
        if (recs.isEmpty()) {
            recs.add("Practise mock interviews on the skills in this job description and prepare one project story for each.");
        }
        return recs;
    }

    private static String toTitleCase(String text) {
        StringBuilder sb = new StringBuilder();
        for (String word : text.split(" ")) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
