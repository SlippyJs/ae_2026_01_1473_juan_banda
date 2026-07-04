package com.pucetec.exam2.mappers

import com.pucetec.exam2.dto.ParkingSpaceResponse
import com.pucetec.exam2.entities.ParkingSpaceEntity
import org.springframework.stereotype.Component

@Component
class ParkingSpaceMapper {

    fun toResponse(entity: ParkingSpaceEntity): ParkingSpaceResponse =
        ParkingSpaceResponse(
            id = entity.id,
            code = entity.code,
            status = entity.status.name
        )

    fun toResponseList(entities: List<ParkingSpaceEntity>): List<ParkingSpaceResponse> =
        entities.map { toResponse(it) }
}
