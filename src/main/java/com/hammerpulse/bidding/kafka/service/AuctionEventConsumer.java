package com.hammerpulse.bidding.kafka.service;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.hammerpulse.bidding.kafka.dto.AuctionStartedEvent;
import com.hammerpulse.bidding.kafka.dto.EventEnvelope;
import com.hammerpulse.bidding.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class AuctionEventConsumer {
    @Autowired
    private RedisService redisService;

    @KafkaListener(topics="auction-events", groupId = "auction-service")
    public void consumeAuctionStart(EventEnvelope<AuctionStartedEvent> event, Acknowledgment ack){
        log.info("recieved auction event "+event.getEventType()+" "+event.getEventType().equals("AUCTION_STARTED"));
        try{
            if(event.getEventType().equals("AUCTION_STARTED")) {
                log.info("Received Auction start event");
                ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                ;
                AuctionStartedEvent auctionDetails =
                        objectMapper.convertValue(
                                event.getData(), AuctionStartedEvent.class
                        );
                int auctionId = auctionDetails.getAuctionId();
                log.info("Adding auction details to redis for auction " + auctionId);
                redisService.set("auction:" + auctionId + ":status", auctionDetails.getStatus().toString());
                redisService.set("auction:" + auctionId + ":minIncrement", String.valueOf(auctionDetails.getStatus()));
                redisService.set("auction:" + auctionId + ":StartingPrice", String.valueOf(auctionDetails.getStartingPrice()));
                redisService.set("auction:" + auctionId + ":highestBidKey", String.valueOf(auctionDetails.getStartingPrice()));
                ack.acknowledge();
            }
        }catch(Exception e){
            log.error("Error while consuming auction started ",e);
        }
    }

    @KafkaListener(topics="auction-events", groupId = "auction-service")
    public void consumeAuctionEnd(EventEnvelope<AuctionStartedEvent> event, Acknowledgment ack){
        try{
            if(event.getEventType().equals("AUCTION_ENDED")) {
                log.info("Received Auction end event");
                ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                ;
                AuctionEndedEvent auctionDetails =
                        objectMapper.convertValue(
                                event.getData(), AuctionEndedEvent.class
                        );
                Long auctionId = auctionDetails.getAuctionId();
                log.info("Remove auction details from redis for auction " + auctionId);
                redisService.set("auction:" + auctionId + ":status", "ended");
                redisService.remove("auction:" + auctionId + ":minIncrement");
                redisService.remove("auction:" + auctionId + ":StartingPrice");
                redisService.remove("auction:" + auctionId + ":highestBidKey");
                ack.acknowledge();
            }
        }catch(Exception e){
            log.error("Error while consuming auction ended ",e);
        }
    }

    @KafkaListener(topics="auction-events", groupId = "auction-service")
    public void consumeAuctionCancelled(EventEnvelope<AuctionStartedEvent> event, Acknowledgment ack){
        try{
            if(event.getEventType().equals("AUCTION_CANCELLED")) {
                log.info("Received Auction cancel event");
                ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
                ;
                AuctionEndedEvent auctionDetails =
                        objectMapper.convertValue(
                                event.getData(), AuctionEndedEvent.class
                        );
                Long auctionId = auctionDetails.getAuctionId();
                log.info("Remove auction details from redis for auction " + auctionId);
                redisService.set("auction:" + auctionId + ":status", "cancelled");
                redisService.remove("auction:" + auctionId + ":minIncrement");
                redisService.remove("auction:" + auctionId + ":StartingPrice");
                redisService.remove("auction:" + auctionId + ":highestBidKey");
                ack.acknowledge();
            }
        }catch(Exception e){
            log.error("Error while consuming auction cancelled ",e);
        }
    }
}
