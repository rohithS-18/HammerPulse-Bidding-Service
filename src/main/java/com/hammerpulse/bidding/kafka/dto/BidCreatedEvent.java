package com.hammerpulse.bidding.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BidCreatedEvent {
    private Integer id;
    private Double amount;
    private int bidderId;
    private int auctionId;
    private OffsetDateTime createdAt;
}
