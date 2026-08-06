package fr.smartcampus.shared.export;

/**
 * Guards exported cells against spreadsheet formula injection.
 *
 * Cells beginning with = + - @ or tab/CR are interpreted by spreadsheet
 * applications as formulas. Prefixing them with a single quote makes the
 * application treat the cell as plain text.
 */
public final class FormulaInjection {

    private static final char[] DANGEROUS_PREFIXES = {'=', '+', '-', '@', '\t', '\r'};

    private FormulaInjection() {
    }

    public static String sanitize(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        for (char c : DANGEROUS_PREFIXES) {
            if (value.charAt(0) == c) {
                return "'" + value;
            }
        }
        return value;
    }
}
