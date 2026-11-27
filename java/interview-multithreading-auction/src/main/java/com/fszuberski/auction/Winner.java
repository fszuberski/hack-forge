package com.fszuberski.auction;

import java.util.UUID;

public record Winner(UUID bidder, int price) {
}
