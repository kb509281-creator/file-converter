package com.example.converter.utils;

/** Turns arbitrary keys (JSON keys, CSV headers) into valid XML element names. */
public final class XmlNames {

    private XmlNames() {
    }

    /**
     * Replaces characters that are not allowed in XML names with an underscore.
     * A name must start with a letter or an underscore, so "_" is added when needed.
     */
    public static String sanitize(String name) {
        if (name == null || name.isEmpty()) {
            return "_";
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < name.length(); ) {
            int codePoint = name.codePointAt(i);
            i += Character.charCount(codePoint);
            boolean allowed = Character.isLetterOrDigit(codePoint)
                    || codePoint == '_' || codePoint == '-' || codePoint == '.';
            result.appendCodePoint(allowed ? codePoint : '_');
        }
        int first = result.codePointAt(0);
        if (!Character.isLetter(first) && first != '_') {
            result.insert(0, '_');
        }
        return result.toString();
    }
}
