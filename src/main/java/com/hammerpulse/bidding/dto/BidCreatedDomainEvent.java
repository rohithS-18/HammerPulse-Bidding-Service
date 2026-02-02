package com.hammerpulse.bidding.dto;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record BidCreatedDomainEvent(BidDto bidDto) {

}
