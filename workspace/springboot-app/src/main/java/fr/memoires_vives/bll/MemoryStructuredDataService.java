package fr.memoires_vives.bll;

import java.util.List;
import java.util.Map;

import fr.memoires_vives.bo.Memory;
import fr.memoires_vives.dto.MemoryView;

public interface MemoryStructuredDataService {
	String buildJsonLd(Memory memory, String canonicalUrl);
	String buildGeographicJsonLd(String pageName, String canonicalUrl, List<Map.Entry<String, String>> crumbs, List<MemoryView> view);
}
