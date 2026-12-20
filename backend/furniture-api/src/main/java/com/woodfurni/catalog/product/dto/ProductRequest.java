package com.woodfurni.catalog.product.dto;

import com.woodfurni.catalog.product.enums.Dimensions;
import com.woodfurni.catalog.product.enums.ProductEnvironment;
import com.woodfurni.catalog.product.enums.ProductRoom;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "SKU là bắt buộc")
    private String sku;

    @NotBlank(message = "Tên là bắt buộc")
    @Size(min = 3, max = 200, message = "Tên phải từ 3 đến 200 ký tự")
    private String name;

    private String slug;

    @NotBlank(message = "Mã danh mục là bắt buộc")
    private String categoryId;

    private List<String> materialIds;

    @NotNull(message = "Môi trường là bắt buộc")
    private ProductEnvironment environment;

    private ProductRoom room;

    private Dimensions dimensions;

    @Positive(message = "Khối lượng phải lớn hơn 0")
    private BigDecimal weight;

    private String color;

    private String finish;

    @NotNull(message = "Giá là bắt buộc")
    @DecimalMin(value = "0.01", message = "Giá phải lớn hơn 0")
    private BigDecimal price;

    @DecimalMin(value = "0.0", message = "Giá khuyến mãi không được âm")
    private BigDecimal salePrice;

    @Size(min = 1, message = "Cần ít nhất một ảnh cho sản phẩm đang bán")
    private List<String> images;

    private String description;

    private String warranty;

    private String status;
}
