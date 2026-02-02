package com.hammerpulse.bidding.kafka.dto;

import com.hammerpulse.bidding.enums.AUCTION_STATUS;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuctionStartedEvent {
    private int auctionId;
    private int sellerId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int startingPrice;
    private int minInc;
    private AUCTION_STATUS status;
}
