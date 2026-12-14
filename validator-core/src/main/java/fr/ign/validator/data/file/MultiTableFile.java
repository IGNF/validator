package fr.ign.validator.data.file;

import java.io.File;
import java.io.IOException;
import java.util.List;

import fr.ign.validator.Context;
import fr.ign.validator.data.DocumentFile;
import fr.ign.validator.data.Table;
import fr.ign.validator.error.CoreErrorCodes;
import fr.ign.validator.error.ErrorCode;
import fr.ign.validator.model.FileModel.MandatoryMode;
import fr.ign.validator.model.file.EmbeddedTableModel;
import fr.ign.validator.model.file.MultiTableModel;
import fr.ign.validator.tools.MultiTableReader;
import fr.ign.validator.tools.TableReader;
import fr.ign.validator.tools.TableReaderOptions;

/**
 * A table storing a set of tables.
 *
 * @author MBorne
 *
 */
public class MultiTableFile extends DocumentFile {

    private MultiTableModel fileModel;

    public MultiTableFile(MultiTableModel fileModel, File path) {
        super(path);
        this.fileModel = fileModel;
    }

    @Override
    public MultiTableModel getFileModel() {
        return fileModel;
    }

    /**
     * Get reader with the correct options.
     *
     * @return
     * @throws IOException
     */
    public MultiTableReader getReader() throws IOException {
        TableReaderOptions options = new TableReaderOptions();
        // in order to use GMLAS driver from GDAL
        if (fileModel.getXsdSchema() != null) {
            options.setXsdSchema(fileModel.getXsdSchema());
        }
        return MultiTableReader.createMultiTableReader(getPath(), options);
    }

    @Override
    protected void validateContent(Context context) {
        try {
            log.info(MARKER, "Validate '{}' according to {}...", getPath(), fileModel);

            MultiTableReader reader = getReader();
            validateMandatoryTables(context, reader);
            for (String tableName : reader.getTableNames()) {
                String relativePath = context.relativize(getPath()) + "#" + tableName;
                EmbeddedTableModel tableModel = fileModel.getTableModelByName(tableName);
                if (tableModel == null || tableModel.getFeatureType() == null) {
                    log.warn(
                        MARKER, "Validate '{}' according to {} : no FeatureType found for '{}'!",
                        getPath(),
                        fileModel,
                        tableName
                    );
                    context.report(
                        context.createError(CoreErrorCodes.MULTITABLE_UNEXPECTED)
                            .setMessageParam("TABLENAME", tableName)
                    );
                    continue;
                }
                try (TableReader tableReader = reader.getTableReader(tableName)) {
                    Table table = new Table(
                        tableModel.getFeatureType(),
                        tableReader,
                        relativePath
                    );
                    table.validate(context);
                }
            }

        } catch (IOException e) {
            log.error(MARKER, "Fail to read file '{}'!", getPath());
            context.report(
                context.createError(CoreErrorCodes.FILE_NOT_OPENED)
                    .setMessageParam("FILEPATH", context.relativize(getPath()))
            );
        }
    }

    /**
     * GeoPackage system tables (gpkg_contents, gpkg_spatial_ref_sys...) : GDAL does
     * not list them as layers, so their absence can't be detected (they are always
     * present in a valid GeoPackage). They are ignored by the mandatory control.
     */
    static boolean isGeopackageSystemTable(String tableName) {
        return tableName != null && tableName.regionMatches(true, 0, "gpkg_", 0, 5);
    }

    /**
     * Report missing tables according to the mandatory mode of table models.
     */
    private void validateMandatoryTables(Context context, MultiTableReader reader) throws IOException {
        List<String> tableNames = reader.getTableNames();
        for (EmbeddedTableModel tableModel : fileModel.getTableModels()) {
            MandatoryMode mode = tableModel.getEffectiveMandatory();
            if (mode == MandatoryMode.OPTIONAL || isGeopackageSystemTable(tableModel.getName())) {
                continue;
            }
            boolean found = false;
            for (String tableName : tableNames) {
                if (tableModel.matches(tableName)) {
                    found = true;
                    break;
                }
            }
            if (found) {
                continue;
            }
            ErrorCode code = mode == MandatoryMode.WARN ? CoreErrorCodes.MULTITABLE_MISSING_RECOMMANDED
                : CoreErrorCodes.MULTITABLE_MISSING_MANDATORY;
            context.report(
                context.createError(code).setMessageParam("TABLENAME", tableModel.getName())
            );
        }
    }

}
