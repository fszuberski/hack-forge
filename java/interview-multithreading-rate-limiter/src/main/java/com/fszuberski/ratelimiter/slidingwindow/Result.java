package com.fszuberski.ratelimiter.slidingwindow;

public record Result(Decision decision, int quotaLeft) {

}
