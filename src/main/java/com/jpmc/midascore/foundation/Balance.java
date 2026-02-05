package com.jpmc.midascore.foundation;

public class Balance {
    private Long userId;
    private String name;
    private float balance;

    public Balance() {
    }

    public Balance(Long userId, String name, float balance) {
        this.userId = userId;
        this.name = name;
        this.balance = balance;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getBalance() {
        return balance;
    }

    public void setBalance(float balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        // DO NOT MODIFY - required for verification
        return String.format("Balance[userId=%d, name='%s', balance=%f]", userId, name, balance);
    }
}