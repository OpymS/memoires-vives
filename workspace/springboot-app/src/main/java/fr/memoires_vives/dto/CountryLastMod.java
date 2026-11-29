package fr.memoires_vives.dto;

import java.time.LocalDateTime;

public interface CountryLastMod {
	String getCountrySlug();
    LocalDateTime getLastModified();
}
