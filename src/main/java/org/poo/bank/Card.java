package org.poo.bank;

import lombok.Getter;
import lombok.Setter;
import org.poo.utils.Utils;

@Getter
@Setter
public class Card {
    private String cardNumber;
    private String status;
    private String email;

    public Card(final String email) {
        this.cardNumber = Utils.generateCardNumber();
        status = "active";
        this.email = email;
    }

    /**
     * this method generates a new card
     */
    public void generateNewCard() {
        this.cardNumber = Utils.generateCardNumber();
        status = "active";
    }

    /**
     * checks if the card is frozen
     *
     * @return
     */
    public boolean isFrozen() {
        return status.equals("frozen");
    }

    /**
     * checks if the card is active
     *
     * @return
     */
    public boolean isActive() {
        return status.equals("active");
    }


}

