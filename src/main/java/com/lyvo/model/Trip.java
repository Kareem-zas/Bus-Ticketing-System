package com.lyvo.model;

import java.io.Serializable;
import java.util.Date;

/**
 * Represents a bus trip in the Lyvo Bus Ticketing System.
 * Maps to the trips table in the database.
 */
public class Trip implements Serializable {
    
    private int tripId;
    private String origin;
    private String destination;
    private TravelType travelType;
    private Date departureTime;
    private Date arrivalTime;
    private int totalSeats;
    private int bookedSeats;
    private int reservedSeats;
    
    /**
     * Travel types available in the system
     */
    public enum TravelType {
        CITY("City"),
        INTER_CITY("Inter-City");
        
        private final String value;
        
        TravelType(String value) {
            this.value = value;
        }
        
        public String getValue() {
            return value;
        }
        
        public static TravelType fromString(String text) {
            for (TravelType type : TravelType.values()) {
                if (type.value.equalsIgnoreCase(text)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("No travel type with value " + text + " found");
        }
    }
    
    // Default constructor
    public Trip() {
        this.bookedSeats = 0;
        this.reservedSeats = 0;
    }
    
    // Constructor with essential fields
    public Trip(String origin, String destination, TravelType travelType, 
                Date departureTime, Date arrivalTime, int totalSeats) {
        this.origin = origin;
        this.destination = destination;
        this.travelType = travelType;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalSeats = totalSeats;
        this.bookedSeats = 0;
        this.reservedSeats = 0;
    }
    
    // Full constructor
    public Trip(int tripId, String origin, String destination, TravelType travelType,
                Date departureTime, Date arrivalTime, int totalSeats, 
                int bookedSeats, int reservedSeats) {
        this.tripId = tripId;
        this.origin = origin;
        this.destination = destination;
        this.travelType = travelType;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalSeats = totalSeats;
        this.bookedSeats = bookedSeats;
        this.reservedSeats = reservedSeats;
    }
    
    // Getters and Setters
    
    public int getTripId() {
        return tripId;
    }
    
    public void setTripId(int tripId) {
        this.tripId = tripId;
    }
    
    public String getOrigin() {
        return origin;
    }
    
    public void setOrigin(String origin) {
        this.origin = origin;
    }
    
    public String getDestination() {
        return destination;
    }
    
    public void setDestination(String destination) {
        this.destination = destination;
    }
    
    public TravelType getTravelType() {
        return travelType;
    }
    
    public void setTravelType(TravelType travelType) {
        this.travelType = travelType;
    }
    
    public Date getDepartureTime() {
        return departureTime;
    }
    
    public void setDepartureTime(Date departureTime) {
        this.departureTime = departureTime;
    }
    
    public Date getArrivalTime() {
        return arrivalTime;
    }
    
    public void setArrivalTime(Date arrivalTime) {
        this.arrivalTime = arrivalTime;
    }
    
    public int getTotalSeats() {
        return totalSeats;
    }
    
    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }
    
    public int getBookedSeats() {
        return bookedSeats;
    }
    
    public void setBookedSeats(int bookedSeats) {
        this.bookedSeats = bookedSeats;
    }
    
    public int getReservedSeats() {
        return reservedSeats;
    }
    
    public void setReservedSeats(int reservedSeats) {
        this.reservedSeats = reservedSeats;
    }
    
    /**
     * Calculate the number of available seats for this trip
     * @return number of available seats
     */
    public int getAvailableSeats() {
        return totalSeats - bookedSeats - reservedSeats;
    }
    
    /**
     * Check if the trip is fully booked
     * @return true if no seats are available
     */
    public boolean isFullyBooked() {
        return getAvailableSeats() <= 0;
    }
    
    @Override
    public String toString() {
        return "Trip{" +
                "tripId=" + tripId +
                ", origin='" + origin + '\'' +
                ", destination='" + destination + '\'' +
                ", travelType=" + travelType +
                ", departureTime=" + departureTime +
                ", arrivalTime=" + arrivalTime +
                ", availableSeats=" + getAvailableSeats() +
                '}';
    }
}
