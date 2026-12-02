package healthtech.appointments;

import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Map;

/** Small JSON decoder for the dependency-free HTTP example. */
final class Json {
    private final String input;
    private int position;

    private Json(String input) { this.input = input; }

    static Object decode(String input) {
        Json parser = new Json(input);
        Object value = parser.value();
        parser.space();
        if (parser.position != input.length()) throw parser.invalid();
        return value;
    }

    private Object value() {
        space();
        if (position == input.length()) throw invalid();
        char c = input.charAt(position);
        if (c == '"') return string();
        if (c == '{') {
            position++;
            Map<String, Object> object = new LinkedHashMap<>();
            if (take('}')) return object;
            do {
                space();
                String key = string();
                if (!take(':')) throw invalid();
                object.put(key, value());
            } while (take(','));
            if (!take('}')) throw invalid();
            return object;
        }
        if (c == '[') {
            position++;
            ArrayList<Object> array = new ArrayList<>();
            if (take(']')) return array;
            do { array.add(value()); } while (take(','));
            if (!take(']')) throw invalid();
            return array;
        }
        for (String literal : new String[]{"true", "false", "null"}) {
            if (input.startsWith(literal, position)) {
                position += literal.length();
                return literal.equals("null") ? null : Boolean.valueOf(literal);
            }
        }
        java.util.regex.Matcher number = java.util.regex.Pattern
            .compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?")
            .matcher(input).region(position, input.length());
        if (!number.lookingAt()) throw invalid();
        position = number.end();
        return new java.math.BigDecimal(number.group());
    }

    private String string() {
        if (position >= input.length() || input.charAt(position++) != '"') throw invalid();
        StringBuilder result = new StringBuilder();
        while (position < input.length()) {
            char c = input.charAt(position++);
            if (c == '"') return result.toString();
            if (c < 0x20) throw invalid();
            if (c == '\\') {
                if (position == input.length()) throw invalid();
                c = input.charAt(position++);
                switch (c) {
                    case '"', '\\', '/' -> result.append(c);
                    case 'b' -> result.append('\b');
                    case 'f' -> result.append('\f');
                    case 'n' -> result.append('\n');
                    case 'r' -> result.append('\r');
                    case 't' -> result.append('\t');
                    case 'u' -> {
                        if (position + 4 > input.length()) throw invalid();
                        int code = 0;
                        for (int i = 0; i < 4; i++) {
                            int digit = Character.digit(input.charAt(position++), 16);
                            if (digit < 0) throw invalid();
                            code = code * 16 + digit;
                        }
                        result.append((char) code);
                    }
                    default -> throw invalid();
                }
            } else result.append(c);
        }
        throw invalid();
    }

    private void space() {
        while (position < input.length() && " \t\r\n".indexOf(input.charAt(position)) >= 0) position++;
    }

    private boolean take(char expected) {
        space();
        if (position < input.length() && input.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private IllegalStateException invalid() {
        return new IllegalStateException("Infrai returned invalid JSON at position " + position);
    }
}
