package com.taller.library.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Configuración de Redis para cache y serialización
 */
@Configuration
@EnableCaching
public class RedisConfig {

        /**
         * Configuración del RedisTemplate para operaciones manuales con Redis
         */
        @Bean
        public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
                RedisTemplate<String, Object> template = new RedisTemplate<>();
                template.setConnectionFactory(connectionFactory);

                // Configurar serializadores
                Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer<>(
                                createObjectMapper(), Object.class);

                StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();

                // Configurar key y value serializers
                template.setKeySerializer(stringRedisSerializer);
                template.setHashKeySerializer(stringRedisSerializer);
                template.setValueSerializer(jackson2JsonRedisSerializer);
                template.setHashValueSerializer(jackson2JsonRedisSerializer);

                template.afterPropertiesSet();
                return template;
        }

        /**
         * Configuración personalizada del cache de Redis
         */
        @Bean
        public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
                return (builder) -> builder
                                .withCacheConfiguration("books",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(10))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("booksById",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(15))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("BooksBySearch",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(5))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("authors",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(20))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("genres",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(30))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                // Configuraciones de caché para usuarios
                                .withCacheConfiguration("users",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(15))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("usersById",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(20))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("usersByUsername",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(25))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("usersByEmail",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(25))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("usersBySearch",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(5))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("activeUsers",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(10))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("userFavorites",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(30))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                // Configuraciones de caché para préstamos (loans)
                                .withCacheConfiguration("loans",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(10))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("loansById",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(20))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("loansByUser",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(10))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())))
                                .withCacheConfiguration("activeLoans",
                                                RedisCacheConfiguration.defaultCacheConfig()
                                                                .entryTtl(Duration.ofMinutes(5))
                                                                .serializeKeysWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(new StringRedisSerializer()))
                                                                .serializeValuesWith(
                                                                                RedisSerializationContext.SerializationPair
                                                                                                .fromSerializer(createJsonSerializer())));
        }

        /**
         * Crea un ObjectMapper personalizado para la serialización JSON
         */
        private ObjectMapper createObjectMapper() {
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
                objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
                                ObjectMapper.DefaultTyping.NON_FINAL);
                objectMapper.registerModule(new JavaTimeModule());
                return objectMapper;
        }

        /**
         * Crea un serializador JSON personalizado para Redis
         */
        private Jackson2JsonRedisSerializer<Object> createJsonSerializer() {
                return new Jackson2JsonRedisSerializer<>(createObjectMapper(), Object.class);
        }
}