package com.hammerpulse.bidding.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
public class BidCreatedEvent {
    private Integer id;
    private Double amount;
    private int bidderId;
    private int auctionId;
    private OffsetDateTime createdAt;
}
