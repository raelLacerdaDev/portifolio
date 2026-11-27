package dev.portfolio.backend.config

import dev.portfolio.backend.exception.BusinessRuleException
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import org.springframework.data.domain.Pageable
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration(proxyBeanMethods = false)
class PaginationConfig(
    @Value("\${spring.data.web.pageable.page-parameter:page}") private val pageParameter: String,
) : WebMvcConfigurer {
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(object : HandlerInterceptor {
            override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
                if (handler is HandlerMethod && handler.methodParameters.any { it.parameterType == Pageable::class.java }) {
                    val page = request.getParameter(pageParameter)
                    if (page != null && (page.toIntOrNull() ?: -1) < 0) {
                        throw BusinessRuleException("Informe um número de página inteiro entre 0 e ${Int.MAX_VALUE}.")
                    }
                }
                return true
            }
        })
    }
}
