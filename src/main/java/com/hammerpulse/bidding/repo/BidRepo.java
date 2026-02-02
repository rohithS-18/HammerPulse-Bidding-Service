package com.hammerpulse.bidding.repo;

import com.hammerpulse.bidding.dto.BidDto;
import com.hammerpulse.bidding.dto.WinnerDetails;
import com.hammerpulse.bidding.entity.Bid;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.RepositoryDefinition;
import org.springframework.data.repository.query.Param;

@RepositoryDefinition(domainClass = Bid.class, idClass = Integer.class)
public interface BidRepo {
    Bid save(Bid bid);

    @Query("Select MAX(k.amount) from Bid k where k.auctionId=:auctionId")
    double findCurrentHighestBid(@Param("auctionId") int auctionId);

    public Bid findTopByAuctionIdOrderByAmountDesc(int auctionId);
}
