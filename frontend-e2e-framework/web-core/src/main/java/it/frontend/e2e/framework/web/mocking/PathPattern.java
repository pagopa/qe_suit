package it.frontend.e2e.framework.web.mocking;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/** A normalized raw HTTP path, with optional finite or unconstrained single-segment variables. */
public final class PathPattern {
    private static final Pattern VARIABLE = Pattern.compile("\\{([^{}]+)}");
    private final String template;
    private final List<Segment> segments;

    private PathPattern(String template, List<Segment> segments) {
        this.template = template;
        this.segments = List.copyOf(segments);
    }

    public static PathPattern exact(String path) {
        MockConfiguration.validatePath(path);
        return new PathPattern(path, split(path).stream().map(s -> new Segment(Set.of(s))).toList());
    }

    /** Values are already RFC 3986 encoded path segments, not full paths or regexes. */
    public static PathPattern template(String template, Map<String, ? extends Collection<String>> values) {
        Objects.requireNonNull(template);
        Objects.requireNonNull(values);
        if (!template.startsWith("/") || template.startsWith("//")) {
            throw new IllegalArgumentException("Expected an absolute path template");
        }
        var names = new HashSet<String>();
        var segments = new ArrayList<Segment>();
        var example = new ArrayList<String>();
        for (String part : split(template)) {
            var matcher = VARIABLE.matcher(part);
            if (matcher.matches()) {
                String name = matcher.group(1);
                if (!names.add(name)) throw new IllegalArgumentException("Repeated path parameter: " + name);
                if (!values.containsKey(name)) {
                    segments.add(new Segment(Set.of())); // wildcard, exactly one non-empty segment
                } else {
                    Collection<String> candidates = Objects.requireNonNull(values.get(name));
                    if (candidates.isEmpty()) throw new IllegalArgumentException("Empty path parameter values: " + name);
                    candidates.forEach(PathPattern::validateValue);
                    segments.add(new Segment(Set.copyOf(candidates)));
                }
                example.add("parameter");
            } else {
                if (part.indexOf('{') >= 0 || part.indexOf('}') >= 0) {
                    throw new IllegalArgumentException("Path parameters must occupy a complete segment");
                }
                segments.add(new Segment(Set.of(part)));
                example.add(part);
            }
        }
        if (!names.containsAll(values.keySet())) throw new IllegalArgumentException("Unknown path parameter");
        MockConfiguration.validatePath("/" + String.join("/", example));
        return new PathPattern(template, segments);
    }

    public String template() { return template; }

    private static List<String> split(String path) {
        return List.of(path.substring(1).split("/", -1));
    }

    private static void validateValue(String value) {
        if (value == null || value.isEmpty() || value.indexOf('/') >= 0) {
            throw new IllegalArgumentException("Path parameter must be one non-empty encoded segment");
        }
        MockConfiguration.validatePath("/" + value);
        // Browsers also normalize percent-encoded dot segments.
        String dots = value.replaceAll("(?i)%2e", ".");
        if (dots.equals(".") || dots.equals("..")) throw new IllegalArgumentException("Dot path segment is not supported");
    }

    public boolean matches(String rawPath) {
        if (rawPath == null || !rawPath.startsWith("/")) return false;
        List<String> parts = split(rawPath);
        if (parts.size() != segments.size()) return false;
        for (int i = 0; i < parts.size(); i++) {
            if (!segments.get(i).matches(parts.get(i))) return false;
        }
        return true;
    }

    /** True when at least one raw path could satisfy both patterns. No expansion of value lists. */
    public boolean overlaps(PathPattern other) {
        if (segments.size() != other.segments.size()) return false;
        for (int i = 0; i < segments.size(); i++) {
            if (!segments.get(i).overlaps(other.segments.get(i))) return false;
        }
        return true;
    }

    /** True when every path represented by other is represented by this pattern. */
    public boolean covers(PathPattern other) {
        if (segments.size() != other.segments.size()) return false;
        for (int i = 0; i < segments.size(); i++) {
            if (!segments.get(i).covers(other.segments.get(i))) return false;
        }
        return true;
    }

    @Override public boolean equals(Object other) {
        return other instanceof PathPattern p && segments.equals(p.segments);
    }

    @Override public int hashCode() { return segments.hashCode(); }

    private record Segment(Set<String> values) {
        boolean wildcard() { return values.isEmpty(); }
        boolean matches(String candidate) { return wildcard() ? !candidate.isEmpty() : values.contains(candidate); }
        boolean overlaps(Segment other) {
            if (wildcard()) return other.wildcard() || other.values.stream().anyMatch(this::matches);
            return values.stream().anyMatch(other::matches);
        }
        boolean covers(Segment other) {
            if (wildcard()) return other.wildcard() || other.values.stream().allMatch(this::matches);
            return !other.wildcard() && values.containsAll(other.values);
        }
    }
}
