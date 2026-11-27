package dev.portfolio.backend.service

import dev.portfolio.backend.dto.request.SkillPatchRequest
import dev.portfolio.backend.dto.request.SkillRequest
import dev.portfolio.backend.dto.response.SkillResponse

interface SkillService :
    PortfolioReader<SkillResponse>,
    PortfolioWriter<SkillRequest, SkillPatchRequest, SkillResponse>
