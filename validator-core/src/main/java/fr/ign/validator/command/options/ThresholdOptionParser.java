package fr.ign.validator.command.options;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.cli.ParseException;

/**
 * Parsing of the options made of a warning group and an error group of
 * thresholds, ex : <code>"[[a,b,c], [a,b,c]]"</code> (--complexity-tolerance,
 * --min-size-tolerance).
 *
 * Only finite numbers are accepted (<code>NaN</code> and
 * <code>Infinity</code> are rejected). A negative threshold disables the
 * control (convention : -1).
 */
final class ThresholdOptionParser {

    private static final Pattern REGEX_GROUPS = Pattern.compile(
        "^\\s*\\[\\s*\\[([^\\[\\]]*)]\\s*,\\s*\\[([^\\[\\]]*)]\\s*]\\s*$"
    );

    private ThresholdOptionParser() {
        // disabled
    }

    /**
     * Parse the two groups of <code>size</code> numbers.
     *
     * @param value      the option value
     * @param optionName the option name (for messages)
     * @param size       number of thresholds in each group
     * @param integers   for each threshold, true if a whole number is expected
     * @return [warning values, error values]
     * @throws ParseException
     */
    static double[][] parseGroups(String value, String optionName, int size, boolean[] integers)
        throws ParseException {
        Matcher matcher = value == null ? null : REGEX_GROUPS.matcher(value);
        if (matcher == null || !matcher.matches()) {
            throw invalid(value, optionName, "expected format [[a,b,...], [a,b,...]]");
        }
        return new double[][] {
            parseGroup(matcher.group(1), value, optionName, size, integers),
            parseGroup(matcher.group(2), value, optionName, size, integers)
        };
    }

    private static double[] parseGroup(String group, String value, String optionName, int size, boolean[] integers)
        throws ParseException {
        String[] params = group.split(",", -1);
        if (params.length != size) {
            throw invalid(value, optionName, size + " thresholds expected in each group");
        }
        double[] result = new double[size];
        for (int i = 0; i < size; i++) {
            try {
                result[i] = Double.parseDouble(params[i].trim());
            } catch (NumberFormatException e) {
                throw invalid(value, optionName, "'" + params[i].trim() + "' is not a number");
            }
            if (!Double.isFinite(result[i])) {
                throw invalid(value, optionName, "'" + params[i].trim() + "' is not a finite number");
            }
            if (integers[i]) {
                if (result[i] != Math.rint(result[i])) {
                    throw invalid(value, optionName, "'" + params[i].trim() + "' must be a whole number");
                }
                if (result[i] > Integer.MAX_VALUE || result[i] < Integer.MIN_VALUE) {
                    throw invalid(value, optionName, "'" + params[i].trim() + "' is out of range");
                }
            }
        }
        return result;
    }

    private static ParseException invalid(String value, String optionName, String reason) {
        return new ParseException(
            String.format("Invalid threshold format, %s given for %s (%s)", value, optionName, reason)
        );
    }

}
