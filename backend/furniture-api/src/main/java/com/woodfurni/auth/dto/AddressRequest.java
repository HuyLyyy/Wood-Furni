package com.woodfurni.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Address request payload for creating/updating user addresses.
 * Embedded inside User document.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequest {

    private String id;

    private String label;

    @NotBlank(message = "Địa chỉ là bắt buộc")
    private String line1;

    @NotBlank(message = "Phường/xã là bắt buộc")
    private String ward;

    @NotBlank(message = "Quận/huyện là bắt buộc")
    private String district;

    @NotBlank(message = "Tỉnh/thành phố là bắt buộc")
    private String city;

    @NotBlank(message = "Số điện thoại là bắt buộc")
    private String phone;

    private Boolean isDefault;
}
