package com.hammerpulse.bidding.dto;

import com.hammerpulse.bidding.enums.AUCTION_STATUS;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuctionDto {
    private int id;
    private String title;
    private String description;
    private int startingPrice;
    private int minInc;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer sellerId;
    private AUCTION_STATUS status;
}
