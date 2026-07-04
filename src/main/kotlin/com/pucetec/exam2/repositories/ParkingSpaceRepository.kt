package com.pucetec.exam2.repositories

import com.pucetec.exam2.entities.ParkingSpaceEntity
import com.pucetec.exam2.entities.SpaceStatus
import org.springframework.data.jpa.repository.JpaRepository

interface ParkingSpaceRepository : JpaRepository<ParkingSpaceEntity, Long> {

    fun findByCode(code: String): ParkingSpaceEntity?

    fun findByStatus(status: SpaceStatus): List<ParkingSpaceEntity>
}
