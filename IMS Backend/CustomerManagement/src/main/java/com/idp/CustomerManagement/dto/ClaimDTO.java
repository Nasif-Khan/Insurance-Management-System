package com.idp.CustomerManagement.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ClaimDTO {

    private Double claimAmount;
    private String description;

}
