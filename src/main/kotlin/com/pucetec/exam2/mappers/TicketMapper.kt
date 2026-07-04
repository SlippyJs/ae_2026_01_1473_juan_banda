package com.pucetec.exam2.mappers

import com.pucetec.exam2.dto.EntryResponse
import com.pucetec.exam2.dto.ExitResponse
import com.pucetec.exam2.entities.TicketEntity
import org.springframework.stereotype.Component

@Component
class TicketMapper {

    fun toEntryResponse(ticket: TicketEntity): EntryResponse =
        EntryResponse(
            ticketId = ticket.id,
            plate = ticket.plate,
            spaceCode = ticket.parkingSpace.code,
            entryTime = ticket.entryTime
        )

    fun toExitResponse(ticket: TicketEntity): ExitResponse =
        ExitResponse(
            ticketId = ticket.id,
            plate = ticket.plate,
            spaceCode = ticket.parkingSpace.code,
            entryTime = ticket.entryTime,
            exitTime = ticket.exitTime
                ?: throw IllegalStateException("El ticket ${ticket.id} no tiene hora de salida registrada")
        )
}
