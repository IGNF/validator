package fr.ign.validator.data.file;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import fr.ign.validator.Context;
import fr.ign.validator.error.CoreErrorCodes;
import fr.ign.validator.error.ValidatorError;
import fr.ign.validator.model.FileModel.MandatoryMode;
import fr.ign.validator.model.file.EmbeddedTableModel;
import fr.ign.validator.model.file.MultiTableModel;
import fr.ign.validator.report.InMemoryReportBuilder;

public class MultiTableFileTest {

    private static EmbeddedTableModel table(String name, MandatoryMode mandatory) {
        EmbeddedTableModel model = new EmbeddedTableModel();
        model.setName(name);
        model.setMandatory(mandatory);
        return model;
    }

    @Test
    public void testGeopackageSystemTable() {
        assertTrue(MultiTableFile.isGeopackageSystemTable("gpkg_contents"));
        assertTrue(MultiTableFile.isGeopackageSystemTable("GPKG_metadata"));
        assertFalse(MultiTableFile.isGeopackageSystemTable("prefixeppr_perimetre_s"));
        assertFalse(MultiTableFile.isGeopackageSystemTable(null));
    }

    @Test
    public void testMissingMandatoryTablesIgnoreGeopackageSystemTables() throws Exception {
        File gpkg = new File(
            getClass().getResource("/geopackage/pprt_69dreal20090005/pprt_69dreal20090005.gpkg").getPath()
        );

        MultiTableModel model = new MultiTableModel();
        List<EmbeddedTableModel> tables = new ArrayList<>();
        tables.add(table("gpkg_contents", MandatoryMode.ERROR));
        tables.add(table("gpkg_spatial_ref_sys", MandatoryMode.ERROR));
        tables.add(table("table_absente", MandatoryMode.ERROR));
        tables.add(table("table_recommandee_absente", MandatoryMode.WARN));
        model.setTableModels(tables);

        InMemoryReportBuilder report = new InMemoryReportBuilder();
        Context context = new Context();
        context.setReportBuilder(report);
        new MultiTableFile(model, gpkg).validateContent(context);

        List<String> missing = new ArrayList<>();
        for (ValidatorError error : report.getErrors()) {
            if (CoreErrorCodes.MULTITABLE_MISSING_MANDATORY.equals(error.getCode())
                || CoreErrorCodes.MULTITABLE_MISSING_RECOMMANDED.equals(error.getCode())) {
                missing.add(error.getMessage());
            }
        }
        assertEquals(missing.toString(), 2, missing.size());
        assertTrue(missing.toString(), missing.stream().anyMatch(m -> m.contains("table_absente")));
        assertTrue(missing.toString(), missing.stream().noneMatch(m -> m.contains("gpkg_")));
    }

}
