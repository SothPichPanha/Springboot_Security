package com.database.demo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;



@Controller
public class ProductController {
    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
        
    //list products
    @GetMapping("/")
        public String getProducts(Model model) {
            List<ProductEntity> productEntity = productRepository.findAll();
            
            model.addAttribute("title", "ProductList");
            model.addAttribute("products", productEntity); 
            model.addAttribute("content", "fragments/listproduct");
            model.addAttribute("name_fragment", "listproduct");
            return "products";
        }
        
    // create product form
    @GetMapping("/createproduct")
    public String createproduct(Model model) {
        model.addAttribute("title", "Create Product");
        model.addAttribute("content", "fragments/form");
        model.addAttribute("name_fragment", "form");
        model.addAttribute("productForm", new ProductDto());
        return "products";
    }
@GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("title", "Login");
        model.addAttribute("content", "login");
        model.addAttribute("name_fragment", "loginFragment");
        return "login";
    }
private String pathUpload = "images/";

    @PostMapping("/save-product")
    public String saveProduct(@Valid @ModelAttribute("productForm") ProductDto productForm,
                            BindingResult bindingResult,
                            Model model) {

        if (bindingResult.hasErrors()) {
            // return to form with error message
            System.err.println("why error");
            System.out.println(bindingResult.getAllErrors());
            if (productForm.getImage().isEmpty()) {
                bindingResult.rejectValue("image", "error.productForm", "Image is required.");
            }
            model.addAttribute("title", "save-product");
            model.addAttribute("content", "fragments/form");
            model.addAttribute("name_fragment", "form");

            return "products";
        }

    ProductEntity product;

    if (productForm.getId() != null) {
        product = productRepository.findById(productForm.getId())
                                .orElse(new ProductEntity());
    } else {
        product = new ProductEntity();
    }

    product.name = productForm.getName();
    product.price = productForm.getPrice();
    product.description = productForm.getDescription();

    MultipartFile image = productForm.getImage();
    String imageUrl = "";

    if (image != null && !image.isEmpty()) {
        try {
            Path pathImage = Paths.get(pathUpload + image.getOriginalFilename());
            Files.createDirectories(pathImage.getParent());
            Files.write(pathImage, image.getBytes());
            imageUrl = "/files/" + image.getOriginalFilename();
        } catch (Exception e) { }
    }

    product.imagePath = imageUrl;
    productRepository.save(product);

    return "redirect:/";
}
    @GetMapping("/files/{file:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable("file") String filename){
        try{
            Path imageFile = Paths.get(pathUpload).resolve(filename);
            Resource resource = new UrlResource((imageFile.toUri()));
            if (resource.exists() || resource.isReadable()) {
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=\""+resource.getFilename()).body(resource);
                
            }

            }catch(Exception e){
        }
        return ResponseEntity.badRequest().build();
    }
    
    //edit

    @GetMapping("/product/edit/{id}")
    public String editProduct(@PathVariable("id") Long id,Model model){
        ProductEntity product = productRepository.findById(id).orElseThrow(()-> new RuntimeException("Product not found"));
        model.addAttribute("titleheader", "Create Product");
        model.addAttribute("content", "fragments/form");
        model.addAttribute("name_fragment", "form");
        ProductDto productDto = new ProductDto();
        productDto.setId(product.id);
        productDto.setName(product.name);
        productDto.setDescription(product.description);
        productDto.setPrice(product.price);
        model.addAttribute("productForm",productDto);
        return "products";
    }

    @PostMapping("/product/delete/{id}")
        public String deleteProduct(@PathVariable("id") Long id, Model model) {
            ProductEntity productEntity = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
            if(productEntity.imagePath != null){
                try {
                    Path file = Paths.get(pathUpload + productEntity.imagePath.substring("/files/".length()));
                    Files.deleteIfExists(file);
                } catch (Exception e) {
                }
            }
            productRepository.delete(productEntity);
            return "redirect:/";
    }
    
}