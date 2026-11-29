package fr.memoires_vives.dto;

import java.time.LocalDateTime;

public interface CityLastMod {
	String getCountrySlug();
	String getCitySlug();
	LocalDateTime getLastModified();
}
