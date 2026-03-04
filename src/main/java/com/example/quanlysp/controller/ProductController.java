package com.example.quanlysp.controller;

import com.example.quanlysp.dto.ProductForm;
import com.example.quanlysp.entity.Category;
import com.example.quanlysp.entity.Product;
import com.example.quanlysp.repo.CategoryRepo;
import com.example.quanlysp.repo.ProductRepo;
import com.example.quanlysp.service.StorageService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductRepo productRepo;
    private final CategoryRepo categoryRepo;
    private final StorageService storageService;

    public ProductController(ProductRepo productRepo, CategoryRepo categoryRepo, StorageService storageService) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.storageService = storageService;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        List<Product> products = (q == null || q.isBlank())
                ? productRepo.findAll()
                : productRepo.findByNameContainingIgnoreCase(q.trim());

        model.addAttribute("products", products);
        model.addAttribute("q", q == null ? "" : q);
        return "products";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("form", new ProductForm());
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("mode", "create");
        return "product-form";
    }

    @PostMapping("/create")
    public String create(
            @Valid @ModelAttribute("form") ProductForm form,
            BindingResult br,
            @RequestParam("image") MultipartFile image,
            Model model
    ) {
        // Ảnh bắt buộc khi tạo
        if (image == null || image.isEmpty()) {
            br.addError(new FieldError("form", "oldImage", "Vui lòng chọn hình ảnh"));
        } else {
            String original = image.getOriginalFilename() == null ? "" : image.getOriginalFilename();
            if (original.length() > 200) {
                br.addError(new FieldError("form", "oldImage", "Tên hình ảnh không quá 200 kí tự"));
            }
        }

        if (br.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("mode", "create");
            return "product-form";
        }

        try {
            Category c = categoryRepo.findById(form.getCategoryId()).orElseThrow();
            String stored = storageService.saveImage(image);

            Product p = new Product();
            p.setName(form.getName().trim());
            p.setPrice(form.getPrice());
            p.setCategory(c);
            p.setImage(stored);

            productRepo.save(p);
            return "redirect:/products";
        } catch (Exception e) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("mode", "create");
            model.addAttribute("serverError", e.getMessage());
            return "product-form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model) {
        Product p = productRepo.findById(id).orElseThrow();

        ProductForm form = new ProductForm();
        form.setId(p.getId());
        form.setName(p.getName());
        form.setPrice(p.getPrice());
        form.setCategoryId(p.getCategory().getId());
        form.setOldImage(p.getImage());

        model.addAttribute("form", form);
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("mode", "edit");
        model.addAttribute("currentImage", p.getImage());
        return "product-form";
    }

    @PostMapping("/edit")
    public String edit(
            @Valid @ModelAttribute("form") ProductForm form,
            BindingResult br,
            @RequestParam("image") MultipartFile image,
            Model model
    ) {
        // Ảnh không bắt buộc khi sửa, nhưng nếu chọn ảnh mới thì check tên <= 200
        if (image != null && !image.isEmpty()) {
            String original = image.getOriginalFilename() == null ? "" : image.getOriginalFilename();
            if (original.length() > 200) {
                br.addError(new FieldError("form", "oldImage", "Tên hình ảnh không quá 200 kí tự"));
            }
        }

        if (br.hasErrors()) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("mode", "edit");
            model.addAttribute("currentImage", form.getOldImage());
            return "product-form";
        }

        try {
            Product p = productRepo.findById(form.getId()).orElseThrow();
            Category c = categoryRepo.findById(form.getCategoryId()).orElseThrow();

            String img = p.getImage();

            // nếu có chọn ảnh mới => upload + xóa ảnh cũ
            if (image != null && !image.isEmpty()) {
                String newStored = storageService.saveImage(image);
                storageService.deleteIfExists(img);
                img = newStored;
            }

            p.setName(form.getName().trim());
            p.setPrice(form.getPrice());
            p.setCategory(c);
            p.setImage(img);

            productRepo.save(p);
            return "redirect:/products";
        } catch (Exception e) {
            model.addAttribute("categories", categoryRepo.findAll());
            model.addAttribute("mode", "edit");
            model.addAttribute("currentImage", form.getOldImage());
            model.addAttribute("serverError", e.getMessage());
            return "product-form";
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        Product p = productRepo.findById(id).orElseThrow();
        productRepo.delete(p);
        storageService.deleteIfExists(p.getImage());
        return "redirect:/products";
    }
}