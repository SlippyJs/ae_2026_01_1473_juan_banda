package com.pucetec.exam2.services

import com.pucetec.exam2.dto.EntryRequest
import com.pucetec.exam2.dto.ExitRequest
import com.pucetec.exam2.entities.SpaceStatus
import com.pucetec.exam2.entities.TicketEntity
import com.pucetec.exam2.exceptions.ParkingSpaceNotFoundException
import com.pucetec.exam2.exceptions.SpaceAlreadyOccupiedException
import com.pucetec.exam2.exceptions.TicketNotFoundException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class ParkingService(
    private val parkingSpaceRepository: ParkingSpaceRepository,
    private val ticketRepository: TicketRepository
) {

    private val logger = LoggerFactory.getLogger(ParkingService::class.java)

    fun getAvailableSpaces() =
        parkingSpaceRepository.findByStatus(SpaceStatus.DISPONIBLE)

    fun registerEntry(request: EntryRequest): TicketEntity {
        logger.info("Registrando entrada para placa {} en espacio {}", request.plate, request.spaceCode)

        val space = parkingSpaceRepository.findByCode(request.spaceCode)
            ?: throw ParkingSpaceNotFoundException("No existe el espacio con código ${request.spaceCode}")

        if (space.status == SpaceStatus.OCUPADO) {
            throw SpaceAlreadyOccupiedException("El espacio ${request.spaceCode} ya está ocupado")
        }

        space.status = SpaceStatus.OCUPADO
        parkingSpaceRepository.save(space)

        val ticket = TicketEntity(
            plate = request.plate,
            entryTime = LocalDateTime.now(),
            exitTime = null,
            parkingSpace = space
        )

        val savedTicket = ticketRepository.save(ticket)
        logger.info("Entrada registrada. Ticket {} creado en espacio {}", savedTicket.id, space.code)
        return savedTicket
    }

    fun registerExit(request: ExitRequest): TicketEntity {
        logger.info("Registrando salida para placa {}", request.plate)

        val ticket = ticketRepository.findByPlateAndExitTimeIsNull(request.plate)
            ?: throw TicketNotFoundException("No existe un ticket abierto para la placa ${request.plate}")

        ticket.exitTime = LocalDateTime.now()

        val space = ticket.parkingSpace
        space.status = SpaceStatus.DISPONIBLE
        parkingSpaceRepository.save(space)

        val savedTicket = ticketRepository.save(ticket)
        logger.info("Salida registrada. Ticket {} cerrado, espacio {} liberado", savedTicket.id, space.code)
        return savedTicket
    }
}
