package com.unitedheavylift.project_manager.model;

import java.util.Locale;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Customer who commissions transport projects.
 * Customers are created via SQL; there is no form for them (out of scope).
 */
@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String street;
    private String houseNr;
    private String postalCode;
    private String city;
    private String country;

    /** Required by JPA. Not intended for use in application code. */
    protected Customer() {
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getStreet() {
        return street;
    }

    public String getHouseNr() {
        return houseNr;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Returns street and house number for display, e.g. "Hafenstraße 12".
     * Missing parts are left out; returns an empty string if both are missing.
     */
    public String getStreetLine() {
        return joinNonEmpty(street, houseNr);
    }

    /**
     * Returns postal code and city for display, e.g. "27568 Bremerhaven".
     * Missing parts are left out; returns an empty string if both are missing.
     */
    public String getCityLine() {
        return joinNonEmpty(postalCode, city);
    }

    private static String joinNonEmpty(String first, String second) {
        boolean hasFirst = first != null && !first.isBlank();
        boolean hasSecond = second != null && !second.isBlank();

        if (hasFirst && hasSecond) {
            return first + " " + second;
        } else if (hasFirst) {
            return first;
        } else if (hasSecond) {
            return second;
        } 
        return "";
    }

    /**
     * Returns the English country name for the ISO code, e.g. "DK" -> "Denmark".
     * Returns an empty string if no country is set.
     */
    public String getCountryName() {
        if (country == null || country.isBlank()) {
            return "";
        }
        return Locale.of("", country).getDisplayCountry(Locale.ENGLISH);
    }

    /**
     * Returns true if at least one address line has content.
     */
    public boolean hasAddress() {
        return !getStreetLine().isEmpty()
                || !getCityLine().isEmpty()
                || !getCountryName().isEmpty();
    }

}