package com.woodfurni.catalog.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialRequest {

    @NotBlank(message = "Tên là bắt buộc")
    @Size(min = 2, max = 100, message = "Tên phải từ 2 đến 100 ký tự")
    private String name;

    @NotBlank(message = "Mã là bắt buộc")
    @Pattern(regexp = "^[A-Z0-9_]{2,10}$", message = "Mã phải gồm 2-10 ký tự chữ in hoa, số hoặc gạch dưới (ví dụ: OAK, WALNUT, TEAK)")
    private String code;

    private String description;
}
