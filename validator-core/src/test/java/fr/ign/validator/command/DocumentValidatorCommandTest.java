package fr.ign.validator.command;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.cli.ParseException;
import org.junit.Test;


public class DocumentValidatorCommandTest {

    @Test
    public void testHelp() throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(os);

        DocumentValidatorCommand command = new DocumentValidatorCommand();
        command.setStdout(out);
        String[] args = {
            "--help"
        };
        assertEquals(0, command.run(args));

        String result = os.toString(StandardCharsets.UTF_8);
        assertTrue(result.contains("usage: document_validator"));
        assertTrue(result.contains("--input"));
    }

    private static Map<String, String> options(String... keyValues) {
        Map<String, String> options = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            options.put(keyValues[i], keyValues[i + 1]);
        }
        return options;
    }

    @Test
    public void testDefaultOptionsOfTheModel() throws ParseException {
        DocumentValidatorCommand command = new DocumentValidatorCommand();
        List<String> applied = command.applyModelDefaultOptions(
            options(
                "encoding", "LATIN1", "dgpr-tolerance", "10", "dgpr-simplify", "2", "dgpr-skip-inclusion", "true",
                "dgpr-skip-graph-topology", "false", "complexity-tolerance", "[[1]]", "unknown", "x"
            )
        );
        assertEquals(5, applied.size());
        assertEquals(StandardCharsets.ISO_8859_1, command.encoding);
        assertEquals(10.0, command.dgprTolerance, 0);
        assertEquals(2.0, command.dgprSimplification, 0);
        assertTrue(command.dgprSkipInclusion);
        assertEquals(false, command.dgprSkipGraphTopology);
    }

    @Test
    public void testCommandLineWinsOverTheModel() throws ParseException {
        DocumentValidatorCommand command = new DocumentValidatorCommand();
        command.givenOptions.add("encoding");
        command.givenOptions.add("dgpr-simplify");
        List<String> applied = command.applyModelDefaultOptions(
            options("encoding", "LATIN1", "dgpr-simplify", "2", "dgpr-tolerance", "5")
        );
        assertEquals(Collections.singletonList("dgpr-tolerance"), applied);
        assertEquals(StandardCharsets.UTF_8, command.encoding);
        assertNull(command.dgprSimplification);
    }

    @Test
    public void testStringAllOfTheModel() throws ParseException {
        DocumentValidatorCommand command = new DocumentValidatorCommand();
        assertEquals(Collections.singletonList("string-all"), command.applyModelDefaultOptions(options("string-all", "LATIN1")));
        assertTrue(command.stringFixer.isUtf8Fixed());

        // a string-* option of the command line wins
        DocumentValidatorCommand given = new DocumentValidatorCommand();
        given.givenOptions.add("string-escape-controls");
        assertTrue(given.applyModelDefaultOptions(options("string-all", "LATIN1")).isEmpty());
        assertEquals(false, given.stringFixer.isUtf8Fixed());
    }

    @Test
    public void testInvalidDefaultOptions() {
        String[][] invalids = {
            { "encoding", "NOPE" }, { "string-all", "NOPE" }, { "dgpr-tolerance", "abc" }, { "dgpr-tolerance", "NaN" },
            { "dgpr-skip-inclusion", "yes" }, { "plugins", "NONE" }
        };
        for (String[] invalid : invalids) {
            DocumentValidatorCommand command = new DocumentValidatorCommand();
            Map<String, String> map = options(invalid);
            assertThrows(invalid[0] + "=" + invalid[1], ParseException.class, () -> command.applyModelDefaultOptions(map));
        }
    }

    @Test
    public void testUnknownPluginStopsTheValidation() {
        DocumentValidatorCommand command = new DocumentValidatorCommand();
        ParseException e = assertThrows(ParseException.class, () -> command.applyModelDefaultOptions(options("plugins", "UNKNOWN")));
        assertTrue(e.getMessage().contains("UNKNOWN"));
    }

    @Test
    public void testNoneOnlyOnTheCommandLine() {
        DocumentValidatorCommand command = new DocumentValidatorCommand();
        assertTrue(command.resolvePlugins("none", true).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> command.resolvePlugins("NONE,CNIG", true));
    }

}
