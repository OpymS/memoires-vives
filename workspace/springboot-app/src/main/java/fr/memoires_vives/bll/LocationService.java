package fr.memoires_vives.bll;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import fr.memoires_vives.bo.Location;
import fr.memoires_vives.dto.CityCount;

public interface LocationService {
	Location saveLocation(Location location);

	Location getById(long locationId);

	List<Location> getAllLocations();

	List<Location> getLocationsInSquare(double north, double south, double east, double west);

	Location createFromCoordinates(BigDecimal latitude, BigDecimal longitude);

	Optional<String> resolveCountryLabel(String countrySlug);

	Optional<String> resolveCityLabel(String citySlug, String countrySlug);
	
	List<String> getCountrySlugs();
	
	List<String> getCitySlugsByCountry(String countrySlug);
	
	List<CityCount> getCitiesWithCount(String countrySlug);
}
