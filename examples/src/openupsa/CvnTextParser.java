package openupsa;

import java.util.HashMap;
import java.util.Map;

/**
 * Reads the text of a CVN (the standard Spanish academic CV) and keeps the public profile fields.
 *
 * It starts from plain text: in the original application, Apache PDFBox extracted it from the PDF.
 */
public final class CvnTextParser {

    private static final String FIRST_NAME = "Nombre:";
    private static final String LAST_NAME = "Apellidos:";
    private static final String EMAIL = "Correo electrónico:";
    private static final String ORCID = "ORCID:";
    private static final String SCOPUS_ID = "ScopusID:";
    private static final String RESEARCHER_ID = "ResearcherID:";

    private static final String[] LABELS =
            {FIRST_NAME, LAST_NAME, EMAIL, ORCID, SCOPUS_ID, RESEARCHER_ID};

    public Researcher parse(String text) {
        Map<String, String> fields = new HashMap<>();
        for (String rawLine : text.split("\\R")) {
            String line = rawLine.strip();
            for (String label : LABELS) {
                if (line.startsWith(label)) {
                    // Personal details come first in a CVN, so the first match wins.
                    fields.putIfAbsent(label, line.substring(label.length()).strip());
                }
            }
        }
        return new Researcher(
                required(fields, FIRST_NAME),
                required(fields, LAST_NAME),
                fields.getOrDefault(EMAIL, ""),
                fields.getOrDefault(ORCID, ""),
                fields.getOrDefault(SCOPUS_ID, ""),
                fields.getOrDefault(RESEARCHER_ID, ""));
    }

    private static String required(Map<String, String> fields, String label) {
        String value = fields.getOrDefault(label, "");
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Missing field in CVN: " + label);
        }
        return value;
    }
}
