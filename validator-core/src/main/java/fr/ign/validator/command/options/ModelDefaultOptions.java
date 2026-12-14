package fr.ign.validator.command.options;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

import fr.ign.validator.Context;

/**
 * Default values of the validation options declared by a model
 * (<code>defaultOptions</code> of the files.json) : the option of the command
 * line is used if it is given, the value of the model otherwise.
 *
 * The values are written as on the command line (ex :
 * <code>"min-size-tolerance": "[[-1, -1, -1], [1, 1, 25]]"</code>) and read by
 * the same code, so that they are checked the same way.
 */
public class ModelDefaultOptions {

    public static final Logger log = LogManager.getRootLogger();
    public static final Marker MARKER = MarkerManager.getMarker("ModelDefaultOptions");

    /**
     * Options that are not stored in the {@link Context} but in the command (they
     * are applied by DocumentValidatorCommand, before the context is configured)
     */
    public static final Set<String> COMMAND_OPTIONS = Collections.unmodifiableSet(
        new HashSet<>(
            Arrays.asList(
                "plugins", "encoding", "string-all", "dgpr-tolerance", "dgpr-simplify", "dgpr-skip-inclusion",
                "dgpr-skip-graph-topology"
            )
        )
    );

    private ModelDefaultOptions() {
        // disabled
    }

    /**
     * Apply the default options of the model to the options that are not set in the
     * context. An unknown option is ignored (a model can be written for a more
     * recent validator).
     *
     * @param context
     * @param defaultOptions options of the model by name (without "--")
     * @return the names of the options applied
     * @throws ParseException if the value of a known option is not valid
     */
    public static List<String> apply(Context context, Map<String, String> defaultOptions)
        throws ParseException {
        List<String> applied = new ArrayList<>();
        if (defaultOptions == null) {
            return applied;
        }

        for (Map.Entry<String, String> entry : defaultOptions.entrySet()) {
            String name = entry.getKey();
            if ("complexity-tolerance".equals(name)) {
                if (context.getComplexityThreshold() == null) {
                    context.setComplexityThreshold(
                        read(name, entry.getValue(), GeometryComplexityThresholdOption::buildOptions, GeometryComplexityThresholdOption::parseCustomOptions)
                    );
                    applied.add(name);
                }
            } else if ("min-size-tolerance".equals(name)) {
                if (context.getMinSizeThreshold() == null) {
                    context.setMinSizeThreshold(
                        read(name, entry.getValue(), GeometryMinSizeThresholdOption::buildOptions, GeometryMinSizeThresholdOption::parseCustomOptions)
                    );
                    applied.add(name);
                }
            } else if (COMMAND_OPTIONS.contains(name)) {
                // applied by the command
                continue;
            } else {
                log.warn(MARKER, "Ignore the unknown default option '{}' of the model", name);
            }
        }
        return applied;
    }

    /**
     * Option parser of the command line, applied to the value of the model
     */
    private interface OptionParser<T> {
        T parse(CommandLine commandLine) throws ParseException;
    }

    private static <T> T read(String name, String value, Consumer<Options> builder, OptionParser<T> parser)
        throws ParseException {
        if (value == null) {
            throw new ParseException(String.format("Invalid default option %s : no value", name));
        }
        Options options = new Options();
        builder.accept(options);
        try {
            return parser.parse(new DefaultParser().parse(options, new String[] { "--" + name, value }));
        } catch (ParseException e) {
            throw new ParseException(String.format("Invalid default option %s : %s", name, e.getMessage()));
        }
    }

}
