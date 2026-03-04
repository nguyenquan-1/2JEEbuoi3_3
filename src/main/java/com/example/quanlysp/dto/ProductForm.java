package com.example.quanlysp.dto;

import jakarta.validation.constraints.*;

public class ProductForm {
    private Integer id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    @NotNull(message = "Giá sản phẩm không được để trống")
    @Min(value = 1, message = "Giá sản phẩm không được nhỏ hơn 1")
    @Max(value = 9999999, message = "Giá sản phẩm không được lớn hơn 9999999")
    private Integer price;

    @NotNull(message = "Vui lòng chọn danh mục")
    private Integer categoryId;

    // dùng để hiển thị lỗi ảnh + giữ ảnh cũ khi edit
    private String oldImage;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getPrice() { return price; }
    public void setPrice(Integer price) { this.price = price; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getOldImage() { return oldImage; }
    public void setOldImage(String oldImage) { this.oldImage = oldImage; }
}