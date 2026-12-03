package com.fszuberski.ratelimiter;

public record Result(Decision decision, int permitsLeft) {

}
