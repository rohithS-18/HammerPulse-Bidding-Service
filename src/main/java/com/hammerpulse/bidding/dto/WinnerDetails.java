package com.hammerpulse.bidding.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class WinnerDetails {
    private int bidderId;
    private double amount;
    private String finalStatus;
    public WinnerDetails(String finalStatus){
        this.finalStatus=finalStatus;
    }
}
