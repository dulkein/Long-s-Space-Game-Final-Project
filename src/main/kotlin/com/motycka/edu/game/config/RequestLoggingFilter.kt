package com.motycka.edu.game.config

import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.*

private val logger = KotlinLogging.logger {}

@Component
class RequestLoggingFilter : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")

        if (authHeader != null) {
            val authType = authHeader.substringBefore(" ")
            val credentials = authHeader.substringAfter(" ", "")

            if (authType == "Basic" && credentials.isNotEmpty()) {
                try {
                    val decoded = String(Base64.getDecoder().decode(credentials))
                    val username = decoded.substringBefore(":")
                    logger.info { "🔐 AUTH REQUEST: ${request.method} ${request.requestURI} - User: '$username'" }
                } catch (e: Exception) {
                    logger.warn { "⚠️  Invalid Base64 in Authorization header for ${request.requestURI}" }
                }
            } else {
                logger.info { "🔐 AUTH REQUEST: ${request.method} ${request.requestURI} - Auth type: $authType" }
            }
        } else {
            logger.debug { "📭 NO AUTH: ${request.method} ${request.requestURI}" }
        }

        filterChain.doFilter(request, response)

        if (response.status == 401) {
            logger.warn { "❌ AUTH FAILED: ${request.method} ${request.requestURI} - Returned 401" }
        } else if (response.status == 200 && authHeader != null) {
            logger.info { "✅ AUTH SUCCESS: ${request.method} ${request.requestURI} - Returned ${response.status}" }
        }
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        // Don't log static resources
        val path = request.requestURI
        return path.endsWith(".js") ||
               path.endsWith(".css") ||
               path.endsWith(".html") ||
               path.endsWith(".ico") ||
               path.startsWith("/h2-console")
    }
}
