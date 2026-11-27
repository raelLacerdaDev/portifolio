package dev.portfolio.backend.service

import dev.portfolio.backend.dto.request.ProjectPatchRequest
import dev.portfolio.backend.dto.request.ProjectRequest
import dev.portfolio.backend.dto.response.ProjectResponse

interface ProjectService :
    PortfolioReader<ProjectResponse>,
    PortfolioWriter<ProjectRequest, ProjectPatchRequest, ProjectResponse>
