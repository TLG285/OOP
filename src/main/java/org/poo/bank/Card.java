package org.poo.bank;

import lombok.Getter;
import lombok.Setter;
import org.poo.utils.Utils;

@Getter
@Setter
public class Card {
    String cardNumber;
    String status;
    public Card() {
        this.cardNumber = Utils.generateCardNumber();
        status = "active";
    }
    public void generateNewCard() {
        this.cardNumber = Utils.generateCardNumber();
        status = "active";
    }
    public boolean isFrozen(){
        return status.equals("frozen");
    }
    public boolean isActive(){
        return status.equals("active");
    }
    public boolean hasWarning(){
        return status.equals("warning");
    }


}

