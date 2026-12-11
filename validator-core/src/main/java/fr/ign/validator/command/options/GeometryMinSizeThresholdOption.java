package fr.ign.validator.command.options;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import fr.ign.validator.geometry.GeometryMinSizeThreshold;
import fr.ign.validator.geometry.GeometrySizeThreshold;

/**
 * Option "min-size-tolerance" : minimal size of the geometries.
 */
public class GeometryMinSizeThresholdOption {

    private static final String OPTION_NAME = "min-size-tolerance";

    private GeometryMinSizeThresholdOption() {
        // disabled
    }

    public static void buildOptions(Options options) {
        Option option = new Option(
            null, OPTION_NAME, true,
            "Minimal size of the geometries (warning, then error) : \"[[warnPerimeter,warnLength,warnArea], [errPerimeter,errLength,errArea]]\" "
                + "(perimeter of a polygon and length of a line in meters, area of a polygon in square meters, a negative value disables the control)"
        );
        option.setRequired(false);
        options.addOption(option);
    }

    /**
     * Parse option from command line.
     *
     * @param commandLine
     * @return null if the option is not set
     * @throws ParseException
     */
    public static GeometryMinSizeThreshold parseCustomOptions(CommandLine commandLine) throws ParseException {
        if (!commandLine.hasOption(OPTION_NAME)) {
            return null;
        }
        String value = (String) commandLine.getParsedOptionValue(OPTION_NAME);

        double[][] groups = ThresholdOptionParser.parseGroups(value, OPTION_NAME, 3, new boolean[3]);
        return new GeometryMinSizeThreshold(
            new GeometrySizeThreshold(groups[0][0], groups[0][1], groups[0][2]),
            new GeometrySizeThreshold(groups[1][0], groups[1][1], groups[1][2])
        );
    }

}
