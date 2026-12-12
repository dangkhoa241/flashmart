-- KEYS[1] = the stock key, e.g. "event:7:stock"
-- returns: 1 = reserved, 0 = sold out, -1 = key missing (event not found)

local stock = tonumber(redis.call('GET', KEYS[1]))
-- TODO: if stock is nil, return -1
if stock == nil then
    return -1
end
-- TODO: if stock <= 0, return 0
if stock <= 0 then
    return 0
end
-- TODO: decrement the key with redis.call('DECR', KEYS[1]), then return 1
redis.call('DECR', KEYS[1])
return 1