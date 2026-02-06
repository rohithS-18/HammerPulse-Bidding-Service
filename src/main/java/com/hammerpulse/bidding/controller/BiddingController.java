package com.hammerpulse.bidding.controller;

import com.hammerpulse.bidding.dto.BidDto;
import com.hammerpulse.bidding.dto.WinnerDetails;
import com.hammerpulse.bidding.kafka.service.BidEventProducer;
import com.hammerpulse.bidding.service.BidService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
public class BiddingController {
    @Autowired
    private BidService bidService;
    @Autowired
    private BidEventProducer bidEventProducer;

    @PostMapping("/bid")
    public ResponseEntity<BidDto> bid(@RequestBody BidDto bid){
        log.info("Create bid request received for auction-id "+bid.getAuctionId()+" and bidder Id is "+bid.getBidderId());
        return ResponseEntity.ok().body(bidService.createBid(bid));
    }

    @GetMapping("/getFinalAuctionDetails/{id}")
    public ResponseEntity<WinnerDetails> getFinalAuctionDetails(@PathVariable("id") int auctionId){
        return ResponseEntity.ok(bidService.getFinalAuctionDetails(auctionId));
    }

    @GetMapping("/dummyBid")
    public ResponseEntity<?> publishDummyBid(){
        bidEventProducer.publishdummyBidCreated();
        return ResponseEntity.ok("success");
    }

}
