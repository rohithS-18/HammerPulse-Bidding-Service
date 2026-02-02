package com.hammerpulse.bidding.service;

import com.hammerpulse.bidding.dto.AuctionDto;
import com.hammerpulse.bidding.dto.BidCreatedDomainEvent;
import com.hammerpulse.bidding.dto.BidDto;
import com.hammerpulse.bidding.dto.WinnerDetails;
import com.hammerpulse.bidding.entity.Bid;
import com.hammerpulse.bidding.exception.InValidBidException;
import com.hammerpulse.bidding.kafka.consumer.BidEventProducer;
import com.hammerpulse.bidding.mapper.BidMapper;
import com.hammerpulse.bidding.repo.BidRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
public class BidService {
    @Autowired
    private JWTService jwtService;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private BidRepo bidRepo;
    @Autowired
    private BidMapper bidMapper;
    @Autowired
    private RedisService redisService;
    @Autowired
    private DefaultRedisScript<Long> validateAndPlaceBidScript;
    @Autowired
    private RedisTemplate<String,String> redisTemplate;
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    @Autowired
    private BidEventProducer bidEventProducer;

    @Transactional
    public BidDto createBid(BidDto bidDto){
        long bidPlaceStatus=validateAndPlaceBid(bidDto);
        log.info("Status received fom lua script");
        if(bidPlaceStatus==-1){
            log.info("Auction not live");
            throw new InValidBidException("Auction not live");
        }else if(bidPlaceStatus==0){
            log.info("Bid amount is too less");
            throw new InValidBidException("Bid amount is too less");
        }else if(bidPlaceStatus==-2){
            AuctionDto auctionDetails=getAuctionDetails(bidDto.getAuctionId());
            if(auctionDetails.getStatus()==null || auctionDetails.getMinInc()==0 || auctionDetails.getStartingPrice()==0){
                throw new InValidBidException("Auction data missing");
            }
            int auctionId=auctionDetails.getId();
            redisService.set("auction:"+auctionId+":status",auctionDetails.getStatus().toString());
            redisService.set("auction:"+auctionId+":minIncrement",String.valueOf(auctionDetails.getMinInc()));
            redisService.set("auction:"+auctionId+":StartingPrice",String.valueOf(auctionDetails.getStartingPrice()));
            bidPlaceStatus=validateAndPlaceBid(bidDto);
            if(bidPlaceStatus!=1){
                throw new InValidBidException("Bid was not created");
            }
        }
        if(bidPlaceStatus==1) {
            log.info("Valid Bid, adding it to db");
            Bid bid = bidRepo.save(bidMapper.toEntity(bidDto));
            bidDto=bidMapper.toDto(bid);
            applicationEventPublisher.publishEvent(new BidCreatedDomainEvent(bidMapper.toDto(bid)));
            return bidDto;
        }
        return null;
    }
    public long validateAndPlaceBid(BidDto bidDto){
        int auctionId=bidDto.getAuctionId();
        return redisTemplate.execute(validateAndPlaceBidScript, List.of(
                "auction:"+auctionId+":highestBidKey",
                "auction:"+auctionId+":status",
                "auction:"+auctionId+":minIncrement",
                "auction:"+auctionId+":StartingPrice"
        ),bidDto.getAmount().toString());
    }
    public AuctionDto getAuctionDetails(int auctionId){
        log.info("Fetching auction details from auction-service");
        HttpHeaders headers=new HttpHeaders();
        headers.setBearerAuth(jwtService.generateToken());
        HttpEntity<Void> entity=new HttpEntity<>(headers);
        ResponseEntity<AuctionDto> auctionDetails=restTemplate.exchange(
                "http://AUCTION-SERVICE/auction/"+auctionId,
                HttpMethod.GET,
                entity,
                AuctionDto.class
        );
        return auctionDetails.getBody();
    }

    @TransactionalEventListener(phase= TransactionPhase.AFTER_COMMIT)
    public void handleCreateBid(BidCreatedDomainEvent bidCreatedDomainEvent){
        log.info("Entering after successful commit of new bid "+bidCreatedDomainEvent.bidDto().getId());
        bidEventProducer.publishBidCreated(bidCreatedDomainEvent.bidDto());
    }

    public WinnerDetails getFinalAuctionDetails(int auctionId) {
        log.info("Getting data for finializing auction");
        log.info("Setting redis auction status to ended "+auctionId);
        redisService.set("auction:"+auctionId+":status","ended");
        WinnerDetails winnerDetails=new WinnerDetails();
        Bid winningBid=bidRepo.findTopByAuctionIdOrderByAmountDesc(auctionId);
        if(winningBid==null || winningBid.getBidderId()==0 || winningBid.getAmount()<=0.0){
            log.info("Invalid auction details set status to failed");
            winnerDetails.setFinalStatus("failed");
        }
        else{
            winnerDetails.setBidderId(winningBid.getBidderId());
            winnerDetails.setAmount(winningBid.getAmount());
            winnerDetails.setFinalStatus("Success");
        }
        return winnerDetails;
    }
}
