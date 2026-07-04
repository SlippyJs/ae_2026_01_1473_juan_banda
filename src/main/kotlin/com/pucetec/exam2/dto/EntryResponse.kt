package com.pucetec.exam2.dto

import java.time.LocalDateTime

data class EntryResponse(
    val ticketId: Long,
    val plate: String,
    val spaceCode: String,
    val entryTime: LocalDateTime
)
