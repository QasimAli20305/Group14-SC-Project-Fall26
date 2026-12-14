package app.domain.model;

public record Location(
    int locationId,
    String city,
    String neighborhood,
    String province,
    String postalCode,
    Double latitude,
    Double longitude
) {}
