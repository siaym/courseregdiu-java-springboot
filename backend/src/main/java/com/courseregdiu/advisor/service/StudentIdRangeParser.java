package com.courseregdiu.advisor.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses DIU student ID range expressions such as:
 * - "262-15-001 to 262-15-066"
 * - "262-15-001-262-15-066" (compact)
 * - "242-15-001 - 242-15-030, 242-15-050 - 242-15-063 & 242-15-099"
 * - "0242310005101001 to 0242310005101066" (unhyphenated numeric IDs)
 * - "All" / "All students" (batch-scoped)
 */
@Component
public class StudentIdRangeParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern COMPACT_HYPHEN_RANGE = Pattern.compile(
            "^(\\d{2,4}-\\d{1,4}-\\d{1,6})-(\\d{2,4}-\\d{1,4}-\\d{1,6})$"
    );
    private static final Pattern EXPLICIT_RANGE = Pattern.compile(
            "^([0-9-]+?)\\s+(?:to|-)\\s+([0-9-]+)$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern TO_RANGE = Pattern.compile(
            "^([0-9-]+?)\\s*to\\s*([0-9-]+)$",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern VALID_ID_PATTERN = Pattern.compile("^(\\d{2,4}-\\d{1,4}-\\d{1,6}|\\d{8,20})$");

    public record RangeSegment(
            String prefix,
            long startNum,
            long endNum,
            int suffixWidth,
            boolean hyphenated
    ) {
        public boolean matches(String studentId) {
            if (studentId == null || studentId.isBlank()) {
                return false;
            }
            String trimmed = studentId.trim();
            if (hyphenated) {
                if (prefix == null || !trimmed.startsWith(prefix)) {
                    return false;
                }
                String suffixStr = trimmed.substring(prefix.length());
                if (suffixWidth > 0 && suffixStr.length() != suffixWidth) {
                    return false;
                }
                try {
                    long val = Long.parseLong(suffixStr);
                    return val >= startNum && val <= endNum;
                } catch (NumberFormatException ignored) {
                    return false;
                }
            } else {
                if (!trimmed.matches("^\\d{8,20}$")) {
                    return false;
                }
                if (suffixWidth > 0 && trimmed.length() != suffixWidth) {
                    return false;
                }
                try {
                    long val = Long.parseLong(trimmed);
                    return val >= startNum && val <= endNum;
                } catch (NumberFormatException ignored) {
                    return false;
                }
            }
        }

        public boolean overlaps(RangeSegment other) {
            if (this.hyphenated != other.hyphenated) {
                return false;
            }
            if (this.hyphenated && (this.prefix == null || !this.prefix.equals(other.prefix))) {
                return false;
            }
            return this.startNum <= other.endNum && other.startNum <= this.endNum;
        }
    }

    public record ParsedRange(
            boolean allInBatch,
            String prefix,
            Integer startSuffix,
            Integer endSuffix,
            List<RangeSegment> segments,
            String individualIds,
            List<String> errors
    ) {
        public String segmentsJson() {
            if (segments == null || segments.isEmpty()) {
                return null;
            }
            try {
                return MAPPER.writeValueAsString(segments);
            } catch (JsonProcessingException e) {
                return null;
            }
        }
    }

    public static List<RangeSegment> deserializeSegments(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return MAPPER.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    public ParsedRange parse(String rawExpression) {
        if (rawExpression == null || rawExpression.isBlank()) {
            return new ParsedRange(false, null, null, null, List.of(), null,
                    List.of("Student ID range expression is required."));
        }
        String normalized = rawExpression
                .replace('\u2013', '-')
                .replace('\u2014', '-')
                .trim();

        if ("all".equalsIgnoreCase(normalized) || "all students".equalsIgnoreCase(normalized)) {
            return new ParsedRange(true, null, null, null, List.of(), null, List.of());
        }

        String[] tokens = normalized.split("[,;&\\n]+");
        List<RangeSegment> segments = new ArrayList<>();
        List<String> individualIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (String rawToken : tokens) {
            String token = rawToken.trim().replaceAll("\\s*-\\s*", "-");
            String cleanToken = rawToken.trim();
            if (cleanToken.isEmpty()) continue;

            Matcher matcher = EXPLICIT_RANGE.matcher(cleanToken);
            if (!matcher.matches()) {
                matcher = TO_RANGE.matcher(cleanToken);
            }
            if (!matcher.matches()) {
                matcher = COMPACT_HYPHEN_RANGE.matcher(token);
            }

            if (matcher.matches()) {
                String startId = matcher.group(1).trim();
                String endId = matcher.group(2).trim();
                if (!VALID_ID_PATTERN.matcher(startId).matches() || !VALID_ID_PATTERN.matcher(endId).matches()) {
                    errors.add("Invalid student ID format in range: " + rawToken.trim());
                    continue;
                }
                int dashIdxStart = startId.lastIndexOf('-');
                int dashIdxEnd = endId.lastIndexOf('-');
                if (dashIdxStart > 0 && dashIdxEnd > 0) {
                    String p1 = startId.substring(0, dashIdxStart + 1);
                    String p2 = endId.substring(0, dashIdxEnd + 1);
                    if (!p1.equals(p2)) {
                        errors.add("Mismatched ID prefixes in range: " + rawToken.trim());
                        continue;
                    }
                    String s1Str = startId.substring(dashIdxStart + 1);
                    String s2Str = endId.substring(dashIdxEnd + 1);
                    if (s1Str.length() != s2Str.length()) {
                        errors.add("Inconsistent zero-padded suffix width in range: " + rawToken.trim());
                        continue;
                    }
                    long s1 = Long.parseLong(s1Str);
                    long s2 = Long.parseLong(s2Str);
                    if (s1 > s2) {
                        errors.add("Reversed student ID range: " + rawToken.trim());
                        continue;
                    }
                    segments.add(new RangeSegment(p1, s1, s2, s1Str.length(), true));
                } else if (dashIdxStart < 0 && dashIdxEnd < 0) {
                    if (startId.length() != endId.length()) {
                        errors.add("Inconsistent numeric ID width in range: " + rawToken.trim());
                        continue;
                    }
                    long s1 = Long.parseLong(startId);
                    long s2 = Long.parseLong(endId);
                    if (s1 > s2) {
                        errors.add("Reversed student ID range: " + rawToken.trim());
                        continue;
                    }
                    segments.add(new RangeSegment(null, s1, s2, startId.length(), false));
                } else {
                    errors.add("Mixed hyphenated and unhyphenated IDs in range: " + rawToken.trim());
                }
            } else {
                String single = rawToken.trim().replaceAll("\\s+", "");
                if (VALID_ID_PATTERN.matcher(single).matches()) {
                    individualIds.add(single);
                } else {
                    errors.add("Unrecognized student ID token: " + rawToken.trim());
                }
            }
        }

        RangeSegment first = segments.isEmpty() ? null : segments.get(0);
        return new ParsedRange(
                false,
                first != null ? first.prefix() : null,
                first != null && first.hyphenated() ? (int) first.startNum() : null,
                first != null && first.hyphenated() ? (int) first.endNum() : null,
                segments,
                individualIds.isEmpty() ? null : String.join(",", individualIds),
                errors
        );
    }

    public boolean doRulesOverlap(ParsedRange a, ParsedRange b) {
        if (a.allInBatch() || b.allInBatch()) {
            return true;
        }
        for (RangeSegment segA : a.segments()) {
            for (RangeSegment segB : b.segments()) {
                if (segA.overlaps(segB)) {
                    return true;
                }
            }
            if (b.individualIds() != null) {
                for (String idB : b.individualIds().split(",")) {
                    if (segA.matches(idB.trim())) {
                        return true;
                    }
                }
            }
        }
        if (a.individualIds() != null) {
            for (String idA : a.individualIds().split(",")) {
                for (RangeSegment segB : b.segments()) {
                    if (segB.matches(idA.trim())) {
                        return true;
                    }
                }
                if (b.individualIds() != null) {
                    for (String idB : b.individualIds().split(",")) {
                        if (idA.trim().equalsIgnoreCase(idB.trim())) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
