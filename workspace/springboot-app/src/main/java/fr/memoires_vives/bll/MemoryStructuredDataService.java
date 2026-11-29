package fr.memoires_vives.bll;

import fr.memoires_vives.bo.Memory;

public interface MemoryStructuredDataService {
	String buildJsonLd(Memory memory, String canonicalUrl);
}
