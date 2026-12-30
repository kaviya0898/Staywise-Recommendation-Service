package com.staywise.Recommendation_Service.exceptionHandler;

/**
 * Thrown by LocationProviderRouter when EVERY registered
 * LocationProvider fails (or returns no match) for an address.
 *
 * The GlobalExceptionHandler maps this to HTTP 404 NOT_FOUND
 * with a "location not found" message — because from the caller's
 * point of view, the requested location could not be found.
 *
 * It is distinct from a genuine internal error (500), so clients
 * can tell "we couldn't geocode this address" apart from
 * "the service itself broke".
 */
public class GeocodingException extends RuntimeException {

    private final String address;

    public GeocodingException(String address, Throwable cause) {
        super("Could not geocode address: " + address, cause);
        this.address = address;
    }

    public String getAddress() {
        return address;
    }
}
