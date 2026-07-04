package com.pucetec.exam2.services

import com.pucetec.exam2.dto.EntryRequest
import com.pucetec.exam2.dto.ExitRequest
import com.pucetec.exam2.entities.ParkingSpaceEntity
import com.pucetec.exam2.entities.SpaceStatus
import com.pucetec.exam2.entities.TicketEntity
import com.pucetec.exam2.exceptions.ParkingSpaceNotFoundException
import com.pucetec.exam2.exceptions.SpaceAlreadyOccupiedException
import com.pucetec.exam2.exceptions.TicketNotFoundException
import com.pucetec.exam2.repositories.ParkingSpaceRepository
import com.pucetec.exam2.repositories.TicketRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDateTime

class ParkingServiceTest {

    private val parkingSpaceRepository = mockk<ParkingSpaceRepository>()
    private val ticketRepository = mockk<TicketRepository>()
    private lateinit var parkingService: ParkingService

    @BeforeEach
    fun setUp() {
        parkingService = ParkingService(parkingSpaceRepository, ticketRepository)
    }

    @Test
    fun `getAvailableSpaces returns spaces with DISPONIBLE status`() {
        val space = ParkingSpaceEntity(id = 1L, code = "A1", status = SpaceStatus.DISPONIBLE)
        every { parkingSpaceRepository.findByStatus(SpaceStatus.DISPONIBLE) } returns listOf(space)

        val result = parkingService.getAvailableSpaces()

        assertEquals(1, result.size)
        assertEquals("A1", result[0].code)
    }

    @Test
    fun `registerEntry throws ParkingSpaceNotFoundException when space does not exist`() {
        every { parkingSpaceRepository.findByCode("Z9") } returns null

        val request = EntryRequest(plate = "ABC-123", spaceCode = "Z9")

        assertThrows(ParkingSpaceNotFoundException::class.java) {
            parkingService.registerEntry(request)
        }
    }

    @Test
    fun `registerEntry throws SpaceAlreadyOccupiedException when space is already occupied`() {
        val space = ParkingSpaceEntity(id = 1L, code = "A1", status = SpaceStatus.OCUPADO)
        every { parkingSpaceRepository.findByCode("A1") } returns space

        val request = EntryRequest(plate = "ABC-123", spaceCode = "A1")

        assertThrows(SpaceAlreadyOccupiedException::class.java) {
            parkingService.registerEntry(request)
        }
    }

    @Test
    fun `registerEntry occupies space and creates ticket on happy path`() {
        val space = ParkingSpaceEntity(id = 1L, code = "A1", status = SpaceStatus.DISPONIBLE)
        val savedTicket = TicketEntity(
            id = 10L,
            plate = "ABC-123",
            entryTime = LocalDateTime.now(),
            exitTime = null,
            parkingSpace = space
        )

        every { parkingSpaceRepository.findByCode("A1") } returns space
        every { parkingSpaceRepository.save(any()) } returns space
        every { ticketRepository.save(any()) } returns savedTicket

        val request = EntryRequest(plate = "ABC-123", spaceCode = "A1")
        val result = parkingService.registerEntry(request)

        assertEquals(SpaceStatus.OCUPADO, space.status)
        assertEquals(10L, result.id)
        assertEquals("ABC-123", result.plate)
        verify { parkingSpaceRepository.save(space) }
        verify { ticketRepository.save(any()) }
    }

    @Test
    fun `registerExit throws TicketNotFoundException when no open ticket exists`() {
        every { ticketRepository.findByPlateAndExitTimeIsNull("XYZ-999") } returns null

        val request = ExitRequest(plate = "XYZ-999")

        assertThrows(TicketNotFoundException::class.java) {
            parkingService.registerExit(request)
        }
    }

    @Test
    fun `registerExit closes ticket and frees space on happy path`() {
        val space = ParkingSpaceEntity(id = 1L, code = "A1", status = SpaceStatus.OCUPADO)
        val ticket = TicketEntity(
            id = 10L,
            plate = "ABC-123",
            entryTime = LocalDateTime.now().minusHours(1),
            exitTime = null,
            parkingSpace = space
        )

        every { ticketRepository.findByPlateAndExitTimeIsNull("ABC-123") } returns ticket
        every { parkingSpaceRepository.save(any()) } returns space
        every { ticketRepository.save(any()) } returns ticket

        val request = ExitRequest(plate = "ABC-123")
        val result = parkingService.registerExit(request)

        assertEquals(SpaceStatus.DISPONIBLE, space.status)
        assertNotNull(result.exitTime)
        verify { parkingSpaceRepository.save(space) }
        verify { ticketRepository.save(ticket) }
    }
}
