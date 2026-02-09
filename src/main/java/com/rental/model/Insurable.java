package com.rental.model;

public interface Insurable {    
    double defaultInsurancePercentage = 10;
    double calculateInsuranceCost(int days);
    double getInsurancePercentage();
}