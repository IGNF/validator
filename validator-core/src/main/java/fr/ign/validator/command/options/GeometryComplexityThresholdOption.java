package fr.ign.validator.command.options;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import fr.ign.validator.geometry.GeometryComplexityThreshold;
import fr.ign.validator.geometry.GeometryThreshold;

/**
 *
 * @author cbouche
 *
 */
public class GeometryComplexityThresholdOption {

    private static final String OPTION_NAME = "complexity-tolerance";

    /**
     * Former name of the option (CNIG plugin), still accepted.
     */
    private static final String LEGACY_OPTION_NAME = "cnig-complexity-tolerance";

    private GeometryComplexityThresholdOption() {
        // disabled
    }

    /**
     * Add "complexity-tolerance" option (and its former name
     * "cnig-complexity-tolerance") to command line.
     *
     * @param options
     */
    public static void buildOptions(Options options) {
        {
            Option option = new Option(
                null, OPTION_NAME, true,
                "Thresholds of geometry complexity (warning, then error) : \"[[warnPoint,warnPart,warnRing,warnDensity,warnRingPoint], [errPoint,errPart,errRing,errDensity,errRingPoint]]\" (comma and space between the two groups)"
            );
            option.setRequired(false);
            options.addOption(option);
        }
        {
            Option option = new Option(
                null, LEGACY_OPTION_NAME, true,
                "[deprecated] Former name of --" + OPTION_NAME
            );
            option.setRequired(false);
            options.addOption(option);
        }
    }

    /**
     * Parse option from command line.
     *
     * @param commandLine
     * @return
     * @throws ParseException
     */
    public static GeometryComplexityThreshold parseCustomOptions(CommandLine commandLine) throws ParseException {

        boolean hasOption = commandLine.hasOption(OPTION_NAME);
        boolean hasLegacyOption = commandLine.hasOption(LEGACY_OPTION_NAME);
        if (hasOption && hasLegacyOption) {
            throw new ParseException(
                String.format("Options --%s and --%s can't be used together", OPTION_NAME, LEGACY_OPTION_NAME)
            );
        }
        if (!hasOption && !hasLegacyOption) {
            return null;
        }
        String optionName = hasOption ? OPTION_NAME : LEGACY_OPTION_NAME;

        String parsedOption = (String) commandLine.getParsedOptionValue(optionName);

        // point, part, ring (whole numbers), density, ring point (whole number)
        double[][] groups = ThresholdOptionParser.parseGroups(
            parsedOption, optionName, 5, new boolean[] { true, true, true, false, true }
        );

        return new GeometryComplexityThreshold(toThreshold(groups[0]), toThreshold(groups[1]));
    }

    private static GeometryThreshold toThreshold(double[] values) {
        return new GeometryThreshold((int) values[0], (int) values[1], (int) values[2], values[3], (int) values[4]);
    }

}
