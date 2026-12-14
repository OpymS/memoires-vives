package fr.memoires_vives.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import fr.memoires_vives.bll.CategoryService;
import fr.memoires_vives.bll.LocationService;
import fr.memoires_vives.bll.MemoryService;
import fr.memoires_vives.bll.MemoryStructuredDataService;
import fr.memoires_vives.bll.MemoryUrlService;
import fr.memoires_vives.bo.Category;
import fr.memoires_vives.bo.Memory;
import fr.memoires_vives.dto.MemoryView;
import fr.memoires_vives.dto.SearchCriteria;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/memories")
public class MemorySearchController {
	private static final int PAGE_SIZE = 12;

	private final MemoryService memoryService;
	private final CategoryService categoryService;
	private final MemoryUrlService memoryUrlService;
	private final LocationService locationService;
	private final MemoryStructuredDataService memoryStructuredDataService;
	private final String baseUrl;

	public MemorySearchController(MemoryService memoryService, CategoryService categoryService,
			MemoryUrlService memoryUrlService, LocationService locationService,
			@Value("${app.base-url}") String baseUrl, MemoryStructuredDataService memoryStructuredDataService) {
		this.memoryService = memoryService;
		this.categoryService = categoryService;
		this.memoryUrlService = memoryUrlService;
		this.locationService = locationService;
		this.memoryStructuredDataService = memoryStructuredDataService;
		this.baseUrl = baseUrl;
	}

	@ModelAttribute("categories")
	public List<Category> categories() {
		return categoryService.getAllCategories();
	}

	@GetMapping("/{countrySlug}")
	public String showMemoriesByCountry(@PathVariable(value = "countrySlug") String countrySlug, Model model) {
		return renderGeographicPage(countrySlug, null, model);
	}

	@GetMapping("/{countrySlug}/{citySlug}")
	public String showMemoriesByCity(@PathVariable(value = "countrySlug") String countrySlug,
			@PathVariable(value = "citySlug") String citySlug, Model model) {
		return renderGeographicPage(countrySlug, citySlug, model);
	}

	private String renderGeographicPage(String countrySlug, String citySlug, Model model) {
		SearchCriteria criterias = new SearchCriteria();
		criterias.setCountrySlug(countrySlug);
		criterias.setCitySlug(citySlug); // null pour la page pays

		Page<Memory> memories = memoryService.findMemoriesWithCriteria(PageRequest.of(0, PAGE_SIZE), criterias);
		if (memories.getTotalElements() == 0) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		Page<MemoryView> views = memories.map(m -> new MemoryView(m, memoryUrlService.buildCanonicalUrl(m)));

		String countryLabel = locationService.resolveCountryLabel(countrySlug).orElse(countrySlug);
		String cityLabel = citySlug == null ? null
				: locationService.resolveCityLabel(citySlug, countrySlug).orElse(citySlug);

		String countryUrl = baseUrl + "/memories/" + countrySlug;
		String canonicalUrl = citySlug == null ? countryUrl : countryUrl + "/" + citySlug;
		String place = cityLabel != null ? cityLabel + " (" + countryLabel + ")" : countryLabel;
		long total = memories.getTotalElements();

		model.addAttribute("countrySlug", countrySlug);
		model.addAttribute("citySlug", citySlug);
		model.addAttribute("country", countryLabel);
		model.addAttribute("city", cityLabel);
		model.addAttribute("views", views);
		model.addAttribute("canonicalUrl", canonicalUrl);

		model.addAttribute("pageTitle", "Souvenirs et témoignages – " + place + " | Mémoires vives");
		model.addAttribute("metaDescription",
				"Souvenirs et témoignages sur " + place
						+ " : faits historiques, événements, anecdotes du quotidien, avec leurs sources."
						+ " Mémoires vives, carte participative.");
		model.addAttribute("intro", total == 1 ? "1 souvenir est rattaché à " + place + " sur Mémoires vives."
				: total + " souvenirs sont rattachés à " + place + " sur Mémoires vives.");

		List<Map.Entry<String, String>> crumbs = new ArrayList<>();
		crumbs.add(Map.entry("Accueil", baseUrl + "/"));
		crumbs.add(Map.entry(countryLabel, countryUrl));
		if (cityLabel != null) {
			crumbs.add(Map.entry(cityLabel, canonicalUrl));
		}
		model.addAttribute("jsonLd", memoryStructuredDataService.buildGeographicJsonLd("Souvenirs et témoignages – " + place,
				canonicalUrl, crumbs, views.getContent()));

		if (citySlug == null) {
			model.addAttribute("cities", locationService.getCitiesWithCount(countrySlug));
		} else {
			model.addAttribute("categories", categoryService.getAllCategories());
		}
		return "memory-geographical";
	}

}
