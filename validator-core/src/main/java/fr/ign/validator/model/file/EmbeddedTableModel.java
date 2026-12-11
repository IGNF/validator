package fr.ign.validator.model.file;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.ign.validator.model.FeatureType;
import fr.ign.validator.model.FeatureTypeRef;
import fr.ign.validator.model.FileModel.MandatoryMode;
import fr.ign.validator.model.TableModel;

/**
 * A table in a {@link MultiTableModel}
 *
 * @author MBorne
 *
 */
public class EmbeddedTableModel implements TableModel {

    /**
     * Nom of the table.
     */
    private String name;

    /**
     * Path of the table.
     */
    private String path;

    /**
     * Presence constraint (null means OPTIONAL, for backward compatibility).
     */
    private MandatoryMode mandatory;

    /**
     * FeatureType reference.
     */
    private FeatureTypeRef featureTypeRef;

    /**
     * Table model
     */
    private FeatureType featureType;

    public EmbeddedTableModel() {
        // nothing to initialiaze
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @JsonProperty("mandatory")
    @JsonInclude(value = Include.NON_NULL)
    public MandatoryMode getMandatory() {
        return mandatory;
    }

    public void setMandatory(MandatoryMode mandatory) {
        this.mandatory = mandatory;
    }

    /**
     * Get mandatory mode, OPTIONAL if not defined.
     */
    @JsonIgnore
    public MandatoryMode getEffectiveMandatory() {
        return mandatory == null ? MandatoryMode.OPTIONAL : mandatory;
    }

    /**
     * Test if a table name is matched by this model (name or path).
     */
    public boolean matches(String tableName) {
        if (name != null && name.equalsIgnoreCase(tableName)) {
            return true;
        }
        return path != null && tableName.matches("(?i)" + path);
    }

    @JsonProperty("tableModel")
    @JsonInclude(value = Include.NON_NULL)
    public FeatureTypeRef getFeatureTypeRef() {
        return featureTypeRef;
    }

    public void setFeatureTypeRef(FeatureTypeRef featureTypeRef) {
        this.featureTypeRef = featureTypeRef;
    }

    @JsonIgnore
    public FeatureType getFeatureType() {
        return featureType;
    }

    public void setFeatureType(FeatureType featureType) {
        this.featureType = featureType;
    }

    @Override
    public String toString() {
        return name + " (" + getClass().getSimpleName() + ")";
    }

}
