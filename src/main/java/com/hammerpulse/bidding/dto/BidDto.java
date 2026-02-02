package com.hammerpulse.bidding.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class BidDto {
    private Integer id;
    @NotNull(message = "Amount cannot be null")
    private Double amount;
    @NotNull(message = "Bidder-id cannot be null")
    private int bidderId;
    @NotNull(message = "Auction-id cannot be null")
    private int auctionId;
    private OffsetDateTime createdAt;
}
