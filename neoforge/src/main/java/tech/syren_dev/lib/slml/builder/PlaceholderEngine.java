package tech.syren_dev.lib.slml.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Template engine for SLML placeholder expressions.
 *
 * <p>Supported features:
 * <ul>
 *   <li>Simple placeholders: {@code {{key}}}</li>
 *   <li>Dot-path placeholders: {@code {{.KEY}}}, {@code {{.KEY.0}}}</li>
 *   <li>Conditionals: {@code {{if 1 == 1}}A{{else}}B{{end}}</li>
 *   <li>Pipes/filters: {@code {{.KEY | replace '-' '_'}}}</li>
 * </ul>
 */
public final class PlaceholderEngine {
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{([^{}]+)}}");

    /**
     * Utility holder; not meant to be instantiated.
     */
    private PlaceholderEngine() {
    }

    /**
     * Renders a template string using the provided runtime values.
     *
     * @param template source text that may contain placeholder expressions
     * @param context runtime values used for placeholder resolution
     * @return rendered string with all supported expressions evaluated
     */
    public static String render(String template, Map<String, ?> context) {
        if (template == null || template.indexOf("{{") < 0) {
            return template;
        }

        String withConditionals = renderConditionals(template, context);
        return renderInline(withConditionals, context);
    }

    /**
     * Evaluates a boolean-like conditional expression using placeholder context values.
     *
     * <p>Supported operators: {@code ==}, {@code !=}, {@code >}, {@code <}, {@code >=}, {@code <=}.
     * Bare expressions are evaluated using truthiness rules.
     *
     * @param condition conditional expression text
     * @param context runtime value map
     * @return {@code true} when the expression evaluates to truthy
     */
    public static boolean evaluateConditionExpression(String condition, Map<String, ?> context) {
        if (condition == null || condition.isBlank()) {
            return false;
        }
        return evaluateCondition(condition.trim(), context);
    }

    /**
     * Resolves a placeholder path value from context.
     *
     * @param path path token such as {@code .KEY} or {@code .KEY.0}
     * @param context runtime value map
     * @return resolved value object, or {@code null} if any segment cannot be resolved
     */
    public static Object resolvePath(String path, Map<String, ?> context) {
        if (path == null || path.isBlank() || context == null) {
            return null;
        }

        String normalized = path.startsWith(".") ? path.substring(1) : path;
        if (normalized.isBlank()) {
            return null;
        }

        String[] parts = normalized.split("\\.");
        Object current = context;

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            current = resolveSegment(current, part);
            if (current == null) {
                return null;
            }
        }

        return unwrapJson(current);
    }

    private static String renderConditionals(String input, Map<String, ?> context) {
        String result = input;
        int searchFrom = 0;

        while (true) {
            int ifStart = result.indexOf("{{if", searchFrom);
            if (ifStart < 0) {
                return result;
            }

            int condClose = result.indexOf("}}", ifStart);
            if (condClose < 0) {
                return result;
            }

            String header = result.substring(ifStart + 2, condClose).trim();
            if (!header.startsWith("if ")) {
                searchFrom = condClose + 2;
                continue;
            }

            String condition = header.substring(3).trim();
            BlockMatch block = findConditionalBlock(result, condClose + 2);
            if (block == null) {
                return result;
            }

            String trueBranch = result.substring(condClose + 2, block.elseStart >= 0 ? block.elseStart : block.endStart);
            String falseBranch = block.elseStart >= 0 ? result.substring(block.elseEnd, block.endStart) : "";

            boolean passes = evaluateCondition(condition, context);
            String branch = passes ? trueBranch : falseBranch;
            String renderedBranch = render(branch, context);

            result = result.substring(0, ifStart) + renderedBranch + result.substring(block.endEnd);
            searchFrom = ifStart + renderedBranch.length();
        }
    }

    private static String renderInline(String input, Map<String, ?> context) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(input);
        StringBuffer out = new StringBuffer();

        while (matcher.find()) {
            String expr = matcher.group(1).trim();
            String replacement;

            if (expr.equals("else") || expr.equals("end") || expr.startsWith("if ")) {
                replacement = matcher.group(0);
            } else {
                replacement = evaluateExpression(expr, context);
            }

            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(out);
        return out.toString();
    }

    private static String evaluateExpression(String expr, Map<String, ?> context) {
        List<String> stages = splitPipeline(expr);
        Object value = resolveToken(stages.get(0).trim(), context);

        for (int i = 1; i < stages.size(); i++) {
            value = applyFilter(value, stages.get(i).trim(), context);
        }

        return value == null ? "" : String.valueOf(value);
    }

    private static Object applyFilter(Object value, String filterStage, Map<String, ?> context) {
        if (filterStage.isEmpty()) {
            return value;
        }

        List<String> tokens = splitTokens(filterStage);
        if (tokens.isEmpty()) {
            return value;
        }

        String filter = tokens.get(0);
        if ("replace".equals(filter) && tokens.size() >= 3) {
            String from = String.valueOf(resolveToken(tokens.get(1), context));
            String to = String.valueOf(resolveToken(tokens.get(2), context));
            String base = value == null ? "" : String.valueOf(value);
            return base.replace(from, to);
        }

        return value;
    }

    private static boolean evaluateCondition(String condition, Map<String, ?> context) {
        String[] ops = {"==", "!=", ">=", "<=", ">", "<"};
        for (String op : ops) {
            int idx = indexOfOperator(condition, op);
            if (idx >= 0) {
                Object left = resolveToken(condition.substring(0, idx).trim(), context);
                Object right = resolveToken(condition.substring(idx + op.length()).trim(), context);
                return compare(left, right, op);
            }
        }

        Object value = resolveToken(condition.trim(), context);
        return isTruthy(value);
    }

    private static int indexOfOperator(String input, String op) {
        boolean inSingle = false;
        boolean inDouble = false;

        for (int i = 0; i <= input.length() - op.length(); i++) {
            char c = input.charAt(i);
            if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
            } else if (c == '"' && !inSingle) {
                inDouble = !inDouble;
            }

            if (!inSingle && !inDouble && input.startsWith(op, i)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean compare(Object left, Object right, String op) {
        if ("==".equals(op)) {
            return String.valueOf(left).equals(String.valueOf(right));
        }
        if ("!=".equals(op)) {
            return !String.valueOf(left).equals(String.valueOf(right));
        }

        Double l = asDouble(left);
        Double r = asDouble(right);
        if (l == null || r == null) {
            return false;
        }

        return switch (op) {
            case ">" -> l > r;
            case "<" -> l < r;
            case ">=" -> l >= r;
            case "<=" -> l <= r;
            default -> false;
        };
    }

    private static Double asDouble(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static boolean isTruthy(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof Boolean b) {
            return b;
        }
        if (value instanceof Number n) {
            return n.doubleValue() != 0;
        }
        String text = String.valueOf(value).trim();
        return !text.isEmpty() && !"false".equalsIgnoreCase(text) && !"0".equals(text);
    }

    private static Object resolveToken(String token, Map<String, ?> context) {
        if (token == null || token.isEmpty()) {
            return "";
        }

        if ((token.startsWith("\"") && token.endsWith("\"")) || (token.startsWith("'") && token.endsWith("'"))) {
            return token.substring(1, token.length() - 1);
        }

        if (token.startsWith(".")) {
            return resolvePath(token, context);
        }

        if ("true".equalsIgnoreCase(token)) {
            return true;
        }
        if ("false".equalsIgnoreCase(token)) {
            return false;
        }

        try {
            if (token.contains(".")) {
                return Double.parseDouble(token);
            }
            return Long.parseLong(token);
        } catch (NumberFormatException ignored) {
        }

        if (context != null && context.containsKey(token)) {
            return unwrapJson(context.get(token));
        }

        return "";
    }

    private static Object resolveSegment(Object current, String segment) {
        Object unwrapped = unwrapJson(current);

        if (unwrapped instanceof Map<?, ?> map) {
            return map.get(segment);
        }

        if (unwrapped instanceof List<?> list) {
            Integer index = parseIndex(segment);
            if (index == null || index < 0 || index >= list.size()) {
                return null;
            }
            return list.get(index);
        }

        if (unwrapped instanceof JsonObject object) {
            JsonElement value = object.get(segment);
            return value == null ? null : value;
        }

        if (unwrapped instanceof JsonArray array) {
            Integer index = parseIndex(segment);
            if (index == null || index < 0 || index >= array.size()) {
                return null;
            }
            return array.get(index);
        }

        return null;
    }

    private static Integer parseIndex(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Object unwrapJson(Object value) {
        if (!(value instanceof JsonElement element)) {
            return value;
        }

        if (element.isJsonNull()) {
            return null;
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                return primitive.getAsBoolean();
            }
            if (primitive.isNumber()) {
                return primitive.getAsNumber();
            }
            return primitive.getAsString();
        }
        return element;
    }

    private static List<String> splitPipeline(String expression) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingle = false;
        boolean inDouble = false;

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
            } else if (c == '"' && !inSingle) {
                inDouble = !inDouble;
            }

            if (c == '|' && !inSingle && !inDouble) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        parts.add(current.toString());
        return parts;
    }

    private static List<String> splitTokens(String value) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingle = false;
        boolean inDouble = false;

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
            } else if (c == '"' && !inSingle) {
                inDouble = !inDouble;
            }

            if (Character.isWhitespace(c) && !inSingle && !inDouble) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }

        if (current.length() > 0) {
            tokens.add(current.toString());
        }

        return tokens;
    }

    private record BlockMatch(int elseStart, int elseEnd, int endStart, int endEnd) {
    }

    private static BlockMatch findConditionalBlock(String input, int start) {
        int depth = 1;
        int elseStart = -1;
        int elseEnd = -1;
        int scan = start;

        while (scan < input.length()) {
            int tokenStart = input.indexOf("{{", scan);
            if (tokenStart < 0) {
                return null;
            }
            int tokenEnd = input.indexOf("}}", tokenStart);
            if (tokenEnd < 0) {
                return null;
            }

            String token = input.substring(tokenStart + 2, tokenEnd).trim();
            if (token.startsWith("if ")) {
                depth++;
            } else if (token.equals("end")) {
                depth--;
                if (depth == 0) {
                    return new BlockMatch(elseStart, elseEnd, tokenStart, tokenEnd + 2);
                }
            } else if (token.equals("else") && depth == 1) {
                elseStart = tokenStart;
                elseEnd = tokenEnd + 2;
            }

            scan = tokenEnd + 2;
        }

        return null;
    }
}
