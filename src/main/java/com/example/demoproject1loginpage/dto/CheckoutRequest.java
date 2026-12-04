package com.example.demoproject1loginpage.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class CheckoutRequest {
    @NotBlank @Size(max = 64) private String checkoutToken;
    public String getCheckoutToken() { return checkoutToken; }
    public void setCheckoutToken(String checkoutToken) { this.checkoutToken = checkoutToken; }
}
