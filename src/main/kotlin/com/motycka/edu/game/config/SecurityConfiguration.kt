package com.motycka.edu.game.config

import com.motycka.edu.game.account.AccountService
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.NoOpPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfiguration(private val userService: AccountService) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .cors { it.configurationSource(corsConfigurationSource()) }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { auth ->
                // Permit all static resources and HTML pages (no auth required)
                auth.requestMatchers("/", "/index.html", "/*.html", "/styles.css", "/js/**", "/components/**", "/static/**").permitAll()
                // Permit registration endpoint
                auth.requestMatchers(HttpMethod.POST, "/api/accounts").permitAll()
                // All other requests require authentication
                auth.anyRequest().authenticated()
            }
            .httpBasic { httpBasic ->
                httpBasic.authenticationEntryPoint(NoPopupBasicAuthenticationEntryPoint())
            }
            .logout { logout ->
                logout.permitAll()
            }

        return http.build()
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        configuration.allowedOrigins = listOf("*")
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
        configuration.allowedHeaders = listOf("*")
        configuration.allowCredentials = false

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }

    /**
     * Custom authentication entry point that returns 401 without WWW-Authenticate header
     * This prevents the browser from showing its native login popup dialog
     */
    class NoPopupBasicAuthenticationEntryPoint : AuthenticationEntryPoint {
        override fun commence(
            request: HttpServletRequest,
            response: HttpServletResponse,
            authException: AuthenticationException
        ) {
            logger.warn { "Authentication failed for ${request.requestURI}: ${authException.message}" }
            logger.debug { "Auth exception details: ${authException.javaClass.simpleName}" }
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized")
        }
    }

    @Bean
    fun userDetailsService() = UserDetailsService { username ->
        logger.info { "UserDetailsService: Loading user '$username'" }

        val user = userService.getByUsername(username)

        if (user == null) {
            logger.warn { "UserDetailsService: User '$username' not found in database" }
            throw UsernameNotFoundException("User not found: $username")
        }

        logger.info { "UserDetailsService: User '$username' found with id=${user.id}" }
        logger.debug { "UserDetailsService: Password stored (hashed): ${user.password.take(20)}..." }

        User.builder()
            .username(user.username)
            .password(user.password)
            .roles("USER")
            .build()
    }

    @Bean
    @Suppress("DEPRECATION")
    fun passwordEncoder(): PasswordEncoder {
        logger.info { "🔑 Using NoOpPasswordEncoder (plain text passwords - FOR DEVELOPMENT ONLY)" }
        return object : PasswordEncoder by NoOpPasswordEncoder.getInstance() {
            override fun matches(rawPassword: CharSequence?, encodedPassword: String?): Boolean {
                val result = NoOpPasswordEncoder.getInstance().matches(rawPassword, encodedPassword)
                logger.debug { "🔐 Password comparison: provided='$rawPassword', stored='$encodedPassword', match=$result" }
                return result
            }
        }
    }

    companion object {
        private val logger = KotlinLogging.logger { }
    }
}
