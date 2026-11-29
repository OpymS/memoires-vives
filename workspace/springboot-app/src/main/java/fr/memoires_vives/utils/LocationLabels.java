package fr.memoires_vives.utils;

import fr.memoires_vives.bo.Location;

public final class LocationLabels {
	private LocationLabels() {}

	public static String placeLabel(Location location) {
		if (location.getCity() != null && !location.getCity().isBlank()) {
			return location.getCity();
		}
		if (location.getCountry() != null && !location.getCountry().isBlank()) {
			return location.getCountry();
		}
		return null;
	}
}
