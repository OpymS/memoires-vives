package fr.memoires_vives.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.memoires_vives.bll.SitemapService;

@RestController
public class SitemapController {
	@Value("${app.base-url}")
	private String baseUrl;

	private final SitemapService sitemapService;

	public SitemapController(SitemapService sitemapService) {
		this.sitemapService = sitemapService;
	}

	@GetMapping(value = "/sitemap.xml", produces = "application/xml;charset=UTF-8")
	public String sitemap() {

		return sitemapService.buildSitemap();
	}
}
