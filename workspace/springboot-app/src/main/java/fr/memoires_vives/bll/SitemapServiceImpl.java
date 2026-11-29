package fr.memoires_vives.bll;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.memoires_vives.bo.MemoryState;
import fr.memoires_vives.bo.MemoryVisibility;
import fr.memoires_vives.repositories.LocationRepository;
import fr.memoires_vives.repositories.MemoryRepository;

@Service
public class SitemapServiceImpl implements SitemapService {

	private static final List<String> STATIC_PAGES = List.of("/about");

	private final MemoryRepository memoryRepository;
	private final LocationRepository locationRepository;
	private final MemoryUrlService memoryUrlService;
	private final String baseUrl;

	public SitemapServiceImpl(MemoryRepository memoryRepository, LocationRepository locationRepository,
			MemoryUrlService memoryUrlService, @Value("${app.base-url}") String baseUrl) {
		this.memoryRepository = memoryRepository;
		this.locationRepository = locationRepository;
		this.memoryUrlService = memoryUrlService;
		this.baseUrl = baseUrl;
	}

	@Cacheable("sitemap")
	@Transactional(readOnly = true)
	@Override
	public String buildSitemap() {
		StringBuilder xml = new StringBuilder(32_000);
		xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>")
				.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");

		appendUrl(xml, baseUrl + "/", null);
		STATIC_PAGES.forEach(page -> appendUrl(xml, baseUrl + page, null));

		memoryRepository.findAllByStateAndVisibility(MemoryState.PUBLISHED, MemoryVisibility.PUBLIC)
				.forEach(memory -> appendUrl(xml, baseUrl + memoryUrlService.buildCanonicalUrl(memory),
						memory.getModificationDate() != null ? memory.getModificationDate()
								: memory.getCreationDate()));

		locationRepository.findCountryLastModified(MemoryState.PUBLISHED, MemoryVisibility.PUBLIC)
				.forEach(c -> appendUrl(xml, baseUrl + "/memories/" + c.getCountrySlug(), c.getLastModified()));

		locationRepository.findCityLastModified(MemoryState.PUBLISHED, MemoryVisibility.PUBLIC)
				.forEach(c -> appendUrl(xml, baseUrl + "/memories/" + c.getCountrySlug() + "/" + c.getCitySlug(),
						c.getLastModified()));

		return xml.append("</urlset>").toString();
	}

	@CacheEvict("sitemap")
	@Override
	public void invalidate() {
	}

	private void appendUrl(StringBuilder xml, String loc, LocalDateTime lastMod) {
		xml.append("<url><loc>").append(loc).append("</loc>");
		if (lastMod != null) {
			xml.append("<lastmod>").append(lastMod.toLocalDate()).append("</lastmod>");
		}
		xml.append("</url>\n");
	}

}
