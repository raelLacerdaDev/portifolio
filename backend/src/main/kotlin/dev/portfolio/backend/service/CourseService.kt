package dev.portfolio.backend.service

import dev.portfolio.backend.dto.request.CoursePatchRequest
import dev.portfolio.backend.dto.request.CourseRequest
import dev.portfolio.backend.dto.response.CourseResponse

interface CourseService :
    PortfolioReader<CourseResponse>,
    PortfolioWriter<CourseRequest, CoursePatchRequest, CourseResponse>
