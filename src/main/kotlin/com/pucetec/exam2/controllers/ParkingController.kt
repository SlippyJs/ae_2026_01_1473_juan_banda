package com.pucetec.exam2.controllers

import com.pucetec.exam2.dto.EntryRequest
import com.pucetec.exam2.dto.EntryResponse
import com.pucetec.exam2.dto.ExitRequest
import com.pucetec.exam2.dto.ExitResponse
import com.pucetec.exam2.dto.ParkingSpaceResponse
import com.pucetec.exam2.mappers.ParkingSpaceMapper
import com.pucetec.exam2.mappers.TicketMapper
import com.pucetec.exam2.services.ParkingService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/parking")
class ParkingController(
    private val parkingService: ParkingService,
    private val parkingSpaceMapper: ParkingSpaceMapper,
    private val ticketMapper: TicketMapper
) {

    @GetMapping("/spaces/available")
    fun getAvailableSpaces(): ResponseEntity<List<ParkingSpaceResponse>> {
        val spaces = parkingService.getAvailableSpaces()
        return ResponseEntity.ok(parkingSpaceMapper.toResponseList(spaces))
    }

    @PostMapping("/entry")
    fun registerEntry(@RequestBody request: EntryRequest): ResponseEntity<EntryResponse> {
        val ticket = parkingService.registerEntry(request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketMapper.toEntryResponse(ticket))
    }

    @PostMapping("/exit")
    fun registerExit(@RequestBody request: ExitRequest): ResponseEntity<ExitResponse> {
        val ticket = parkingService.registerExit(request)
        return ResponseEntity.ok(ticketMapper.toExitResponse(ticket))
    }
}
