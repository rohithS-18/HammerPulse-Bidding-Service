package com.hammerpulse.bidding.mapper;

import com.hammerpulse.bidding.dto.BidDto;
import com.hammerpulse.bidding.entity.Bid;
import com.hammerpulse.bidding.kafka.dto.BidCreatedEvent;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BidMapper {
    Bid toEntity(BidDto dto);

    BidDto toDto(Bid bid);

    BidCreatedEvent toBidEvent(BidDto bid);
}
