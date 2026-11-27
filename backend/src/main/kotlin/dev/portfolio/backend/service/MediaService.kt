package dev.portfolio.backend.service

import dev.portfolio.backend.dto.request.MediaPatchRequest
import dev.portfolio.backend.dto.request.MediaRequest
import dev.portfolio.backend.dto.response.MediaResponse

interface MediaService :
    PortfolioReader<MediaResponse>,
    PortfolioWriter<MediaRequest, MediaPatchRequest, MediaResponse>
