package dev.portfolio.backend.service

import dev.portfolio.backend.dto.request.ProfilePatchRequest
import dev.portfolio.backend.dto.request.ProfileRequest
import dev.portfolio.backend.dto.response.ProfileResponse

interface ProfileService :
    PortfolioReader<ProfileResponse>,
    PortfolioWriter<ProfileRequest, ProfilePatchRequest, ProfileResponse>
