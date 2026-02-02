-- KEYS:
-- 1 = highestBidKey
-- 2 = auctionStatusKey
-- 3 = minIncrementKey
-- 4 = startingPriceKey

-- ARGV:
-- 1 = incomingBid (long, cents)

-- Step 1: Check auction status
local status = redis.call('GET', KEYS[2])
if not status then
    return -2 -- auction data missing
end

if status ~= 'LIVE' then
    return -1 -- auction not live
end

-- Step 2: Load rules
local minIncrement = redis.call('GET', KEYS[3])
local startingPrice = redis.call('GET', KEYS[4])

if not minIncrement or not startingPrice then
    return -2 -- invalid auction state
end

minIncrement = tonumber(minIncrement)
startingPrice = tonumber(startingPrice)

-- Step 3: Get current highest bid
local currentHighest = redis.call('GET', KEYS[1])
local incoming = tonumber(ARGV[1])

-- Step 4: First bid case
if not currentHighest then
    if incoming >= startingPrice then
        redis.call('SET', KEYS[1], incoming)
        return 1
    else
        return 0
    end
end

currentHighest = tonumber(currentHighest)

-- Step 5: Normal bid case
if incoming >= (currentHighest + minIncrement) then
    redis.call('SET', KEYS[1], incoming)
    return 1
else
    return 0
end
