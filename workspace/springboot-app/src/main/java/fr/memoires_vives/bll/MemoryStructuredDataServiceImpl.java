package fr.memoires_vives.bll;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.memoires_vives.bo.Location;
import fr.memoires_vives.bo.Memory;
import fr.memoires_vives.bo.User;
import fr.memoires_vives.dto.MemoryView;
import fr.memoires_vives.utils.LocationLabels;

@Service
public class MemoryStructuredDataServiceImpl implements MemoryStructuredDataService {
	private final ObjectMapper objectMapper;
	private final String baseUrl;

	public MemoryStructuredDataServiceImpl(ObjectMapper objectMapper, @Value("${app.base-url}") String baseUrl) {
		this.objectMapper = objectMapper;
		this.baseUrl = baseUrl;
	}

	@Override
	public String buildJsonLd(Memory memory, String canonicalUrl) {
		Map<String, Object> ld = new LinkedHashMap<>();
		ld.put("@context", "https://schema.org");
		ld.put("@type", "Article");
		ld.put("headline", memory.getTitle());
		ld.put("articleBody", memory.getDescription());
		ld.put("url", canonicalUrl);
		ld.put("mainEntityOfPage", canonicalUrl);
		ld.put("inLanguage", "fr");
		ld.put("datePublished", memory.getCreationDate().toString());
		ld.put("dateModified",
				(memory.getModificationDate() != null ? memory.getModificationDate() : memory.getCreationDate())
						.toString());
		ld.put("temporalCoverage", memory.getMemoryDate().toString());
		ld.put("publisher", Map.of("@type", "Organization", "name", "Mémoires vives", "url", baseUrl));

		Location loc = memory.getLocation();

		Map<String, Object> place = new LinkedHashMap<>();
		place.put("@type", "Place");

		String label = LocationLabels.placeLabel(loc);
		if (label != null) {
			place.put("name", label);
		}

		Map<String, Object> address = new LinkedHashMap<>();
		address.put("@type", "PostalAddress");
		if (loc.getCity() != null && !loc.getCity().isBlank()) {
			address.put("addressLocality", loc.getCity());
		}
		if (loc.getCountryCode() != null && !loc.getCountryCode().isBlank()) {
			address.put("addressCountry", loc.getCountryCode());
		} else if (loc.getCountry() != null && !loc.getCountry().isBlank()) {
			address.put("addressCountry", loc.getCountry());
		}
		if (address.size() > 1) {
			place.put("address", address);
		}

		place.put("geo",
				Map.of("@type", "GeoCoordinates", "latitude", loc.getLatitude(), "longitude", loc.getLongitude()));

		ld.put("contentLocation", place);

		User rememberer = memory.getRememberer();
		if (rememberer != null && rememberer.getPseudo() != null && !rememberer.getPseudo().isBlank()) {
			ld.put("author", Map.of("@type", "Person", "name", rememberer.getPseudo()));
		}

		List<Map<String, Object>> citations = memory.getSources().stream().filter(s -> true && s.getUrl() != null)
				.map(s -> Map.<String, Object>of("@type", "CreativeWork", "url", s.getUrl())).toList();
		if (!citations.isEmpty()) {
			ld.put("citation", citations);
		}

		try {
			// Le remplacement empêche un titre contenant "</script>" de casser la page
			return objectMapper.writeValueAsString(ld).replace("</", "<\\/");
		} catch (JsonProcessingException e) {
			return null; // la page s'affichera simplement sans JSON-LD
		}
	}

	@Override
	public String buildGeographicJsonLd(String pageName, String canonicalUrl, List<Map.Entry<String, String>> crumbs,
			List<MemoryView> views) {

		List<Map<String, Object>> items = new ArrayList<>();
		int position = 1;
		for (MemoryView v : views) {
			Map<String, Object> item = new LinkedHashMap<>();
			item.put("@type", "ListItem");
			item.put("position", position++);
			item.put("url", baseUrl + v.canonicalUrl());
			item.put("name", v.memory().getTitle());
			items.add(item);
		}

		Map<String, Object> itemList = new LinkedHashMap<>();
		itemList.put("@type", "ItemList");
		itemList.put("numberOfItems", items.size());
		itemList.put("itemListElement", items);

		Map<String, Object> page = new LinkedHashMap<>();
		page.put("@type", "CollectionPage");
		page.put("name", pageName);
		page.put("url", canonicalUrl);
		page.put("inLanguage", "fr");
		page.put("mainEntity", itemList);

		List<Map<String, Object>> crumbItems = new ArrayList<>();
		int pos = 1;
		for (Map.Entry<String, String> c : crumbs) {
			Map<String, Object> crumb = new LinkedHashMap<>();
			crumb.put("@type", "ListItem");
			crumb.put("position", pos++);
			crumb.put("name", c.getKey());
			crumb.put("item", c.getValue());
			crumbItems.add(crumb);
		}
		Map<String, Object> breadcrumb = new LinkedHashMap<>();
		breadcrumb.put("@type", "BreadcrumbList");
		breadcrumb.put("itemListElement", crumbItems);

		Map<String, Object> root = new LinkedHashMap<>();
		root.put("@context", "https://schema.org");
		root.put("@graph", List.of(page, breadcrumb));

		try {
			return objectMapper.writeValueAsString(root).replace("</", "<\\/");
		} catch (JsonProcessingException e) {
			return null;
		}
	}

}
