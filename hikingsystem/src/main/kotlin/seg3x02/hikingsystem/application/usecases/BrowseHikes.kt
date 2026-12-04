package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikeResultDto
import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto

interface BrowseHikes {
    fun browseHikes(request: BrowseHikesDto): List<BrowseHikeResultDto>
    
}
