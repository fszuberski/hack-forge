package com.fszuberski.cardholds;

import java.util.HashMap;
import java.util.UUID;

public class Card {

    private Balance balance;

    public Card(long initialBalance) {
        this.balance = new Balance(initialBalance, 0, new HashMap<>());
    }

    public Result reserve(UUID id, long amount) {

        if (balance.fundsAvailable() < amount) {
            return new Result(Decision.DECLINED, balance);
        }

        var newHolds = new HashMap<>(balance.holds());
        newHolds.put(id, amount);
        balance = new Balance(balance.available(), balance.hold() + amount, newHolds);

        return new Result(Decision.ACCEPTED, balance);
    }

    public Result release(UUID id) {
        if (!balance.holds().containsKey(id)) {
            return new Result(Decision.DECLINED, balance);
        }

        var hold = balance.holds().get(id);
        var newHolds = new HashMap<>(balance.holds());
        newHolds.remove(id);
        balance = new Balance(balance.available(), balance.hold() - hold, newHolds);

        return new Result(Decision.ACCEPTED, balance);
    }
}
