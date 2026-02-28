package com.example.ddd.vo;

import java.util.Objects;

public final class Address {
    private final String country;
    private final String city;
    private final String street;
    private final String postalCode;

    public Address(String country, String city, String street, String postalCode) {
        validate(country, city, street, postalCode);
        this.country = country;
        this.city = city;
        this.street = street;
        this.postalCode = postalCode;
    }

    private void validate(String country, String city, String street, String postalCode) {
        if (isNullOrBlank(country)) throw new IllegalArgumentException("Country is required");
        if (isNullOrBlank(city)) throw new IllegalArgumentException("City is required");
        if (isNullOrBlank(street)) throw new IllegalArgumentException("Street is required");
        if (isNullOrBlank(postalCode)) throw new IllegalArgumentException("Postal code is required");
        
        // Simple country-specific validation example
        if ("UA".equalsIgnoreCase(country) && !postalCode.matches("\\d{5}")) {
            throw new IllegalArgumentException("Ukrainian postal code must be 5 digits");
        }
    }

    private boolean isNullOrBlank(String s) {
        return s == null || s.isBlank();
    }

    public String getCountry() { return country; }
    public String getCity() { return city; }
    public String getStreet() { return street; }
    public String getPostalCode() { return postalCode; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Address address = (Address) o;
        return Objects.equals(country, address.country) && 
               Objects.equals(city, address.city) && 
               Objects.equals(street, address.street) && 
               Objects.equals(postalCode, address.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(country, city, street, postalCode);
    }

    @Override
    public String toString() {
        return street + ", " + city + ", " + country + " " + postalCode;
    }
}
