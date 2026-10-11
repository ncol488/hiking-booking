package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.BrowseHikesDto
import seg3x02.hikingsystem.application.dtos.queries.CreateHikeDto

interface BrowseHikes {
    fun browseHikes(request: BrowseHikesDto)

}
