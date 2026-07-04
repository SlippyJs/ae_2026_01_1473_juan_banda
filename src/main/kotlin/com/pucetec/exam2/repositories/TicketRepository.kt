package com.pucetec.exam2.repositories

import com.pucetec.exam2.entities.TicketEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TicketRepository : JpaRepository<TicketEntity, Long> {

    fun findByPlateAndExitTimeIsNull(plate: String): TicketEntity?
}
