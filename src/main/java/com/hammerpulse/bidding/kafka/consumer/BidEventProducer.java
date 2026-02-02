package com.hammerpulse.bidding.kafka.consumer;

import com.hammerpulse.bidding.dto.BidDto;
import com.hammerpulse.bidding.kafka.dto.BidCreatedEvent;
import com.hammerpulse.bidding.kafka.dto.EventEnvelope;
import com.hammerpulse.bidding.mapper.BidMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
public class BidEventProducer {
    @Autowired
    private KafkaTemplate<String, EventEnvelope> kafkaTemplate;
    @Autowired
    private BidMapper bidMapper;

    public void publishBidCreated(BidDto bid){
        log.info("Received request for publishing bid created for bid "+bid.getId());
        EventEnvelope bidCreatedEvent=createEvent("BID_CREATED",bidMapper.toBidEvent(bid));
        kafkaTemplate.send("bid-events",bidCreatedEvent);
        log.info("Succesfully published event for bid created");
    }

    public <T> EventEnvelope <T> createEvent(String eventType,T data){
        return new EventEnvelope<>(
                UUID.randomUUID().toString(),
                eventType,
                Instant.now(),
                1,
                "bid-service",
                data
        );
    }
}
