package com.railways.superapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.gson.annotations.SerializedName;
import javafx.beans.property.*;

import java.util.Objects;

/**
 * Unified Station domain model for Indian Railways SuperApp.
 * Built with serializable POJO fields for Gson, Jackson, and SQLite JDBC,
 * alongside lazy JavaFX Observable Properties for TableView data binding.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Station {

    @SerializedName(value = "sno", alternate = {"id"})
    private int sno = 0;

    @SerializedName(value = "station_code", alternate = {"code", "stationCode"})
    private String code = "";

    @SerializedName(value = "station_name", alternate = {"name", "stationName"})
    private String name = "";

    @SerializedName(value = "district", alternate = {"city"})
    private String district = "";

    @SerializedName("division")
    private String division = "";

    @SerializedName("zone")
    private String zone = "";

    @SerializedName("state")
    private String state = "";

    @SerializedName("category")
    private String category = "NSG5";

    @SerializedName(value = "platform_count", alternate = {"platformCount", "platforms"})
    private int platformCount = 2;

    @SerializedName("holding_capacity")
    private int holdingCapacity = 40000;

    @SerializedName("latitude")
    private double latitude = 0.0;

    @SerializedName("longitude")
    private double longitude = 0.0;

    // Lazy JavaFX Properties
    private transient IntegerProperty snoProp;
    private transient StringProperty codeProp;
    private transient StringProperty nameProp;
    private transient StringProperty districtProp;
    private transient StringProperty divisionProp;
    private transient StringProperty zoneProp;
    private transient StringProperty stateProp;
    private transient StringProperty categoryProp;
    private transient IntegerProperty platformCountProp;

    public Station() {}

    public Station(String code, String name) {
        this.code = code != null ? code.trim().toUpperCase() : "";
        this.name = name != null ? name.trim() : "";
    }

    public Station(String code, String name, String district, String state, String zone) {
        this.code = code != null ? code.trim().toUpperCase() : "";
        this.name = name != null ? name.trim() : "";
        this.district = district != null ? district.trim() : "";
        this.state = state != null ? state.trim() : "";
        this.zone = zone != null ? zone.trim().toUpperCase() : "";
    }

    public Station(int sno, String name, String code, String category, String division,
                   String zone, String district, String state, int platformCount) {
        this.sno = sno;
        this.name = name != null ? name.trim() : "";
        this.code = code != null ? code.trim().toUpperCase() : "";
        this.category = category != null ? category.trim() : "NSG5";
        this.division = division != null ? division.trim() : "";
        this.zone = zone != null ? zone.trim().toUpperCase() : "";
        this.district = district != null ? district.trim() : "";
        this.state = state != null ? state.trim() : "";
        this.platformCount = Math.max(1, platformCount);
    }

    public int getSno() { return sno; }
    public void setSno(int sno) {
        this.sno = sno;
        if (snoProp != null) snoProp.set(sno);
    }
    public IntegerProperty snoProperty() {
        if (snoProp == null) snoProp = new SimpleIntegerProperty(sno);
        return snoProp;
    }

    public String getCode() { return code != null ? code : ""; }
    public void setCode(String code) {
        this.code = code != null ? code.trim().toUpperCase() : "";
        if (codeProp != null) codeProp.set(this.code);
    }
    public StringProperty codeProperty() {
        if (codeProp == null) codeProp = new SimpleStringProperty(getCode());
        return codeProp;
    }

    public String getStationCode() { return getCode(); }
    public void setStationCode(String code) { setCode(code); }

    public String getName() { return name != null ? name : ""; }
    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
        if (nameProp != null) nameProp.set(this.name);
    }
    public StringProperty nameProperty() {
        if (nameProp == null) nameProp = new SimpleStringProperty(getName());
        return nameProp;
    }

    public String getStationName() { return getName(); }
    public void setStationName(String name) { setName(name); }

    public String getCity() { return getDistrict(); }
    public void setCity(String city) { setDistrict(city); }

    public String getDistrict() { return district != null ? district : ""; }
    public void setDistrict(String district) {
        this.district = district != null ? district.trim() : "";
        if (districtProp != null) districtProp.set(this.district);
    }
    public StringProperty districtProperty() {
        if (districtProp == null) districtProp = new SimpleStringProperty(getDistrict());
        return districtProp;
    }

    public String getDivision() { return division != null ? division : ""; }
    public void setDivision(String division) {
        this.division = division != null ? division.trim() : "";
        if (divisionProp != null) divisionProp.set(this.division);
    }
    public StringProperty divisionProperty() {
        if (divisionProp == null) divisionProp = new SimpleStringProperty(getDivision());
        return divisionProp;
    }

    public String getZone() { return zone != null ? zone : ""; }
    public void setZone(String zone) {
        this.zone = zone != null ? zone.trim().toUpperCase() : "";
        if (zoneProp != null) zoneProp.set(this.zone);
    }
    public StringProperty zoneProperty() {
        if (zoneProp == null) zoneProp = new SimpleStringProperty(getZone());
        return zoneProp;
    }

    public String getCategory() { return category != null ? category : "NSG5"; }
    public void setCategory(String category) {
        this.category = category != null ? category.trim() : "NSG5";
        if (categoryProp != null) categoryProp.set(this.category);
    }
    public StringProperty categoryProperty() {
        if (categoryProp == null) categoryProp = new SimpleStringProperty(getCategory());
        return categoryProp;
    }

    public String getState() { return state != null ? state : ""; }
    public void setState(String state) {
        this.state = state != null ? state.trim() : "";
        if (stateProp != null) stateProp.set(this.state);
    }
    public StringProperty stateProperty() {
        if (stateProp == null) stateProp = new SimpleStringProperty(getState());
        return stateProp;
    }

    public int getPlatformCount() { return Math.max(1, platformCount); }
    public void setPlatformCount(int platformCount) {
        this.platformCount = Math.max(1, platformCount);
        if (platformCountProp != null) platformCountProp.set(this.platformCount);
    }
    public IntegerProperty platformCountProperty() {
        if (platformCountProp == null) platformCountProp = new SimpleIntegerProperty(getPlatformCount());
        return platformCountProp;
    }

    public int getHoldingCapacity() { return holdingCapacity > 0 ? holdingCapacity : 40000; }
    public void setHoldingCapacity(int holdingCapacity) { this.holdingCapacity = holdingCapacity; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getFullDisplayString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getName()).append(" (").append(getCode()).append(")");
        if (district != null && !district.isEmpty() && !district.equalsIgnoreCase(name)) {
            sb.append(" - ").append(district);
        }
        if (state != null && !state.isEmpty()) {
            sb.append(", ").append(state);
        }
        if (zone != null && !zone.isEmpty()) {
            sb.append(" [").append(zone);
            if (platformCount > 0) {
                sb.append(" | PF: ").append(platformCount);
            }
            sb.append("]");
        }
        return sb.toString();
    }

    public String getDisplayName() {
        return getCode() + " - " + getName();
    }

    @Override
    public String toString() {
        return getDisplayName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Station other)) return false;
        return Objects.equals(getCode(), other.getCode());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCode());
    }
}
