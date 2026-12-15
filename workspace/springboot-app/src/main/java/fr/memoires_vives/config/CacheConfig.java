package fr.memoires_vives.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableCaching
public class CacheConfig {

	@Bean
	public CacheManager cacheManager() {
		CaffeineCache sitemap = new CaffeineCache("sitemap",
				Caffeine.newBuilder().expireAfterWrite(Duration.ofHours(1)).maximumSize(10).build());
		CaffeineCache reverseGeocoding = new CaffeineCache("reverseGeocoding",
				Caffeine.newBuilder().expireAfterWrite(Duration.ofDays(30)).maximumSize(10_000).build());

		SimpleCacheManager manager = new SimpleCacheManager();
		manager.setCaches(List.of(sitemap, reverseGeocoding));

		return manager;
	}
}