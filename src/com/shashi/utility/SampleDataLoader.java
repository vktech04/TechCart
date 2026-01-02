package com.shashi.utility;

import java.io.FileInputStream;
import java.io.InputStream;

import com.shashi.service.impl.ProductServiceImpl;

public class SampleDataLoader {
        public static void main(String[] args) {
                ProductServiceImpl productService = new ProductServiceImpl();

                try {
                        // Sample Product 1: Laptop
                        InputStream laptopImage = new FileInputStream("WebContent/images/laptop.png");
                        String status1 = productService.addProduct("Dell Inspiron 15", "laptop",
                                        "Powerful laptop for work and gaming", 75000.0, 10, laptopImage);
                        System.out.println(status1);
                        laptopImage.close();

                        // Sample Product 2: Mobile
                        InputStream phoneImage = new FileInputStream("WebContent/images/phone1.jpg");
                        String status2 = productService.addProduct("Samsung Galaxy S21", "mobile",
                                        "Latest Android smartphone with advanced features", 55000.0, 15, phoneImage);
                        System.out.println(status2);
                        phoneImage.close();

                        // Sample Product 3: Tablet
                        InputStream tabletImage = new FileInputStream("WebContent/images/tablet.png");
                        String status3 = productService.addProduct("Apple iPad Air", "tablet",
                                        "Lightweight tablet for productivity and entertainment", 45000.0, 8,
                                        tabletImage);
                        System.out.println(status3);
                        tabletImage.close();

                        // Sample Product 4: TV
                        InputStream tvImage = new FileInputStream("WebContent/images/tv.jpg");
                        String status4 = productService.addProduct("Sony Bravia 55\"", "tv",
                                        "4K UHD Smart TV with stunning picture quality", 85000.0, 5, tvImage);
                        System.out.println(status4);
                        tvImage.close();

                        // Sample Product 5: Camera
                        InputStream cameraImage = new FileInputStream("WebContent/images/camera.jpg");
                        String status5 = productService.addProduct("Canon EOS Rebel", "camera",
                                        "DSLR camera for professional photography", 65000.0, 7, cameraImage);
                        System.out.println(status5);
                        cameraImage.close();

                        // Sample Product 6: Speaker
                        InputStream speakerImage = new FileInputStream("WebContent/images/speaker.jpg");
                        String status6 = productService.addProduct("JBL Go 3", "speaker",
                                        "Portable Bluetooth speaker with excellent sound", 3000.0, 20, speakerImage);
                        System.out.println(status6);
                        speakerImage.close();

                        // Sample Product 7: Mobile 2
                        InputStream phone2Image = new FileInputStream("WebContent/images/phone2.jpg");
                        String status7 = productService.addProduct("iPhone 13", "mobile",
                                        "Apple's latest iPhone with A15 Bionic chip", 75000.0, 12, phone2Image);
                        System.out.println(status7);
                        phone2Image.close();

                        // Sample Product 8: Mobile 3
                        InputStream samsungImage = new FileInputStream("WebContent/images/samsung.jpg");
                        String status8 = productService.addProduct("Samsung Note 20", "mobile",
                                        "Samsung's flagship phone with S Pen", 60000.0, 10, samsungImage);
                        System.out.println(status8);
                        samsungImage.close();

                        // Sample Product 9: Mobile 4
                        InputStream vivoImage = new FileInputStream("WebContent/images/vivo.jpg");
                        String status9 = productService.addProduct("Vivo V21", "mobile",
                                        "Stylish smartphone with great camera",
                                        25000.0, 18, vivoImage);
                        System.out.println(status9);
                        vivoImage.close();

                        // Sample Product 10: TV 2
                        InputStream tvsImage = new FileInputStream("WebContent/images/tvs.jpg");
                        String status10 = productService.addProduct("LG OLED 65\"", "tv",
                                        "Premium OLED TV for immersive viewing",
                                        150000.0, 3, tvsImage);
                        System.out.println(status10);
                        tvsImage.close();

                        // Sample Product 11: Using noimage.jpg for a basic accessory
                        InputStream noImage = new FileInputStream("WebContent/images/noimage.jpg");
                        String status11 = productService.addProduct("Basic Phone Case", "mobile",
                                        "Protective case for smartphones", 500.0, 100, noImage);
                        System.out.println(status11);
                        noImage.close();

                        // Sample Product 12: Using normal.jpg for a standard product
                        InputStream normalImage = new FileInputStream("WebContent/images/normal.jpg");
                        String status12 = productService.addProduct("Standard Headphones", "speaker",
                                        "Basic wired headphones for everyday use", 1500.0, 30, normalImage);
                        System.out.println(status12);
                        normalImage.close();

                        // Sample Product 13: Using profile.jpg for a profile-related accessory
                        InputStream profileImage = new FileInputStream("WebContent/images/profile.jpg");
                        String status13 = productService.addProduct("Phone Stand", "mobile",
                                        "Adjustable phone stand for desk use", 800.0, 40, profileImage);
                        System.out.println(status13);
                        profileImage.close();

                        // Sample Product 14: Using sanfran.jpg for a themed product
                        InputStream sanfranImage = new FileInputStream("WebContent/images/sanfran.jpg");
                        String status14 = productService.addProduct("Travel Adapter", "Electronics",
                                        "Universal travel adapter for international use", 1200.0, 25, sanfranImage);
                        System.out.println(status14);
                        sanfranImage.close();

                        System.out.println("All sample products added successfully!");

                } catch (Exception e) {
                        System.err.println("Error adding sample products: " + e.getMessage());
                        e.printStackTrace();
                }
        }
}
