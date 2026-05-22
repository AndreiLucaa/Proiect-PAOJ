package fooddelivery.model;

import java.util.Objects;

public class Address implements Displayable {
    private int id;
    private String street;
    private String city;
    private String zipCode;
    private String details;

    public Address() {}

    public Address(String street, String city, String zipCode, String details) {
        this.street = street;
        this.city = city;
        this.zipCode = zipCode;
        this.details = details;
    }

    public Address(int id, String street, String city, String zipCode, String details) {
        this.id = id;
        this.street = street;
        this.city = city;
        this.zipCode = zipCode;
        this.details = details;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    @Override
    public String getDisplayInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append(street).append(", ").append(city);
        if (zipCode != null && !zipCode.isEmpty()) sb.append(" ").append(zipCode);
        if (details != null && !details.isEmpty()) sb.append(" (").append(details).append(")");
        return sb.toString();
    }

    @Override
    public String toString() {
        return getDisplayInfo();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Address address = (Address) o;
        return id == address.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
