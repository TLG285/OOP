package org.poo.entities;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.ExchangeInput;

@Getter
@Setter
public class ExchangeRate {
    String from;
    String to;
    double rate;

    public ExchangeRate(ExchangeInput exchangeRates) {
        from = exchangeRates.getFrom();
        to = exchangeRates.getTo();
        rate = exchangeRates.getRate();
    }
}
