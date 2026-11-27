package dev.portfolio.backend.service

import dev.portfolio.backend.dto.request.ExperiencePatchRequest
import dev.portfolio.backend.dto.request.ExperienceRequest
import dev.portfolio.backend.dto.response.ExperienceResponse

interface ExperienceService :
    PortfolioReader<ExperienceResponse>,
    PortfolioWriter<ExperienceRequest, ExperiencePatchRequest, ExperienceResponse>
