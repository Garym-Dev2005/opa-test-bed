package estate.myers.access.policy.management.config

import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer
import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.caffeine.CaffeineCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableCaching
class CacheConfig {
    // Caching suspend functions requires Caffeine's async cache.
    @Bean
    fun asyncCaffeine() = CacheManagerCustomizer<CaffeineCacheManager> { it.setAsyncCacheMode(true) }
}
