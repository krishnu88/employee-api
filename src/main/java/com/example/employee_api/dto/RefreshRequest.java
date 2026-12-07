package com.example.employee_api.dto;

import lombok.Getter;
import lombok.Setter;
////since we need to generate refreshToken only when accessToken is expired, so we add the field in this.
//accessToken: The old access token, which must have expired.
//refreshToken: The refresh token, which must still be valid.
@Getter
@Setter
public class RefreshRequest {
    public String refreshToken;
    public String accessToken;
}
