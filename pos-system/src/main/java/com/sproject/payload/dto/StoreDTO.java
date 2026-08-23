package com.sproject.payload.dto;

import com.sproject.domain.StoreStatus;
import com.sproject.modal.StoreContact;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StoreDTO {


    private Long id;

    private String brand;

    private UserDto storeAdmin;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private  String description;

    private String storeType;

    private StoreStatus status;

    private StoreContact contact = new StoreContact();

}
